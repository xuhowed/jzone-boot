package com.jzone.module.demo.middleware.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 中间件控制台入口 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DemoConsoleLinkVO {

    private String name;
    private String type;
    private String url;
    private String username;
    private String password;
    private Boolean online;
    private String statusText;
    private String statusMessage;

    public DemoConsoleLinkVO(String name, String type, String url, String username, String password) {
        this.name = name;
        this.type = type;
        this.url = url;
        this.username = username;
        this.password = password;
    }
}
