package com.jzone.system.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 前端路由 VO
 */
@Data
public class RouterVO {

    private String name;
    private String path;
    private String component;
    private Meta meta;
    private List<RouterVO> children = new ArrayList<>();

    @Data
    public static class Meta {
        private String title;
        private String icon;
        private Boolean hidden;
        private Boolean keepAlive;
    }
}
