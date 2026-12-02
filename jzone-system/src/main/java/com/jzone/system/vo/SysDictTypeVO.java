package com.jzone.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 字典类型 VO
 */
@Data
public class SysDictTypeVO {

    private Long id;
    private String dictName;
    private String dictType;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
