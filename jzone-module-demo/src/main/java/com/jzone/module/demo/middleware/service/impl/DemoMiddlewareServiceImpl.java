package com.jzone.module.demo.middleware.service.impl;

import com.jzone.common.constant.MqConstants;
import com.jzone.common.exception.BusinessException;
import com.jzone.framework.cache.CacheService;
import com.jzone.framework.config.MinioConfig;
import com.jzone.framework.file.FileService;
import com.jzone.module.demo.middleware.dto.DemoCacheDTO;
import com.jzone.module.demo.middleware.dto.DemoMqMessageDTO;
import com.jzone.module.demo.middleware.service.DemoMiddlewareMessageStore;
import com.jzone.module.demo.middleware.service.DemoMiddlewareService;
import com.jzone.module.demo.middleware.vo.DemoCacheVO;
import com.jzone.module.demo.middleware.vo.DemoConsoleLinkVO;
import com.jzone.module.demo.middleware.vo.DemoFileUploadVO;
import com.jzone.module.demo.middleware.vo.DemoMqMessageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.core.env.Environment;
import org.springframework.messaging.MessagingException;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.net.HttpURLConnection;
import java.net.Proxy;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@Slf4j
@RequiredArgsConstructor
public class DemoMiddlewareServiceImpl implements DemoMiddlewareService {

    private static final String CACHE_PREFIX = "jzone:demo:middleware:";
    private static final long MQ_SEND_TIMEOUT_MILLIS = 10000L;
    private static final int CONSOLE_PROBE_TIMEOUT_MILLIS = 1500;

    private final Environment environment;
    private final RocketMQTemplate rocketMQTemplate;
    private final DemoMiddlewareMessageStore messageStore;
    private final FileService fileService;
    private final MinioConfig minioConfig;
    private final CacheService cacheService;

    @Override
    public List<DemoConsoleLinkVO> listConsoles() {
        List<DemoConsoleLinkVO> links = new ArrayList<>();
        links.add(new DemoConsoleLinkVO("Nacos 配置中心", "nacos", buildNacosUrl(), "nacos", "nacos"));
        links.add(new DemoConsoleLinkVO("RocketMQ Dashboard", "rocketmq", getProperty(
                "jzone.middleware.console.rocketmq-dashboard-url", "http://localhost:8088"), null, null));
        links.add(new DemoConsoleLinkVO("MinIO Console", "minio", buildMinioConsoleUrl(), minioConfig.getAccessKey(), minioConfig.getSecretKey()));
        links.add(new DemoConsoleLinkVO("Druid 监控", "druid", buildAppUrl("/druid"), "admin", "jzone@druid"));
        links.add(new DemoConsoleLinkVO("XXL-Job Admin", "xxl-job", buildXxlJobAdminUrl(), "admin", "123456"));
        links.add(new DemoConsoleLinkVO("Knife4j API 文档", "knife4j", buildAppUrl("/doc.html"), null, null));

        List<CompletableFuture<DemoConsoleLinkVO>> futures = links.stream()
                .map(link -> CompletableFuture.supplyAsync(() -> fillConsoleStatus(link)))
                .toList();
        return futures.stream()
                .map(CompletableFuture::join)
                .toList();
    }

    @Override
    public DemoMqMessageVO sendMqMessage(DemoMqMessageDTO dto) {
        try {
            SendResult sendResult = rocketMQTemplate.syncSend(
                    MqConstants.TOPIC_DEMO_MIDDLEWARE, dto.getContent(), MQ_SEND_TIMEOUT_MILLIS);
            DemoMqMessageVO vo = new DemoMqMessageVO();
            vo.setMessageId(sendResult.getMsgId());
            vo.setTopic(MqConstants.TOPIC_DEMO_MIDDLEWARE);
            vo.setContent(dto.getContent());
            vo.setStatus(sendResult.getSendStatus().name());
            vo.setSendTime(LocalDateTime.now());
            return vo;
        } catch (MessagingException e) {
            log.warn("RocketMQ 示例消息发送失败: {}", e.getMessage(), e);
            throw new BusinessException("RocketMQ 消息发送超时，请确认 NameServer(localhost:9876) 与 Broker(10911) 已启动，"
                    + "并使用项目提供的 rocketmq/broker.conf 启动 Broker。原因：" + e.getMessage());
        } catch (Exception e) {
            log.warn("RocketMQ 示例消息发送异常: {}", e.getMessage(), e);
            throw new BusinessException("RocketMQ 消息发送失败：" + e.getMessage());
        }
    }

