package com.jzone.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.jzone.common.annotation.OperLog;
import com.jzone.common.pojo.PageResult;
import com.jzone.common.result.ResultBean;
import com.jzone.system.dto.AssignMenuDTO;
import com.jzone.system.dto.SysRoleDTO;
import com.jzone.system.dto.SysRoleQueryDTO;
import com.jzone.system.service.SysRoleService;
import com.jzone.system.vo.SysRoleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统管理-角色管理")
@RestController
@RequestMapping("/sys/role")
@RequiredArgsConstructor
public class SysRoleController {

    private final SysRoleService roleService;

    @SaCheckPermission("sys:role:query")
    @Operation(summary = "分页查询角色列表")
    @GetMapping("/page")
    public ResultBean<PageResult<SysRoleVO>> page(@Valid SysRoleQueryDTO query) {
        return ResultBean.ok(roleService.page(query));
    }

    @SaCheckPermission("sys:role:query")
    @Operation(summary = "查询角色列表")
    @GetMapping("/list")
    public ResultBean<List<SysRoleVO>> list() {
        return ResultBean.ok(roleService.list());
    }

    @SaCheckPermission("sys:role:query")
    @Operation(summary = "获取角色详情")
    @GetMapping("/{id}")
    public ResultBean<SysRoleVO> getById(@PathVariable("id") Long id) {
        return ResultBean.ok(roleService.getById(id));
    }

    @OperLog(title = "角色管理-新增")
    @SaCheckPermission("sys:role:create")
    @Operation(summary = "新增角色")
    @PostMapping
    public ResultBean<Void> create(@Valid @RequestBody SysRoleDTO dto) {
        roleService.create(dto);
        return ResultBean.ok();
    }

    @OperLog(title = "角色管理-编辑")
    @SaCheckPermission("sys:role:update")
    @Operation(summary = "编辑角色")
    @PutMapping("/{id}")
    public ResultBean<Void> update(@PathVariable("id") Long id, @Valid @RequestBody SysRoleDTO dto) {
        roleService.update(id, dto);
        return ResultBean.ok();
    }

    @OperLog(title = "角色管理-删除")
    @SaCheckPermission("sys:role:delete")
    @Operation(summary = "删除角色")
    @DeleteMapping("/{id}")
    public ResultBean<Void> delete(@PathVariable("id") Long id) {
        roleService.delete(id);
        return ResultBean.ok();
    }

    @OperLog(title = "角色管理-分配菜单")
    @SaCheckPermission("sys:role:update")
    @Operation(summary = "分配角色菜单")
    @PutMapping("/assign-menu")
    public ResultBean<Void> assignMenu(@Valid @RequestBody AssignMenuDTO dto) {
        roleService.assignMenu(dto);
        return ResultBean.ok();
    }

    @SaCheckPermission("sys:role:query")
    @Operation(summary = "查询角色已分配菜单ID")
    @GetMapping("/{id}/menu-ids")
    public ResultBean<List<Long>> menuIds(@PathVariable("id") Long id) {
        return ResultBean.ok(roleService.getMenuIdsByRoleId(id));
    }
}
