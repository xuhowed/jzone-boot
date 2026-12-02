package com.jzone.system.mq;

import cn.hutool.core.bean.BeanUtil;
import com.jzone.common.constant.MqConstants;
import com.jzone.common.dto.OperLogMessage;
import com.jzone.system.entity.SysOperLogPO;
import com.jzone.system.mapper.SysOperLogMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

/**
 * 操作日志消费者：异步接收并持久化操作日志，解耦主业务链路
 */
@Slf4j
@Component
@RocketMQMessageListener(
        topic = MqConstants.TOPIC_OPER_LOG,
        consumerGroup = "jzone-oper-log-consumer"
)
@RequiredArgsConstructor
public class OperLogConsumer implements RocketMQListener<OperLogMessage> {

    private final SysOperLogMapper operLogMapper;

    @Override
    public void onMessage(OperLogMessage message) {
        try {
            SysOperLogPO po = BeanUtil.copyProperties(message, SysOperLogPO.class);
            operLogMapper.insert(po);
        } catch (Exception e) {
            log.error("操作日志持久化失败: {}", e.getMessage(), e);
        }
    }
}
