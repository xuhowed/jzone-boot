package com.jzone.system.service.impl;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.crypto.digest.BCrypt;
import com.jzone.common.constant.CacheKeyConstants;
import com.jzone.common.exception.BusinessException;
import com.jzone.framework.cache.CacheService;
import com.jzone.framework.web.JZoneSecurityProperties;
import com.jzone.system.convert.SysUserConvert;
import com.jzone.system.dto.LoginDTO;
import com.jzone.system.entity.SysUserPO;
import com.jzone.system.service.AuthService;
import com.jzone.system.service.CaptchaService;
import com.jzone.system.service.SysUserService;
import com.jzone.system.vo.LoginVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserService userService;
    private final SysUserConvert userConvert;
    private final CaptchaService captchaService;
    private final JZoneSecurityProperties securityProperties;
    private final CacheService cacheService;

    @Override
    public LoginVO login(LoginDTO dto) {
        String lockKey = CacheKeyConstants.loginLock(dto.getUsername());
        Long lockedUntil = cacheService.get(lockKey, Long.class);
        if (lockedUntil != null) {
            long diffMs = lockedUntil - System.currentTimeMillis();
            if (diffMs > 0) {
                long remainingMinutes = Math.max(1, (diffMs + 59999) / 60000);
                throw new BusinessException("账号因密码连续错误已被锁定，请在 " + remainingMinutes + " 分钟后重试");
            }
            cacheService.evict(lockKey);
        }

        if (securityProperties.isCaptchaEnabled()) {
            captchaService.verifyCaptcha(dto.getCaptchaToken(), dto.getCaptchaX());
        }

        SysUserPO user = userService.getByUsername(dto.getUsername());
        if (user == null || !BCrypt.checkpw(dto.getPassword(), user.getPassword())) {
            String errKey = CacheKeyConstants.loginErrorCount(dto.getUsername());
            Integer errCount = cacheService.get(errKey, Integer.class);
            errCount = (errCount == null ? 0 : errCount) + 1;
            if (errCount >= securityProperties.getMaxRetryCount()) {
                long lockDurationSeconds = securityProperties.getLockDuration();
                long lockedUntilMs = System.currentTimeMillis() + lockDurationSeconds * 1000L;
                cacheService.put(lockKey, lockedUntilMs, Duration.ofSeconds(lockDurationSeconds));
                cacheService.evict(errKey);
                throw new BusinessException("密码错误次数已达 " + securityProperties.getMaxRetryCount()
                        + " 次，账号已锁定 " + (lockDurationSeconds / 60) + " 分钟");
            }
            cacheService.put(errKey, errCount, Duration.ofSeconds(securityProperties.getLockDuration()));
            int remaining = securityProperties.getMaxRetryCount() - errCount;
            throw new BusinessException("用户名或密码错误，还可尝试 " + remaining + " 次");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        cacheService.evict(lockKey);
        cacheService.evict(CacheKeyConstants.loginErrorCount(dto.getUsername()));

        StpUtil.login(user.getId());
        StpUtil.getSession().set("username", user.getUsername());
        SaTokenInfo tokenInfo = StpUtil.getTokenInfo();

        cacheService.evict(CacheKeyConstants.menuTreeByUser(user.getId()));
        cacheService.evict(CacheKeyConstants.menuPermsByUser(user.getId()));
        List<String> perms = userService.getPermsByUserId(user.getId());

        LoginVO vo = new LoginVO();
        vo.setToken(tokenInfo.getTokenValue());
        vo.setTokenName(tokenInfo.getTokenName());
        vo.setUserInfo(userConvert.toVO(user));
        vo.setPermissions(perms);
        return vo;
    }

    @Override
    public void logout() {
        try {
            Long userId = StpUtil.getLoginIdAsLong();
            cacheService.evict(CacheKeyConstants.menuTreeByUser(userId));
            cacheService.evict(CacheKeyConstants.menuPermsByUser(userId));
        } catch (Exception ignored) {
        }
        StpUtil.logout();
    }
}
