package com.jzone.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.jzone.common.annotation.OperLog;
import com.jzone.common.pojo.PageResult;
import com.jzone.common.result.ResultBean;
import com.jzone.system.dto.SysDictItemDTO;
import com.jzone.system.dto.SysDictTypeDTO;
import com.jzone.system.dto.SysDictTypeQueryDTO;
import com.jzone.system.service.SysDictService;
import com.jzone.system.vo.SysDictItemVO;
import com.jzone.system.vo.SysDictTypeVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "系统管理-字典管理")
@RestController
@RequestMapping("/sys/dict")
@RequiredArgsConstructor
public class SysDictController {

    private final SysDictService dictService;

    @SaCheckPermission("sys:dict:query")
    @Operation(summary = "分页查询字典类型")
    @GetMapping("/type/page")
    public ResultBean<PageResult<SysDictTypeVO>> typePage(@Valid SysDictTypeQueryDTO query) {
        return ResultBean.ok(dictService.pageType(query));
    }

    @OperLog(title = "字典管理-新增类型")
    @SaCheckPermission("sys:dict:create")
    @Operation(summary = "新增字典类型")
    @PostMapping("/type")
    public ResultBean<Void> createType(@Valid @RequestBody SysDictTypeDTO dto) {
        dictService.createType(dto);
        return ResultBean.ok();
    }

    @OperLog(title = "字典管理-编辑类型")
    @SaCheckPermission("sys:dict:update")
    @Operation(summary = "编辑字典类型")
    @PutMapping("/type/{id}")
    public ResultBean<Void> updateType(@PathVariable("id") Long id, @Valid @RequestBody SysDictTypeDTO dto) {
        dictService.updateType(id, dto);
        return ResultBean.ok();
    }

    @OperLog(title = "字典管理-删除类型")
    @SaCheckPermission("sys:dict:delete")
    @Operation(summary = "删除字典类型")
    @DeleteMapping("/type/{id}")
    public ResultBean<Void> deleteType(@PathVariable("id") Long id) {
        dictService.deleteType(id);
        return ResultBean.ok();
    }

    @SaCheckPermission("sys:dict:query")
    @Operation(summary = "查询字典项列表")
    @GetMapping("/item/list")
    public ResultBean<List<SysDictItemVO>> listItems(@RequestParam("dictType") String dictType) {
        return ResultBean.ok(dictService.listItemsByType(dictType));
    }

    @Operation(summary = "根据字典类型获取启用字典项")
    @GetMapping("/item/{dictType}")
    public ResultBean<List<SysDictItemVO>> getDictItems(@PathVariable("dictType") String dictType) {
        return ResultBean.ok(dictService.listEnabledItemsByType(dictType));
    }

    @OperLog(title = "字典管理-新增字典项")
    @SaCheckPermission("sys:dict:create")
    @Operation(summary = "新增字典项")
    @PostMapping("/item")
    public ResultBean<Void> createItem(@Valid @RequestBody SysDictItemDTO dto) {
        dictService.createItem(dto);
        return ResultBean.ok();
    }

    @OperLog(title = "字典管理-编辑字典项")
    @SaCheckPermission("sys:dict:update")
    @Operation(summary = "编辑字典项")
    @PutMapping("/item/{id}")
    public ResultBean<Void> updateItem(@PathVariable("id") Long id, @Valid @RequestBody SysDictItemDTO dto) {
        dictService.updateItem(id, dto);
        return ResultBean.ok();
    }

    @OperLog(title = "字典管理-删除字典项")
    @SaCheckPermission("sys:dict:delete")
    @Operation(summary = "删除字典项")
    @DeleteMapping("/item/{id}")
    public ResultBean<Void> deleteItem(@PathVariable("id") Long id) {
        dictService.deleteItem(id);
        return ResultBean.ok();
    }

    @OperLog(title = "字典管理-刷新缓存")
    @SaCheckPermission("sys:dict:update")
    @Operation(summary = "刷新字典缓存")
    @DeleteMapping("/cache/{dictType}")
    public ResultBean<Void> refreshCache(@PathVariable("dictType") String dictType) {
        dictService.refreshDictCache(dictType);
        return ResultBean.ok();
    }
}
