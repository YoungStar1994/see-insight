package com.insight.service.impl;

import com.insight.service.SmsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import jakarta.annotation.Resource;
import java.util.Random;
import java.util.concurrent.TimeUnit;

/**
 * 短信服务实现类，用于发送和验证短信验证码
 */
@Service
@Slf4j
public class SmsServiceImpl implements SmsService {

    // 短信服务配置
    @Value("${sms.accessKeyId}")
    private String accessKeyId;

    @Value("${sms.accessKeySecret}")
    private String accessKeySecret;

    @Value("${sms.signName}")
    private String signName;

    @Value("${sms.templateCode}")
    private String templateCode;

    // Redis 模板
    @Resource
    private RedisTemplate<String, String> redisTemplate;



    /**
     * 发送短信验证码
     * @param phone 手机号
     * @param deviceId 设备唯一标识
     * @param ip 请求IP
     * @return 发送结果
     */
    @Override
    public boolean sendSmsCode(String phone, String deviceId, String ip) {
        log.info("Sending SMS code to phone: {}, deviceId: {}, ip: {}", phone, deviceId, ip);

        // 1. 检查是否被限流
        if (isLimited(deviceId, ip)) {
            log.warn("Sending SMS code is limited for deviceId: {} or ip: {}", deviceId, ip);
            return false;
        }

        // 2. 检查1分钟内发送次数
        if (!checkSendLimit(deviceId, ip)) {
            log.warn("Send frequency exceeded for deviceId: {} or ip: {}", deviceId, ip);
            return false;
        }

        // 3. 生成6位随机验证码
        String code = generateCode();
        log.debug("Generated SMS code: {} for phone: {}", code, phone);

        // 4. 调用短信服务发送验证码（当前为模拟实现）
        boolean sent = sendSms(phone, code);

        // 5. 如果发送成功，将验证码存入缓存
        if (sent) {
            // 存储验证码到 Redis，5分钟过期
            String codeKey = "sms:code:" + phone;
            redisTemplate.opsForValue().set(codeKey, code, 5, TimeUnit.MINUTES);
            log.info("SMS code sent successfully to phone: {}", phone);
        } else {
            log.error("Failed to send SMS code to phone: {}", phone);
        }

        return sent;
    }

    /**
     * 验证短信验证码
     * @param phone 手机号
     * @param code 验证码
     * @return 验证结果
     */
    @Override
    public boolean verifySmsCode(String phone, String code) {
        log.info("Verifying SMS code for phone: {}", phone);

        // 从 Redis 中获取验证码
        String codeKey = "sms:code:" + phone;
        String cachedCode = redisTemplate.opsForValue().get(codeKey);

        // 验证验证码是否正确
        boolean verified = StringUtils.hasText(cachedCode) && cachedCode.equals(code);

        if (verified) {
            // 验证成功后，删除 Redis 中的验证码
            redisTemplate.delete(codeKey);
            log.info("SMS code verified successfully for phone: {}", phone);
        } else {
            log.warn("SMS code verification failed for phone: {}", phone);
        }

        return verified;
    }

    /**
     * 检查是否被限流
     * @param deviceId 设备唯一标识
     * @param ip 请求IP
     * @return 是否被限流
     */
    private boolean isLimited(String deviceId, String ip) {
        String deviceLimitKey = "sms:limit:device:" + deviceId;
        String ipLimitKey = "sms:limit:ip:" + ip;

        Boolean deviceLimited = redisTemplate.hasKey(deviceLimitKey);
        Boolean ipLimited = redisTemplate.hasKey(ipLimitKey);

        return (deviceLimited != null && deviceLimited) || (ipLimited != null && ipLimited);
    }

    /**
     * 检查1分钟内发送次数
     * @param deviceId 设备唯一标识
     * @param ip 请求IP
     * @return 是否允许发送
     */
    private boolean checkSendLimit(String deviceId, String ip) {
        String deviceCountKey = "sms:count:device:" + deviceId;
        String ipCountKey = "sms:count:ip:" + ip;

        // 检查设备发送次数
        Integer deviceCount = redisTemplate.opsForValue().get(deviceCountKey) != null 
                ? Integer.parseInt(redisTemplate.opsForValue().get(deviceCountKey)) 
                : 0;

        // 检查IP发送次数
        Integer ipCount = redisTemplate.opsForValue().get(ipCountKey) != null 
                ? Integer.parseInt(redisTemplate.opsForValue().get(ipCountKey)) 
                : 0;

        // 如果超过限制，设置限流
        if (deviceCount >= 3 || ipCount >= 3) {
            setLimit(deviceId, ip);
            return false;
        }

        // 增加计数，1分钟过期
        redisTemplate.opsForValue().increment(deviceCountKey);
        redisTemplate.expire(deviceCountKey, 1, TimeUnit.MINUTES);

        redisTemplate.opsForValue().increment(ipCountKey);
        redisTemplate.expire(ipCountKey, 1, TimeUnit.MINUTES);

        return true;
    }

    /**
     * 设置限流
     * @param deviceId 设备唯一标识
     * @param ip 请求IP
     */
    private void setLimit(String deviceId, String ip) {
        String deviceLimitKey = "sms:limit:device:" + deviceId;
        String ipLimitKey = "sms:limit:ip:" + ip;

        // 设置限流，3分钟过期
        redisTemplate.opsForValue().set(deviceLimitKey, "1", 3, TimeUnit.MINUTES);
        redisTemplate.opsForValue().set(ipLimitKey, "1", 3, TimeUnit.MINUTES);

        log.info("Set SMS limit for deviceId: {} and ip: {} for 3 minutes", deviceId, ip);
    }

    /**
     * 生成6位随机验证码
     */
    private String generateCode() {
        Random random = new Random();
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < 6; i++) {
            code.append(random.nextInt(10));
        }
        return code.toString();
    }

    /**
     * 调用短信服务发送验证码（模拟实现）
     */
    private boolean sendSms(String phone, String code) {
        // 实际项目中，这里应该调用第三方短信服务API
        // 例如阿里云短信服务、腾讯云短信服务等
        log.debug("Calling SMS service to send code: {} to phone: {}", code, phone);
        log.debug("SMS service config - accessKeyId: {}, signName: {}, templateCode: {}", 
                accessKeyId, signName, templateCode);
        
        // 模拟发送成功
        return true;
    }
}
