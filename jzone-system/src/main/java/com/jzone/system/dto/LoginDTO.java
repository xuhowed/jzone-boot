package com.jzone.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 登录请求 DTO（对齐 JZone-Fast LoginDTO）
 */
@Data
public class LoginDTO {

    @NotBlank(message = "用户名不能为空")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    /** 滑块验证码凭证 */
    private String captchaToken;

    /** 滑块移动横坐标 */
    private Integer captchaX;
}
