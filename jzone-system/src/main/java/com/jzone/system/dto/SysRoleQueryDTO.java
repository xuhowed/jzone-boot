package com.jzone.system.dto;

import com.jzone.common.pojo.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 角色查询 DTO
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class SysRoleQueryDTO extends PageDTO {

    private String roleName;
    private String roleCode;
    private Integer status;
}
