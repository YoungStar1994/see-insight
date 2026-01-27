package com.insight.service;

/**
 * 验证码服务接口，用于生成和验证验证码
 */
public interface CaptchaService {

    /**
     * 生成验证码
     * @param ip 请求IP
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @return 生成的验证码
     */
    String generateCaptcha(String ip, String deviceId, String phone);

    /**
     * 验证验证码
     * @param ip 请求IP
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @param captcha 待验证的验证码
     * @return 验证结果
     */
    boolean verifyCaptcha(String ip, String deviceId, String phone, String captcha);
}
