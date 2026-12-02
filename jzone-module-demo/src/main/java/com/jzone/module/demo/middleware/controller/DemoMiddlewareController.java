package com.jzone.module.demo.middleware.controller;

import com.jzone.common.result.ResultBean;
import com.jzone.module.demo.middleware.dto.DemoCacheDTO;
import com.jzone.module.demo.middleware.dto.DemoMqMessageDTO;
import com.jzone.module.demo.middleware.service.DemoMiddlewareService;
import com.jzone.module.demo.middleware.vo.DemoCacheVO;
import com.jzone.module.demo.middleware.vo.DemoConsoleLinkVO;
import com.jzone.module.demo.middleware.vo.DemoFileUploadVO;
import com.jzone.module.demo.middleware.vo.DemoMqMessageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Tag(name = "示例模块-中间件体验")
@RestController
@RequestMapping("/demo/middleware")
@RequiredArgsConstructor
public class DemoMiddlewareController {

    private final DemoMiddlewareService middlewareService;

    @Operation(summary = "获取中间件控制台入口")
    @GetMapping("/consoles")
    public ResultBean<List<DemoConsoleLinkVO>> listConsoles() {
        return ResultBean.ok(middlewareService.listConsoles());
    }

    @Operation(summary = "发送 RocketMQ 示例消息")
    @PostMapping("/rocketmq/send")
    public ResultBean<DemoMqMessageVO> sendMqMessage(@Valid @RequestBody DemoMqMessageDTO dto) {
        return ResultBean.ok(middlewareService.sendMqMessage(dto));
    }

    @Operation(summary = "查询 RocketMQ 示例消费者最近接收消息")
    @GetMapping("/rocketmq/messages")
    public ResultBean<List<DemoMqMessageVO>> listReceivedMqMessages() {
        return ResultBean.ok(middlewareService.listReceivedMqMessages());
    }

    @Operation(summary = "清空 RocketMQ 示例消费者接收消息")
    @DeleteMapping("/rocketmq/messages")
    public ResultBean<Void> clearReceivedMqMessages() {
        middlewareService.clearReceivedMqMessages();
        return ResultBean.ok();
    }

    @Operation(summary = "上传文件到 MinIO")
    @PostMapping("/minio/upload")
    public ResultBean<DemoFileUploadVO> uploadFile(@RequestParam("file") MultipartFile file,
                                                   @RequestParam(value = "folderPath", required = false) String folderPath) {
        return ResultBean.ok(middlewareService.uploadFile(file, folderPath));
    }

    @Operation(summary = "写入多级缓存")
    @PostMapping("/cache")
    public ResultBean<Void> putCache(@Valid @RequestBody DemoCacheDTO dto) {
        middlewareService.putCache(dto);
        return ResultBean.ok();
    }

    @Operation(summary = "读取多级缓存")
    @GetMapping("/cache")
    public ResultBean<DemoCacheVO> getCache(@RequestParam("cacheKey") String cacheKey) {
        return ResultBean.ok(middlewareService.getCache(cacheKey));
    }

    @Operation(summary = "删除多级缓存")
    @DeleteMapping("/cache")
    public ResultBean<Void> evictCache(@RequestParam("cacheKey") String cacheKey) {
        middlewareService.evictCache(cacheKey);
        return ResultBean.ok();
    }
}
