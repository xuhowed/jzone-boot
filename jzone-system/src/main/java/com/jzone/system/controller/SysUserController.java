package com.jzone.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.jzone.common.annotation.OperLog;
import com.jzone.common.pojo.PageResult;
import com.jzone.common.result.ResultBean;
import com.jzone.system.dto.AssignRoleDTO;
import com.jzone.system.dto.ResetPasswordDTO;
import com.jzone.system.dto.SysUserDTO;
import com.jzone.system.dto.SysUserQueryDTO;
import com.jzone.system.service.SysUserService;
import com.jzone.system.vo.SysUserVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "系统管理-用户管理")
@RestController
@RequestMapping("/sys/user")
@RequiredArgsConstructor
public class SysUserController {

    private final SysUserService userService;

    @SaCheckPermission("sys:user:query")
    @Operation(summary = "分页查询用户列表")
    @GetMapping("/page")
    public ResultBean<PageResult<SysUserVO>> page(@Valid SysUserQueryDTO query) {
        return ResultBean.ok(userService.page(query));
    }

    @SaCheckPermission("sys:user:query")
    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    public ResultBean<SysUserVO> getById(@PathVariable("id") Long id) {
        return ResultBean.ok(userService.getById(id));
    }

    @OperLog(title = "用户管理-新增")
    @SaCheckPermission("sys:user:create")
    @Operation(summary = "新增用户")
    @PostMapping
    public ResultBean<Void> create(@Valid @RequestBody SysUserDTO dto) {
        userService.create(dto);
        return ResultBean.ok();
    }

    @OperLog(title = "用户管理-编辑")
    @SaCheckPermission("sys:user:update")
    @Operation(summary = "编辑用户")
    @PutMapping("/{id}")
    public ResultBean<Void> update(@PathVariable("id") Long id, @Valid @RequestBody SysUserDTO dto) {
        userService.update(id, dto);
        return ResultBean.ok();
    }

    @OperLog(title = "用户管理-删除")
    @SaCheckPermission("sys:user:delete")
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public ResultBean<Void> delete(@PathVariable("id") Long id) {
        userService.delete(id);
        return ResultBean.ok();
    }

    @OperLog(title = "用户管理-重置密码")
    @SaCheckPermission("sys:user:update")
    @Operation(summary = "重置用户密码")
    @PutMapping("/reset-password")
    public ResultBean<Void> resetPassword(@Valid @RequestBody ResetPasswordDTO dto) {
        userService.resetPassword(dto);
        return ResultBean.ok();
    }

    @OperLog(title = "用户管理-分配角色")
    @SaCheckPermission("sys:user:update")
    @Operation(summary = "分配用户角色")
    @PutMapping("/assign-role")
    public ResultBean<Void> assignRole(@Valid @RequestBody AssignRoleDTO dto) {
        userService.assignRole(dto);
        return ResultBean.ok();
    }
}
