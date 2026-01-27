package com.insight.service;

import java.util.concurrent.TimeUnit;

/**
 * Redis服务接口，用于处理Redis操作
 */
public interface RedisService {

    /**
     * 设置Redis键值对
     * @param key 键
     * @param value 值
     */
    void set(String key, Object value);

    /**
     * 设置带过期时间的Redis键值对
     * @param key 键
     * @param value 值
     * @param timeout 过期时间
     * @param unit 时间单位
     */
    void set(String key, Object value, long timeout, TimeUnit unit);

    /**
     * 获取Redis键对应的值
     * @param key 键
     * @return 对应的值
     */
    Object get(String key);

    /**
     * 删除Redis键
     * @param key 键
     */
    void delete(String key);

    /**
     * 检查Redis键是否存在
     * @param key 键
     * @return 是否存在
     */
    boolean exists(String key);
}
