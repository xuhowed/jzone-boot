package com.jzone.module.demo.middleware.mq;

import com.jzone.common.constant.MqConstants;
import com.jzone.module.demo.middleware.service.DemoMiddlewareMessageStore;
import com.jzone.module.demo.middleware.vo.DemoMqMessageVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * RocketMQ 示例消费者：接收体验页发送的消息并缓存最近记录。
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RocketMQMessageListener(
        topic = MqConstants.TOPIC_DEMO_MIDDLEWARE,
        consumerGroup = "jzone-demo-middleware-consumer"
)
public class DemoMiddlewareConsumer implements RocketMQListener<String> {

    private final DemoMiddlewareMessageStore messageStore;

    @Override
    public void onMessage(String message) {
        DemoMqMessageVO vo = new DemoMqMessageVO();
        vo.setMessageId(UUID.randomUUID().toString());
        vo.setTopic(MqConstants.TOPIC_DEMO_MIDDLEWARE);
        vo.setContent(message);
        vo.setStatus("CONSUMED");
        vo.setReceiveTime(LocalDateTime.now());
        messageStore.add(vo);
        log.info("RocketMQ 示例消息已消费: {}", message);
    }
}
