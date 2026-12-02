package com.jzone.system.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志 PO（不继承 BasePO，避免循环写日志）
 */
@Data
@TableName("jz_sys_oper_log")
public class SysOperLogPO {

    @TableId(type = IdType.AUTO)
    private Long operId;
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