    @Override
    public List<DemoMqMessageVO> listReceivedMqMessages() {
        return messageStore.latest();
    }

    @Override
    public void clearReceivedMqMessages() {
        messageStore.clear();
    }

    @Override
    public DemoFileUploadVO uploadFile(MultipartFile file, String folderPath) {
        if (file == null || file.isEmpty()) {
            throw new BusinessException("请选择要上传的文件");
        }
        try {
            String displayFolderPath = normalizeDisplayFolderPath(folderPath);
            String objectName = fileService.upload(file, displayFolderPath);
            DemoFileUploadVO vo = new DemoFileUploadVO();
            vo.setOriginalFilename(file.getOriginalFilename());
            vo.setBucketName(minioConfig.getBucketName());
            vo.setFolderPath(displayFolderPath);
            vo.setObjectName(objectName);
            vo.setUrl(fileService.getPresignedUrl(objectName));
            vo.setSize(file.getSize());
            vo.setContentType(file.getContentType());
            return vo;
        } catch (Exception e) {
            throw new BusinessException("MinIO 文件上传失败：" + e.getMessage());
        }
    }

    @Override
    public void putCache(DemoCacheDTO dto) {
        cacheService.put(toCacheKey(dto.getCacheKey()), dto.getCacheValue(), Duration.ofSeconds(dto.getTtlSeconds()));
    }

    @Override
    public DemoCacheVO getCache(String cacheKey) {
        if (!StringUtils.hasText(cacheKey)) {
            throw new BusinessException("缓存 Key 不能为空");
        }
        Object value = cacheService.get(toCacheKey(cacheKey), Duration.ofMinutes(5), () -> null);
        return new DemoCacheVO(cacheKey, value, value != null);
    }

    @Override
    public void evictCache(String cacheKey) {
        if (!StringUtils.hasText(cacheKey)) {
            throw new BusinessException("缓存 Key 不能为空");
        }
        cacheService.evict(toCacheKey(cacheKey));
    }

    private String buildNacosUrl() {
        String configured = getProperty("jzone.middleware.console.nacos-console-url", "");
        if (StringUtils.hasText(configured)) {
            return ensureHttp(configured.trim());
        }
        String serverAddr = getProperty("spring.cloud.nacos.config.server-addr", "localhost:8848");
        return ensureHttp(serverAddr.trim());
    }

    private String buildMinioConsoleUrl() {
        String configured = getProperty("jzone.middleware.console.minio-console-url", "");
        if (StringUtils.hasText(configured)) {
            return configured;
        }
        String endpoint = minioConfig.getEndpoint();
        if (!StringUtils.hasText(endpoint)) {
            return "http://localhost:9001";
        }
        return endpoint.replace(":9000", ":9001");
    }

    private String buildAppUrl(String path) {
        String port = getProperty("server.port", "8080");
        String contextPath = getProperty("server.servlet.context-path", "");
        if ("/".equals(contextPath)) {
            contextPath = "";
        }
        return "http://localhost:" + port + contextPath + path;
    }

    private String buildXxlJobAdminUrl() {
        String addresses = getProperty("xxl.job.admin.addresses", "http://localhost:8090/xxl-job-admin");
        if (StringUtils.hasText(addresses) && addresses.contains(",")) {
            return addresses.split(",")[0].trim();
        }
        return addresses;
    }

