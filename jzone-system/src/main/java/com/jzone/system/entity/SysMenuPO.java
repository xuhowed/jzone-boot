package com.jzone.system.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.jzone.common.pojo.BasePO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 系统菜单/权限 PO
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("jz_sys_menu")
public class SysMenuPO extends BasePO {

    private Long parentId;
    private String menuName;
    /** 菜单类型：1-目录，2-菜单，3-按钮 */
    private Integer menuType;
    private String path;
    private String component;
    private String permissionCode;
    private String icon;
    private Integer sort;
    private Integer status;
    /** 是否隐藏：0-显示，1-隐藏 */
    private Integer hidden;
    /** 是否缓存：0-不缓存，1-缓存 */
    private Integer keepAlive;
}
