package com.jzone.module.demo.product.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.jzone.common.pojo.PageResult;
import com.jzone.common.result.ResultBean;
import com.jzone.module.demo.product.dto.DemoProductDTO;
import com.jzone.module.demo.product.dto.DemoProductQueryDTO;
import com.jzone.module.demo.product.service.DemoProductService;
import com.jzone.module.demo.product.vo.DemoProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "示例模块-商品管理")
@RestController
@RequestMapping("/demo/product")
@RequiredArgsConstructor
public class DemoProductController {

    private final DemoProductService productService;

    @SaCheckPermission("demo:product:query")
    @Operation(summary = "分页查询商品列表")
    @GetMapping("/page")
    public ResultBean<PageResult<DemoProductVO>> page(@Valid DemoProductQueryDTO query) {
        return ResultBean.ok(productService.page(query));
    }

    @SaCheckPermission("demo:product:query")
    @Operation(summary = "获取商品详情")
    @GetMapping("/{id}")
    public ResultBean<DemoProductVO> getById(@PathVariable("id") Long id) {
        return ResultBean.ok(productService.getById(id));
    }

    @SaCheckPermission("demo:product:create")
    @Operation(summary = "新增商品")
    @PostMapping
    public ResultBean<Void> create(@Valid @RequestBody DemoProductDTO dto) {
        productService.create(dto);
        return ResultBean.ok();
    }

    @SaCheckPermission("demo:product:update")
    @Operation(summary = "编辑商品")
    @PutMapping("/{id}")
    public ResultBean<Void> update(@PathVariable("id") Long id, @Valid @RequestBody DemoProductDTO dto) {
        productService.update(id, dto);
        return ResultBean.ok();
    }

    @SaCheckPermission("demo:product:delete")
    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public ResultBean<Void> delete(@PathVariable("id") Long id) {
        productService.delete(id);
        return ResultBean.ok();
    }

    @SaCheckPermission("demo:product:export")
    @Operation(summary = "导出商品")
    @GetMapping("/export")
    public void export(@Valid DemoProductQueryDTO query, HttpServletResponse response) {
        productService.export(query, response);
    }

    @SaCheckPermission("demo:product:import")
    @Operation(summary = "导入商品")
    @PostMapping("/import")
    public ResultBean<Void> importExcel(@RequestParam("file") MultipartFile file) {
        productService.importExcel(file);
        return ResultBean.ok();
    }

    @SaCheckPermission("demo:product:import")
    @Operation(summary = "下载商品导入模板")
    @GetMapping("/template")
    public void template(HttpServletResponse response) {
        productService.downloadTemplate(response);
    }
}
