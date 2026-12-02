package com.jzone.system.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/编辑角色 DTO
 */
@Data
public class SysRoleDTO {

    private Long id;

    @NotBlank(message = "角色名称不能为空")
    @Size(max = 30, message = "角色名称最多30个字符")
    private String roleName;

    @NotBlank(message = "角色编码不能为空")
    @Size(max = 64, message = "角色编码最多64个字符")
    @Pattern(regexp = "^[A-Za-z0-9:_-]+$", message = "角色编码只能包含字母、数字、冒号、下划线和短横线")
    private String roleCode;

    @NotNull(message = "排序不能为空")
    private Integer sort = 0;

    @NotNull(message = "状态不能为空")
    private Integer status = 1;

    @Size(max = 500, message = "备注最多500个字符")
    private String remark;
}
