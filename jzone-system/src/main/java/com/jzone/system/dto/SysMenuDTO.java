package com.jzone.system.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增/编辑菜单 DTO
 */
@Data
public class SysMenuDTO {

    private Long id;

    @NotNull(message = "父菜单ID不能为空")
    private Long parentId = 0L;

    @NotBlank(message = "菜单名称不能为空")
    @Size(max = 64, message = "菜单名称最多64个字符")
    private String menuName;

    @NotNull(message = "菜单类型不能为空")
    @Min(value = 1, message = "菜单类型必须为1(目录)、2(菜单)或3(按钮)")
    @Max(value = 3, message = "菜单类型必须为1(目录)、2(菜单)或3(按钮)")
    private Integer menuType;

    @Size(max = 256, message = "路由地址最多256个字符")
    private String path;

    @Size(max = 256, message = "组件路径最多256个字符")
    private String component;

    @Size(max = 128, message = "权限标识最多128个字符")
    private String permissionCode;

    @Size(max = 64, message = "图标最多64个字符")
    private String icon;

    @NotNull(message = "排序不能为空")
    private Integer sort = 0;

    @NotNull(message = "状态不能为空")
    private Integer status = 1;

    @NotNull(message = "隐藏状态不能为空")
    private Integer hidden = 0;

    @NotNull(message = "缓存状态不能为空")
    private Integer keepAlive = 0;
}
