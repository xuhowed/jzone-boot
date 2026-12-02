package com.jzone.module.demo.middleware.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 多级缓存体验 VO
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DemoCacheVO {

    private String cacheKey;
    private Object cacheValue;
    private Boolean hit;
}
