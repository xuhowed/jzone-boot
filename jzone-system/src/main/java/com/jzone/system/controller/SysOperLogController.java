package com.jzone.system.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.jzone.common.pojo.PageResult;
import com.jzone.common.result.ResultBean;
import com.jzone.system.dto.SysOperLogQueryDTO;
import com.jzone.system.service.SysOperLogService;
import com.jzone.system.vo.SysOperLogVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "系统管理-操作日志")
@RestController
@RequestMapping("/sys/oper-log")
@RequiredArgsConstructor
public class SysOperLogController {

    private final SysOperLogService operLogService;

    @SaCheckPermission("sys:operlog:query")
    @Operation(summary = "分页查询操作日志")
    @GetMapping("/page")
    public ResultBean<PageResult<SysOperLogVO>> page(@Valid SysOperLogQueryDTO query) {
        return ResultBean.ok(operLogService.page(query));
    }

    @SaCheckPermission("sys:operlog:delete")
    @Operation(summary = "删除操作日志")
    @DeleteMapping("/{operId}")
    public ResultBean<Void> delete(@PathVariable("operId") Long operId) {
        operLogService.delete(operId);
        return ResultBean.ok();
    }
}
