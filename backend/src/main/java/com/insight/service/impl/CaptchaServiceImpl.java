package com.insight.service.impl;

import com.insight.service.CaptchaService;
import com.insight.util.CaptchaUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.UUID;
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

    // 验证码有效期（秒）
    private static final int CAPTCHA_TTL = 60;

    /**
     * 生成验证码（返回图片和验证码，用于前端展示）
     * @param ip 请求IP
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @return CaptchaResult 包含图片Base64和验证码
     */
    @Override
    public CaptchaService.CaptchaResult generateCaptcha(String ip, String deviceId, String phone) {
        String redisKey = "captcha:" + UUID.randomUUID().toString().replace("-", "");
        log.info("Generating captcha for redisKey: {}", redisKey);

        // 使用 CaptchaUtil 生成图片
        CaptchaUtil.CaptchaResult captchaResult = CaptchaUtil.generate();
        String captchaCode = captchaResult.getCode();
        String base64Image = captchaResult.getImage();

        // 存储验证码到 Redis，60秒过期
        redisTemplate.opsForValue().set(redisKey, captchaCode, CAPTCHA_TTL, TimeUnit.SECONDS);
        log.info("Captcha stored in Redis with key: {}, code: {}, expiration: {}s", redisKey, captchaCode, CAPTCHA_TTL);

        // 使用接口的 CaptchaResult 类型
        return new CaptchaService.CaptchaResult(redisKey, base64Image, captchaCode);
    }

    /**
     * 验证验证码
     * @param ip 请求IP
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @param captchaKey 验证码 Redis key（UUID）
     * @param userInput 用户输入的验证码
     * @return 验证结果
     */
    @Override
    public boolean verifyCaptcha(String ip, String deviceId, String phone, String captchaKey, String userInput) {
        String redisKey = "captcha:" + captchaKey;
        log.info("Verifying captcha for redisKey: {}", redisKey);

        // 从 Redis 中获取验证码
        String storedCaptcha = redisTemplate.opsForValue().get(redisKey);

        // 验证验证码（不区分大小写）
        boolean verified = storedCaptcha != null && storedCaptcha.equalsIgnoreCase(userInput);

        if (verified) {
            // 验证成功后，删除 Redis 中的验证码（一次性）
            redisTemplate.delete(redisKey);
            log.info("Captcha verified successfully for redisKey: {}", redisKey);
        } else {
            log.warn("Captcha verification failed for redisKey: {}, stored: {}, input: {}",
                    redisKey, storedCaptcha, userInput);
        }

        return verified;
    }
}
