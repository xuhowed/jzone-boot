package com.jzone.module.demo.middleware.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * RocketMQ 体验消息 VO
 */
@Data
public class DemoMqMessageVO {

    private String messageId;
    private String topic;
    private String content;
    private String status;
    private LocalDateTime sendTime;
    private LocalDateTime receiveTime;
}
