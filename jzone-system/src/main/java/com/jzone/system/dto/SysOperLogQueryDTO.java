package com.jzone.system.dto;

import com.jzone.common.pojo.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志查询 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysOperLogQueryDTO extends PageDTO {

    private String title;
    private String operName;
    private Integer status;
}
