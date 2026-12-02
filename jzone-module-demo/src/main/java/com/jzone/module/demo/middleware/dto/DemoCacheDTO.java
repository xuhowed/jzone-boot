package com.jzone.module.demo.middleware.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 多级缓存体验 DTO
 */
@Data
public class DemoCacheDTO {

    @NotBlank(message = "缓存 Key 不能为空")
    @Size(max = 100, message = "缓存 Key 最多100个字符")
    private String cacheKey;

    @NotBlank(message = "缓存值不能为空")
    @Size(max = 1000, message = "缓存值最多1000个字符")
    private String cacheValue;

    @NotNull(message = "过期时间不能为空")
    @Min(value = 10, message = "过期时间不能小于10秒")
    @Max(value = 86400, message = "过期时间不能超过86400秒")
    private Long ttlSeconds = 300L;
}
