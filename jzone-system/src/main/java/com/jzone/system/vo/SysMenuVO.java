package com.jzone.system.vo;

import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜单信息 VO
 */
@Data
public class SysMenuVO {

    private Long id;
    private Long parentId;
    private String menuName;
    private Integer menuType;
    private String path;
    private String component;
    private String permissionCode;
    private String icon;
    private Integer sort;
    private Integer status;
    private Integer hidden;
    private Integer keepAlive;
    private LocalDateTime createTime;
    private List<SysMenuVO> children = new ArrayList<>();
}
