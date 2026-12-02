package com.jzone.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import cn.dev33.satoken.stp.StpUtil;
import com.jzone.common.annotation.OperLog;
import com.jzone.common.result.ResultBean;
import com.jzone.system.dto.SysMenuDTO;
import com.jzone.system.service.SysMenuService;
import com.jzone.system.vo.RouterVO;
import com.jzone.system.vo.SysMenuVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统管理-菜单管理")
@RestController
@RequestMapping("/sys/menu")
@RequiredArgsConstructor
public class SysMenuController {

    private final SysMenuService menuService;

    @SaCheckPermission("sys:menu:query")
    @Operation(summary = "查询菜单树")
    @GetMapping("/tree")
    public ResultBean<List<SysMenuVO>> tree() {
        return ResultBean.ok(menuService.tree());
    }

    @Operation(summary = "查询当前用户前端路由")
    @GetMapping("/routers")
    public ResultBean<List<RouterVO>> routers() {
        return ResultBean.ok(menuService.getRoutersByUserId(StpUtil.getLoginIdAsLong()));
    }

    @OperLog(title = "菜单管理-新增")
    @SaCheckPermission("sys:menu:create")
    @Operation(summary = "新增菜单")
    @PostMapping
    public ResultBean<Void> create(@Valid @RequestBody SysMenuDTO dto) {
        menuService.create(dto);
        return ResultBean.ok();
    }

    @OperLog(title = "菜单管理-编辑")
    @SaCheckPermission("sys:menu:update")
    @Operation(summary = "编辑菜单")
    @PutMapping("/{id}")
    public ResultBean<Void> update(@PathVariable("id") Long id, @Valid @RequestBody SysMenuDTO dto) {
        menuService.update(id, dto);
        return ResultBean.ok();
    }

    @OperLog(title = "菜单管理-删除")
    @SaCheckPermission("sys:menu:delete")
    @Operation(summary = "删除菜单")
    @DeleteMapping("/{id}")
    public ResultBean<Void> delete(@PathVariable("id") Long id) {
        menuService.delete(id);
        return ResultBean.ok();
    }
}
