package com.insight.service.impl;

import com.insight.entity.User;
import com.insight.mapper.UserMapper;
import com.insight.service.AuthTokenService;
import com.insight.service.CaptchaService;
import com.insight.service.SmsService;
import com.insight.service.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 用户服务实现类，用于处理用户相关的业务逻辑
 */
@Service
@Slf4j
public class UserServiceImpl implements UserService {

    // 安全随机数生成器（用于用户名、密码等随机值）
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Autowired
    private SmsService smsService;

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private AuthTokenService authTokenService;

    /**
     * 生成验证码
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @param ip 请求IP
     * @return CaptchaResult 包含 key、image、code
     */
    @Override
    public CaptchaService.CaptchaResult generateCaptcha(String deviceId, String phone, String ip) {
        log.info("Generate captcha request from IP: {}, deviceId: {}, phone: {}", ip, deviceId, phone);
        return captchaService.generateCaptcha(ip, deviceId, phone);
    }

    /**
     * 验证验证码
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @param captchaKey 验证码 Redis key（UUID）
     * @param captcha 用户输入的验证码
     * @param ip 请求IP
     * @return 验证结果
     */
    @Override
    public boolean verifyCaptcha(String deviceId, String phone, String captchaKey, String captcha, String ip) {
        log.info("Verify captcha request from IP: {}, deviceId: {}, phone: {}, captchaKey: {}, captcha: {}",
                ip, deviceId, phone, captchaKey, captcha);
        return captchaService.verifyCaptcha(ip, deviceId, phone, captchaKey, captcha);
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
    private String sha256Encrypt(String str) {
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
        user.setPassword(sha256Encrypt(password)); // 使用SHA-256加密密码
        user.setName(name);
        
        // 生成UUID并设置到用户对象
        String uuid = UUID.randomUUID().toString();
        user.setUuid(uuid);

        userMapper.insert(user);
        log.info("User registered successfully with phone: {}", phone);

        return buildAuthResult(user, "注册成功");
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
        String encryptedPassword = sha256Encrypt(password);
        if (!encryptedPassword.equals(existingUser.getPassword())) {
            log.warn("Invalid password for phone: {}", phone);
            Map<String, Object> result = new HashMap<>();
            result.put("success", false);
            result.put("message", "密码错误");
            return result;
        }

        // 登录成功，返回用户信息和token
        log.info("Phone login successful for phone: {}", phone);
        return buildAuthResult(existingUser, "登录成功");
    }

    @Override
    public Map<String, Object> refreshAccessToken(String refreshToken) {
        Map<String, Object> tokenResult = authTokenService.refreshAccessToken(refreshToken);
        if (tokenResult == null) {
            return Map.of(
                    "success", false,
                    "message", "refreshToken 无效或已过期"
            );
        }

        Map<String, Object> result = new HashMap<>(tokenResult);
        result.put("success", true);
        result.put("message", "刷新成功");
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
        String encryptedPassword = sha256Encrypt(newPassword);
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

    @Override
    public User getCurrentUser(Long userId) {
        if (userId == null) {
            return null;
        }

        if (userId == 0L) {
            User guestUser = new User();
            guestUser.setId(0L);
            guestUser.setName("游客");
            guestUser.setPhone("");
            guestUser.setUuid("guest");
            return guestUser;
        }

        User user = userMapper.findById(userId);
        if (user == null) {
            return null;
        }

        user.setPassword(null);
        return user;
    }

    @Override
    public void logout(String token) {
        if (token == null || token.isBlank() || token.startsWith("guest-")) {
            return;
        }

        boolean revokedManagedToken = authTokenService.revokeByAccessToken(token);
        if (revokedManagedToken) {
            return;
        }

        User user = userMapper.findByUuid(token);
        if (user == null) {
            return;
        }

        user.setUuid(UUID.randomUUID().toString());
        userMapper.update(user);
        log.info("Legacy token revoked for userId: {}", user.getId());
    }

    /**
     * 短信验证码登录/注册
     * 用户未注册则自动注册并登录，已注册则直接登录
     * @param phone 手机号
     * @param code 短信验证码
     * @return 登录结果
     */
    @Override
    public Map<String, Object> loginByCode(String phone, String code) {
        log.info("Login by code request for phone: {}", phone);

        // 1. 基本参数校验
        if (phone == null || phone.isBlank()) {
            return Map.of("success", false, "message", "手机号不能为空");
        }
        if (code == null || code.isBlank()) {
            return Map.of("success", false, "message", "验证码不能为空");
        }

        // 2. 手机号格式校验（中国大陆手机号）
        if (!phone.matches("^1[3-9]\\d{9}$")) {
            return Map.of("success", false, "message", "手机号格式不正确");
        }

        // 3. 短信验证码校验
        if (!smsService.verifySmsCode(phone, code)) {
            log.warn("Invalid SMS code for phone: {}", phone);
            return Map.of("success", false, "message", "验证码无效或已过期");
        }

        // 4. 查询用户
        User existingUser = userMapper.findByPhone(phone);

        if (existingUser == null) {
            // 5. 未注册 → 自动注册
            String uuid = UUID.randomUUID().toString();
            existingUser = new User();
            existingUser.setPhone(phone);
            // 使用 SecureRandom 生成 16 位随机密码（存储为 SHA-256 哈希）
            String randomPassword = generateSecureRandomString(16);
            existingUser.setPassword(sha256Encrypt(randomPassword));
            existingUser.setName("用户" + generateSecureRandomString(4, false));
            existingUser.setUuid(uuid);
            userMapper.insert(existingUser);
            log.info("Auto-registered new user with phone: {}", phone);
        } else {
            log.info("Existing user logged in with phone: {}", phone);
        }

        // 6. 返回登录结果（脱敏：不返回 password 等敏感字段）
        return buildAuthResult(existingUser, "登录成功");
    }

    private Map<String, Object> buildAuthResult(User user, String message) {
        Map<String, Object> result = new HashMap<>(authTokenService.issueTokens(user));
        result.put("success", true);
        result.put("message", message);
        result.put("user", buildSafeUser(user));
        return result;
    }

    private Map<String, Object> buildSafeUser(User user) {
        Map<String, Object> safeUser = new HashMap<>();
        safeUser.put("id", user.getId());
        safeUser.put("uuid", user.getUuid());
        safeUser.put("name", user.getName());
        safeUser.put("nickname", user.getName());
        safeUser.put("phone", user.getPhone());
        safeUser.put("email", user.getEmail());
        return safeUser;
    }

    /**
     * 生成安全的随机字符串
     * @param length 长度
     * @param includeLetters 是否包含字母（否则仅数字）
     * @return 随机字符串
     */
    private String generateSecureRandomString(int length, boolean includeLetters) {
        String chars = includeLetters
                ? "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghjkmnpqrstuvwxyz23456789"
                : "23456789";
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(chars.charAt(SECURE_RANDOM.nextInt(chars.length())));
        }
        return sb.toString();
    }

    /**
     * 生成仅数字的随机字符串（默认不包含字母）
     * @param length 长度
     * @return 随机数字字符串
     */
    private String generateSecureRandomString(int length) {
        return generateSecureRandomString(length, false);
    }
}
