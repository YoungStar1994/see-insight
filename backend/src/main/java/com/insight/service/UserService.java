package com.insight.service;

import com.insight.entity.User;
import java.util.Map;

/**
 * 用户服务接口，用于处理用户相关的业务逻辑
 */
public interface UserService {

    /**
     * 生成验证码
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @param ip 请求IP
     * @return CaptchaResult 包含 key、image、code
     */
    CaptchaService.CaptchaResult generateCaptcha(String deviceId, String phone, String ip);

    /**
     * 验证验证码
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @param captchaKey 验证码 Redis key（UUID）
     * @param captcha 用户输入的验证码
     * @param ip 请求IP
     * @return 验证结果
     */
    boolean verifyCaptcha(String deviceId, String phone, String captchaKey, String captcha, String ip);

    /**
     * 检查手机号是否已注册
     * @param phone 手机号
     * @return 是否已注册
     */
    boolean isPhoneRegistered(String phone);

    /**
     * 检查手机号是否已注册，并返回错误信息
     * @param phone 手机号
     * @return 如果手机号未注册，返回错误信息的Map；否则返回null
     */
    Map<String, Object> checkPhoneRegistered(String phone);

    /**
     * 检查手机号是否已存在（用于注册场景），并返回错误信息
     * @param phone 手机号
     * @return 如果手机号已存在，返回错误信息的Map；否则返回null
     */
    Map<String, Object> checkPhoneExists(String phone);

    /**
     * 验证短信验证码，并返回错误信息
     * @param phone 手机号
     * @param code 短信验证码
     * @return 如果验证码无效，返回错误信息的Map；否则返回null
     */
    Map<String, Object> verifySmsCode(String phone, String code);

    /**
     * 检查密码长度，并返回错误信息
     * @param password 密码
     * @return 如果密码长度不足，返回错误信息的Map；否则返回null
     */
    Map<String, Object> checkPasswordLength(String password);

    /**
     * 发送短信验证码
     * @param phone 手机号
     * @param deviceId 设备唯一标识
     * @param ip 请求IP
     * @return 发送结果
     */
    boolean sendSmsCode(String phone, String deviceId, String ip);

    /**
     * 手机号注册
     * @param phone 手机号
     * @param code 短信验证码
     * @param password 密码
     * @param name 用户名
     * @return 注册结果
     */
    Map<String, Object> register(String phone, String code, String password, String name);

    /**
     * 手机号登录
     * @param phone 手机号
     * @param password 密码
     * @return 登录结果
     */
    Map<String, Object> phoneLogin(String phone, String password);

    Map<String, Object> refreshAccessToken(String refreshToken);

    /**
     * 短信验证码登录/注册
     * 用户未注册则自动注册并登录，已注册则直接登录
     * @param phone 手机号
     * @param code 短信验证码
     * @return 登录结果
     */
    Map<String, Object> loginByCode(String phone, String code);

    /**
     * 根据短信验证码重置密码
     * @param phone 手机号
     * @param code 短信验证码
     * @param newPassword 新密码
     * @return 重置结果
     */
    Map<String, Object> resetPassword(String phone, String code, String newPassword);

    User getCurrentUser(Long userId);

    void logout(String token);
}
