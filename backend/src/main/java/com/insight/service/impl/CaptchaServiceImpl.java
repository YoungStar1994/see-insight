package com.insight.service.impl;

import com.insight.service.CaptchaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 验证码服务实现类，用于生成和验证验证码
 */
@Service
@Slf4j
public class CaptchaServiceImpl implements CaptchaService {

    // Redis 模板
    @Resource
    private RedisTemplate<String, String> redisTemplate;

    // 字符集：数字和字母（包含大小写）
    private static final String CHARACTERS = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int CAPTCHA_LENGTH = 6;

    /**
     * 生成验证码
     * @param ip 请求IP
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @return 生成的验证码
     */
    @Override
    public String generateCaptcha(String ip, String deviceId, String phone) {
        // 生成缓存键
        String key = generateKey(ip, deviceId, phone);
        log.info("Generating captcha for key: {}", key);

        // 生成6位验证码
        String captcha = generateRandomString();
        log.debug("Generated captcha: {} for key: {}", captcha, key);

        // 存储验证码到 Redis，60秒过期
        redisTemplate.opsForValue().set(key, captcha, 60, TimeUnit.SECONDS);
        log.info("Captcha stored in Redis with key: {} and expiration: 60s", key);

        return captcha;
    }

    /**
     * 验证验证码
     * @param ip 请求IP
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @param captcha 待验证的验证码
     * @return 验证结果
     */
    @Override
    public boolean verifyCaptcha(String ip, String deviceId, String phone, String captcha) {
        // 生成缓存键
        String key = generateKey(ip, deviceId, phone);
        log.info("Verifying captcha for key: {}", key);

        // 从 Redis 中获取验证码
        String storedCaptcha = redisTemplate.opsForValue().get(key);

        // 验证验证码（不区分大小写）
        boolean verified = storedCaptcha != null && storedCaptcha.equalsIgnoreCase(captcha);

        if (verified) {
            // 验证成功后，删除 Redis 中的验证码
            redisTemplate.delete(key);
            log.info("Captcha verified successfully for key: {}", key);
        } else {
            log.warn("Captcha verification failed for key: {}", key);
        }

        return verified;
    }

    /**
     * 生成缓存键
     */
    private String generateKey(String ip, String deviceId, String phone) {
        // 使用 MD5 生成唯一键
        String rawKey = ip + "_" + deviceId + "_" + phone;
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(rawKey.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error("Error generating key: {}", e.getMessage());
            // 如果 MD5 不可用，使用原始字符串
            return rawKey;
        }
    }

    /**
     * 生成随机字符串
     */
    private String generateRandomString() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder(CAPTCHA_LENGTH);
        for (int i = 0; i < CAPTCHA_LENGTH; i++) {
            sb.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        return sb.toString();
    }
}
