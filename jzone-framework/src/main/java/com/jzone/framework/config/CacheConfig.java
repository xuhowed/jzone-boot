package com.jzone.framework.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * 多级缓存配置：L1 Caffeine + L2 Redis(Redisson)
 *
 * 使用方式：注入 CacheService，调用 get/put/evict 方法，
 * 内部自动按 Cache Aside 模式操作 L1 → L2 → DB。
 */
@Configuration
public class CacheConfig {

    /** 本地缓存：最大 1000 条，写后 5 分钟过期 */
    @Bean
    public Cache<String, Object> localCache() {
        return Caffeine.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(5, TimeUnit.MINUTES)
                .recordStats()
                .build();
    }
}
