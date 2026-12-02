package com.jzone.common.dto;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 操作日志 MQ 消息体（解耦 framework 切面与 system 消费者）
 */
@Data
public class OperLogMessage implements Serializable {

    private String title;
    private String operName;
    private String operUrl;
    private String operIp;
    private String requestMethod;
    private String operParam;
    private String jsonResult;
    /** 操作状态：0-正常，1-异常 */
    private Integer status;
    private String errorMsg;
    private LocalDateTime operTime;
    private Long costTime;
}
