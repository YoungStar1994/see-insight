package com.insight.service;

/**
 * 短信服务接口，用于发送和验证短信验证码
 */
public interface SmsService {

    /**
     * 发送短信验证码
     * @param phone 手机号
     * @param deviceId 设备唯一标识
     * @param ip 请求IP
     * @return 发送结果
     */
    boolean sendSmsCode(String phone, String deviceId, String ip);

    /**
     * 验证短信验证码
     * @param phone 手机号
     * @param code 验证码
     * @return 验证结果
     */
    boolean verifySmsCode(String phone, String code);
}
