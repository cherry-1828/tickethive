package com.tickethive.booking.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.Duration;
import java.util.List;
import java.util.function.Supplier;

@Component
public class RedisCacheAside {

    private static final Logger log = LoggerFactory.getLogger(RedisCacheAside.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;
    private final Duration ttl;

    public RedisCacheAside(
            StringRedisTemplate redis,
            ObjectMapper mapper,
            @Value("${app.cache.ttl-seconds:300}") long ttlSeconds
    ) {
        this.redis = redis;
        this.mapper = mapper;
        this.ttl = Duration.ofSeconds(ttlSeconds);
    }

    public <T> T getOrLoad(String key, Class<T> type, Supplier<T> loader) {
        T cached = read(key, type);
        if (cached != null) {
            return cached;
        }
        T value = loader.get();
        write(key, value);
        return value;
    }

    public <T> List<T> getOrLoadList(String key, Class<T> elementType, Supplier<List<T>> loader) {
        try {
            String json = redis.opsForValue().get(key);
            if (json != null) {
                return mapper.readValue(json, mapper.getTypeFactory().constructCollectionType(List.class, elementType));
            }
        } catch (Exception ex) {
            log.warn("Redis get failed for {}: {}", key, ex.getMessage());
        }
        List<T> value = loader.get();
        write(key, value);
        return value;
    }

    public void evictAfterCommit(String... keys) {
        runAfterCommit(() -> evict(keys));
    }

    public void evict(String... keys) {
        for (String key : keys) {
            try {
                redis.delete(key);
            } catch (Exception ex) {
                log.warn("Redis delete failed for {}: {}", key, ex.getMessage());
            }
        }
    }

    private void runAfterCommit(Runnable action) {
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    action.run();
                }
            });
        } else {
            action.run();
        }
    }

    private <T> T read(String key, Class<T> type) {
        try {
            String json = redis.opsForValue().get(key);
            if (json == null) {
                return null;
            }
            return mapper.readValue(json, type);
        } catch (Exception ex) {
            log.warn("Redis get failed for {}: {}", key, ex.getMessage());
            return null;
        }
    }

    private void write(String key, Object value) {
        if (value == null) {
            return;
        }
        try {
            redis.opsForValue().set(key, mapper.writeValueAsString(value), ttl);
        } catch (Exception ex) {
            log.warn("Redis put failed for {}: {}", key, ex.getMessage());
        }
    }
}
