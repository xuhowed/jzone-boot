package com.jzone.system.dto;

import com.jzone.common.pojo.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典类型查询 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysDictTypeQueryDTO extends PageDTO {

    private String dictName;
    private String dictType;
    private Integer status;
}
