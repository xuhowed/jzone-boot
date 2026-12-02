package com.jzone.module.demo.middleware.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * RocketMQ 体验消息 DTO
 */
@Data
public class DemoMqMessageDTO {

    @NotBlank(message = "消息内容不能为空")
    @Size(max = 2000, message = "消息内容最多2000个字符")
    private String content;
}
