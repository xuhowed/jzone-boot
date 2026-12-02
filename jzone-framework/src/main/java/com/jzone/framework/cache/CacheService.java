package com.jzone.framework.cache;

import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import org.redisson.api.RBucket;
import org.redisson.api.RedissonClient;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.function.Supplier;

/**
 * 多级缓存服务：L1(Caffeine) + L2(Redis)，Cache Aside 模式
 */
@Service
@RequiredArgsConstructor
public class CacheService {

    private final Cache<String, Object> localCache;
    private final RedissonClient redissonClient;

    /**
     * 读取缓存，未命中则通过 loader 加载并回填
     *
     * @param key      缓存 key
     * @param ttl      Redis 过期时间
     * @param loader   DB 查询函数
     */
    @SuppressWarnings("unchecked")
    public <T> T get(String key, Duration ttl, Supplier<T> loader) {
        // L1
        Object l1 = localCache.getIfPresent(key);
        if (l1 != null) {
            return (T) l1;
        }
        // L2
        RBucket<T> bucket = redissonClient.getBucket(key);
        T l2 = bucket.get();
        if (l2 != null) {
            localCache.put(key, l2);
            return l2;
        }
        // DB
        T value = loader.get();
        if (value != null) {
            bucket.set(value, ttl);
            localCache.put(key, value);
        }
        return value;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(String key, Class<T> type) {
        Object l1 = localCache.getIfPresent(key);
        if (l1 != null) {
            return type.isInstance(l1) ? (T) l1 : null;
        }
        RBucket<Object> bucket = redissonClient.getBucket(key);
        Object l2 = bucket.get();
        if (l2 != null) {
            localCache.put(key, l2);
            return type.isInstance(l2) ? (T) l2 : null;
        }
        return null;
    }

    public void put(String key, Object value, Duration ttl) {
        redissonClient.<Object>getBucket(key).set(value, ttl);
        localCache.put(key, value);
    }

    public void evict(String key) {
        redissonClient.getBucket(key).delete();
        localCache.invalidate(key);
    }

    public void evictByPrefix(String prefix) {
        redissonClient.getKeys().deleteByPattern(prefix + "*");
        localCache.invalidateAll();
    }
}
