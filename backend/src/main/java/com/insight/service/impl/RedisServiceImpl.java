package com.insight.service.impl;

import com.insight.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * Redis服务实现类，用于处理Redis操作
 */
@Service
@Slf4j
public class RedisServiceImpl implements RedisService {

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Override
    public void set(String key, Object value) {
        log.debug("Setting Redis key: {}, value: {}", key, value);
        redisTemplate.opsForValue().set(key, value);
        log.info("Redis key set successfully: {}", key);
    }

    @Override
    public void set(String key, Object value, long timeout, TimeUnit unit) {
        log.debug("Setting Redis key: {}, value: {}, timeout: {}, unit: {}", key, value, timeout, unit);
        redisTemplate.opsForValue().set(key, value, timeout, unit);
        log.info("Redis key set successfully with expiration: {}", key);
    }

    @Override
    public Object get(String key) {
        log.debug("Getting Redis key: {}", key);
        Object value = redisTemplate.opsForValue().get(key);
        log.info("Redis key retrieved: {}, value: {}", key, value);
        return value;
    }

    @Override
    public void delete(String key) {
        log.debug("Deleting Redis key: {}", key);
        redisTemplate.delete(key);
        log.info("Redis key deleted: {}", key);
    }

    @Override
    public boolean exists(String key) {
        log.debug("Checking if Redis key exists: {}", key);
        boolean exists = Boolean.TRUE.equals(redisTemplate.hasKey(key));
        log.info("Redis key exists: {}, status: {}", key, exists);
        return exists;
    }
}
