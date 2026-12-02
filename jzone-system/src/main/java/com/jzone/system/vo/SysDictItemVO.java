package com.jzone.system.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 字典项 VO
 */
@Data
public class SysDictItemVO {

    private Long id;
    private String dictType;
    private String itemLabel;
    private String itemValue;
    private Integer sort;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
}
