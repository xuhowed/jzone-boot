package com.jzone.system.auth;

import cn.dev33.satoken.stp.StpInterface;
import com.jzone.system.service.SysRoleService;
import com.jzone.system.service.SysUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Sa-Token 权限加载器：告诉框架当前登录用户拥有哪些权限和角色
 */
@Component
@RequiredArgsConstructor
public class StpInterfaceImpl implements StpInterface {

    private final SysUserService userService;
    private final SysRoleService roleService;

    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        return userService.getPermsByUserId(Long.parseLong(loginId.toString()));
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return roleService.getRoleKeysByUserId(Long.parseLong(loginId.toString()));
    }
}
