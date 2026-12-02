package com.jzone.framework.aspect;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jzone.common.annotation.OperLog;
import com.jzone.common.constant.MqConstants;
import com.jzone.common.dto.OperLogMessage;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 操作日志 AOP 切面：采集请求信息并通过 RocketMQ 异步发送，避免阻塞主业务链路
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperLogAspect {

    private static final int MAX_TEXT_LENGTH = 2000;

    private final RocketMQTemplate rocketMQTemplate;
    private final ObjectMapper objectMapper;

    @Around("@annotation(operLog)")
    public Object around(ProceedingJoinPoint joinPoint, OperLog operLog) throws Throwable {
        long start = System.currentTimeMillis();
        OperLogMessage message = new OperLogMessage();
        message.setTitle(operLog.title());
        message.setOperName(currentUsername());
        message.setOperTime(LocalDateTime.now());
        fillRequestInfo(message);

        if (operLog.saveRequestData()) {
            message.setOperParam(serializeArgs(joinPoint.getArgs()));
        }

        try {
            Object result = joinPoint.proceed();
            message.setStatus(0);
            if (operLog.saveResponseData() && result != null) {
                message.setJsonResult(truncate(safeToJson(result)));
            }
            return result;
        } catch (Throwable ex) {
            message.setStatus(1);
            message.setErrorMsg(truncate(ex.getMessage()));
            throw ex;
        } finally {
            message.setCostTime(System.currentTimeMillis() - start);
            sendAsync(message);
        }
    }

    private void fillRequestInfo(OperLogMessage message) {
        ServletRequestAttributes attrs = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attrs == null) {
            return;
        }
        HttpServletRequest request = attrs.getRequest();
        message.setOperUrl(truncate(request.getRequestURI()));
        message.setRequestMethod(request.getMethod());
        message.setOperIp(resolveClientIp(request));
    }

    private String resolveClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (StrUtil.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip.split(",")[0].trim();
        }
        ip = request.getHeader("X-Real-IP");
        if (StrUtil.isNotBlank(ip) && !"unknown".equalsIgnoreCase(ip)) {
            return ip.trim();
        }
        return request.getRemoteAddr();
    }

    private String currentUsername() {
        try {
            if (StpUtil.isLogin()) {
                Object username = StpUtil.getSession().get("username");
                if (username != null && StrUtil.isNotBlank(username.toString())) {
                    return username.toString();
                }
                return StpUtil.getLoginIdAsString();
            }
        } catch (Exception ignored) {
        }
        return "anonymous";
    }

    private String serializeArgs(Object[] args) {
        if (args == null || args.length == 0) {
            return "";
        }
        List<Object> filtered = Arrays.stream(args)
                .filter(arg -> !(arg instanceof HttpServletRequest)
                        && !(arg instanceof HttpServletResponse)
                        && !(arg instanceof MultipartFile))
                .toList();
        if (filtered.isEmpty()) {
            return "";
        }
        String json = safeToJson(filtered);
        json = json.replaceAll("(\"(?:password|newPassword|secretKey)\"\\s*:\\s*\")[^\"]*(\")", "$1******$2");
        return truncate(json);
    }

    private String safeToJson(Object obj) {
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (Exception e) {
            return String.valueOf(obj);
        }
    }

    private String truncate(String text) {
        if (text == null) {
            return "";
        }
        return text.length() <= MAX_TEXT_LENGTH ? text : text.substring(0, MAX_TEXT_LENGTH);
    }

    private void sendAsync(OperLogMessage message) {
        try {
            rocketMQTemplate.asyncSend(MqConstants.TOPIC_OPER_LOG, message, new SendCallback() {
                @Override
                public void onSuccess(SendResult sendResult) {
                    log.debug("操作日志发送成功: title={}, msgId={}", message.getTitle(), sendResult.getMsgId());
                }

                @Override
                public void onException(Throwable e) {
                    log.warn("操作日志异步发送失败: title={}, reason={}", message.getTitle(), e.getMessage());
                }
            });
        } catch (Exception e) {
            log.warn("操作日志投递异常（不影响主业务）: title={}, reason={}", message.getTitle(), e.getMessage());
        }
    }
}
