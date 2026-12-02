package com.jzone.system.controller;

import cn.dev33.satoken.annotation.SaIgnore;
import com.jzone.common.result.ResultBean;
import com.jzone.system.dto.LoginDTO;
import com.jzone.system.service.AuthService;
import com.jzone.system.service.CaptchaService;
import com.jzone.system.vo.CaptchaVO;
import com.jzone.system.vo.LoginVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证管理-登录注销")
@RestController
@RequestMapping("/sys")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CaptchaService captchaService;

    @SaIgnore
    @Operation(summary = "获取滑块验证码")
    @GetMapping("/captcha/slider")
    public ResultBean<CaptchaVO> getCaptcha() {
        return ResultBean.ok(captchaService.generateCaptcha());
    }

    @SaIgnore
    @Operation(summary = "用户登录")
    @PostMapping("/login")
    public ResultBean<LoginVO> login(@Valid @RequestBody LoginDTO dto) {
        return ResultBean.ok(authService.login(dto));
    }

    @Operation(summary = "用户注销")
    @PostMapping("/logout")
    public ResultBean<Void> logout() {
        authService.logout();
        return ResultBean.ok();
    }
}
