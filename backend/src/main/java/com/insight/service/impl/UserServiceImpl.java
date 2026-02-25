package com.insight.service.impl;

import com.insight.entity.User;
import com.insight.mapper.UserMapper;
import com.insight.service.CaptchaService;
import com.insight.service.SmsService;
import com.insight.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 用户服务实现类，用于处理用户相关的业务逻辑
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    @Autowired
    private SmsService smsService;

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private UserMapper userMapper;

    /**
     * 生成验证码
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @param ip 请求IP
     * @return 生成的验证码
     */
    @Override
    public String generateCaptcha(String deviceId, String phone, String ip) {
        log.info("Generate captcha request from IP: {}, deviceId: {}, phone: {}", ip, deviceId, phone);
        return captchaService.generateCaptcha(ip, deviceId, phone);
    }

    /**
     * 验证验证码
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @param captcha 验证码
     * @param ip 请求IP
     * @return 验证结果
     */
    @Override
    public boolean verifyCaptcha(String deviceId, String phone, String captcha, String ip) {
        log.info("Verify captcha request from IP: {}, deviceId: {}, phone: {}, captcha: {}", ip, deviceId, phone, captcha);
        return captchaService.verifyCaptcha(ip, deviceId, phone, captcha);
    }

    /**
     * 检查手机号是否已注册
     * @param phone 手机号
     * @return 是否已注册
     */
    @Override
    public boolean isPhoneRegistered(String phone) {
        log.info("Check if phone is registered: {}", phone);
        User existingUser = userMapper.findByPhone(phone);
        return existingUser != null;
    }

    /**
     * 检查手机号是否已注册，并返回错误信息
     * @param phone 手机号
     * @return 如果手机号未注册，返回错误信息的Map；否则返回null
     */
    @Override
    public Map<String, Object> checkPhoneRegistered(String phone) {
        if (!isPhoneRegistered(phone)) {
            log.warn("Phone number not registered: {}", phone);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "手机号未注册");
            return result;
        }
        return null;
    }

    /**
     * 检查手机号是否已存在（用于注册场景），并返回错误信息
     * @param phone 手机号
     * @return 如果手机号已存在，返回错误信息的Map；否则返回null
     */
    @Override
    public Map<String, Object> checkPhoneExists(String phone) {
        if (isPhoneRegistered(phone)) {
            log.warn("Phone number already registered: {}", phone);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "手机号已注册");
            return result;
        }
        return null;
    }

    /**
     * 验证短信验证码，并返回错误信息
     * @param phone 手机号
     * @param code 短信验证码
     * @return 如果验证码无效，返回错误信息的Map；否则返回null
     */
    @Override
    public Map<String, Object> verifySmsCode(String phone, String code) {
        boolean verified = smsService.verifySmsCode(phone, code);
        if (!verified) {
            log.warn("Invalid SMS code for phone: {}", phone);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "验证码无效或已过期");
            return result;
        }
        return null;
    }

    /**
     * 检查密码长度，并返回错误信息
     * @param password 密码
     * @return 如果密码长度不足，返回错误信息的Map；否则返回null
     */
    @Override
    public Map<String, Object> checkPasswordLength(String password) {
        if (password == null || password.length() < 6) {
            log.warn("Password too short");
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "密码长度不能少于6位");
            return result;
        }
        return null;
    }

    /**
     * 发送短信验证码
     * @param phone 手机号
     * @param deviceId 设备唯一标识
     * @param ip 请求IP
     * @return 发送结果
     */
    @Override
    public boolean sendSmsCode(String phone, String deviceId, String ip) {
        log.info("Send SMS code request from IP: {}, deviceId: {}, phone: {}", ip, deviceId, phone);

        // 发送短信验证码（无论手机号是否已注册，都允许发送，以支持重置密码功能）
        return smsService.sendSmsCode(phone, deviceId, ip);
    }

    /**
     * 密码哈希加密，使用 SHA-256 加盐，替代原有的不安全 MD5
     * @param str 待加密明文密码
     * @return 加密后的哈希字符串
     */
    private String md5Encrypt(String str) {
        try {
            // 使用静态常量强盐值（实际生产中应从配置读取或每个用户独立生成随机盐）
            String salt = "S3e!nS1ghT#2026_xY@9";
            String saltedPass = str + salt;
            
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(saltedPass.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                String hex = Integer.toHexString(b & 0xff);
                if (hex.length() == 1) {
                    sb.append("0");
                }
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            log.error("Hash encryption error: {}", e.getMessage());
            throw new RuntimeException("系统加密算法异常", e);
        }
    }

    /**
     * 手机号注册
     * @param phone 手机号
     * @param code 短信验证码
     * @param password 密码
     * @param name 用户名
     * @return 注册结果
     */
    @Override
    public Map<String, Object> register(String phone, String code, String password, String name) {
        log.info("Register request for phone: {}", phone);

        // 验证短信验证码
        Map<String, Object> smsError = verifySmsCode(phone, code);
        if (smsError != null) {
            return smsError;
        }

        // 检查手机号是否已存在
        Map<String, Object> phoneError = checkPhoneExists(phone);
        if (phoneError != null) {
            return phoneError;
        }

        // 检查密码长度
        Map<String, Object> passwordError = checkPasswordLength(password);
        if (passwordError != null) {
            return passwordError;
        }

        // 创建新用户
        User user = new User();
        user.setPhone(phone);
        user.setPassword(md5Encrypt(password)); // 使用MD5加密密码
        user.setName(name);
        
        // 生成UUID并设置到用户对象
        String uuid = UUID.randomUUID().toString();
        user.setUuid(uuid);

        userMapper.insert(user);
        log.info("User registered successfully with phone: {}", phone);

        // 使用UUID作为登录凭证
        String token = uuid;

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "注册成功");
        result.put("user", user);
        result.put("token", token);

        return result;
    }

    /**
     * 手机号登录
     * @param phone 手机号
     * @param password 密码
     * @return 登录结果
     */
    @Override
    public Map<String, Object> phoneLogin(String phone, String password) {
        log.info("Phone login request for phone: {}", phone);

        // 检查手机号是否已注册
        Map<String, Object> phoneError = checkPhoneRegistered(phone);
        if (phoneError != null) {
            return phoneError;
        }
        
        // 获取用户信息
        User existingUser = userMapper.findByPhone(phone);

        // 验证密码
        String encryptedPassword = md5Encrypt(password);
        if (!encryptedPassword.equals(existingUser.getPassword())) {
            log.warn("Invalid password for phone: {}", phone);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "密码错误");
            return result;
        }

        // 登录成功，返回用户信息和token
        log.info("Phone login successful for phone: {}", phone);
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "登录成功");
        result.put("user", existingUser);
        result.put("token", existingUser.getUuid());

        return result;
    }

    /**
     * 根据短信验证码重置密码
     * @param phone 手机号
     * @param code 短信验证码
     * @param newPassword 新密码
     * @return 重置结果
     */
    @Override
    public Map<String, Object> resetPassword(String phone, String code, String newPassword) {
        log.info("Reset password request for phone: {}", phone);

        // 检查手机号是否已注册
        Map<String, Object> phoneError = checkPhoneRegistered(phone);
        if (phoneError != null) {
            return phoneError;
        }
        
        // 获取用户信息
        User existingUser = userMapper.findByPhone(phone);

        // 验证短信验证码
        Map<String, Object> smsError = verifySmsCode(phone, code);
        if (smsError != null) {
            return smsError;
        }

        // 检查新密码长度
        Map<String, Object> passwordError = checkPasswordLength(newPassword);
        if (passwordError != null) {
            return passwordError;
        }

        // 使用MD5加密新密码
        String encryptedPassword = md5Encrypt(newPassword);
        existingUser.setPassword(encryptedPassword);

        // 更新密码
        userMapper.update(existingUser);
        log.info("Password reset successfully for phone: {}", phone);

        // 返回重置结果
        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "密码重置成功");

        return result;
    }
}
