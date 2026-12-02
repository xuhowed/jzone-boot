package com.jzone.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志 VO
 */
@Data
public class SysOperLogVO {

    private Long operId;
    private String title;
    private String operName;
    private String operUrl;
    private String operIp;
    private String requestMethod;
    private String operParam;
    private String jsonResult;
    private Integer status;
    private String errorMsg;
    private LocalDateTime operTime;
    private Long costTime;
}