    private DemoConsoleLinkVO fillConsoleStatus(DemoConsoleLinkVO link) {
        if ("druid".equals(link.getType())) {
            boolean enabled = Boolean.parseBoolean(getProperty("spring.datasource.druid.stat-view-servlet.enabled", "true"));
            link.setOnline(enabled);
            link.setStatusText(enabled ? "在线" : "未启用");
            link.setStatusMessage(enabled ? "当前应用内置 Druid 监控已启用" : "Druid 监控页面未启用");
            return link;
        }
        if ("knife4j".equals(link.getType())) {
            boolean enabled = Boolean.parseBoolean(getProperty("knife4j.enable", "true"));
            link.setOnline(enabled);
            link.setStatusText(enabled ? "在线" : "未启用");
            link.setStatusMessage(enabled ? "当前应用内置 Knife4j 文档已启用" : "Knife4j 文档未启用");
            return link;
        }
        probeUrlStatus(link);
        return link;
    }

    private void probeUrlStatus(DemoConsoleLinkVO link) {
        String url = link.getUrl();
        if (!StringUtils.hasText(url)) {
            link.setOnline(false);
            link.setStatusText("未配置");
            link.setStatusMessage("未配置访问地址");
            return;
        }
        String targetUrl = ensureHttp(url.trim());
        ProbeResult result = probeHttp(targetUrl);
        if (!result.online && "nacos".equals(link.getType())) {
            String rootUrl = extractRootUrl(targetUrl);
            if (StringUtils.hasText(rootUrl) && !rootUrl.equals(targetUrl)) {
                ProbeResult rootResult = probeHttp(rootUrl);
                if (rootResult.online) {
                    result = rootResult;
                }
            }
        }
        link.setOnline(result.online);
        link.setStatusText(result.online ? "在线" : "未启动");
        link.setStatusMessage(result.message);
    }

    private ProbeResult probeHttp(String urlStr) {
        HttpURLConnection conn = null;
        long start = System.currentTimeMillis();
        try {
            URL url = URI.create(urlStr).toURL();
            conn = (HttpURLConnection) url.openConnection(Proxy.NO_PROXY);
            conn.setRequestMethod("GET");
            conn.setInstanceFollowRedirects(false);
            conn.setConnectTimeout(CONSOLE_PROBE_TIMEOUT_MILLIS);
            conn.setReadTimeout(CONSOLE_PROBE_TIMEOUT_MILLIS);
            int statusCode = conn.getResponseCode();
            long cost = System.currentTimeMillis() - start;
            if ((statusCode >= 200 && statusCode < 400) || statusCode == 401 || statusCode == 403) {
                return new ProbeResult(true, urlStr + " 响应正常 (HTTP " + statusCode + ", " + cost + "ms)");
            }
            if (statusCode == 404) {
                return new ProbeResult(false, urlStr + " 返回 HTTP 404（服务未启动或端口被其他程序占用）");
            }
            return new ProbeResult(false, urlStr + " 响应异常 (HTTP " + statusCode + ")");
        } catch (Exception e) {
            String reason = StringUtils.hasText(e.getMessage()) ? e.getMessage() : e.getClass().getSimpleName();
            return new ProbeResult(false, urlStr + " 无法连接（" + reason + "）");
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private String extractRootUrl(String urlStr) {
        try {
            URI uri = URI.create(urlStr);
            if (!StringUtils.hasText(uri.getHost())) {
                return null;
            }
            int port = uri.getPort();
            return uri.getScheme() + "://" + uri.getHost() + (port > 0 ? ":" + port : "") + "/";
        } catch (Exception e) {
            return null;
        }
    }

    private record ProbeResult(boolean online, String message) {
    }

    private String ensureHttp(String value) {
        if (value.startsWith("http://") || value.startsWith("https://")) {
            return value;
        }
        return "http://" + value;
    }

    private String getProperty(String key, String defaultValue) {
        return environment.getProperty(key, defaultValue);
    }

    private String toCacheKey(String cacheKey) {
        return CACHE_PREFIX + cacheKey.trim();
    }

    private String normalizeDisplayFolderPath(String folderPath) {
        if (!StringUtils.hasText(folderPath) || "/".equals(folderPath.trim())) {
            return "/";
        }
        String normalized = folderPath.trim()
                .replace("\\", "/")
                .replaceAll("/+", "/");
        while (normalized.startsWith("/")) {
            normalized = normalized.substring(1);
        }
        while (normalized.endsWith("/")) {
            normalized = normalized.substring(0, normalized.length() - 1);
        }
        return StringUtils.hasText(normalized) ? "/" + normalized + "/" : "/";
    }
}
