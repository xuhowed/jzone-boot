package com.jzone.system.service;

import com.jzone.system.vo.CaptchaVO;

/**
 * 滑块验证码服务
 */
public interface CaptchaService {

    CaptchaVO generateCaptcha();

    void verifyCaptcha(String token, Integer userX);
}
