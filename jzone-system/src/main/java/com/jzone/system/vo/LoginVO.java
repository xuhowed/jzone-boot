package com.jzone.system.vo;

import lombok.Data;

import java.util.List;

/**
 * 登录成功响应 VO
 */
@Data
public class LoginVO {

    private String token;
    private String tokenName;
    private SysUserVO userInfo;
    private List<String> permissions;
}
