package com.insight.controller;

import com.insight.common.ResultBean;
import com.insight.entity.User;
import com.insight.service.CaptchaService;
import com.insight.service.UserService;
import com.insight.service.WechatService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/users")
@Slf4j
@Tag(name = "用户接口", description = "用户相关的接口")
public class UserController {

    @Autowired
    private WechatService wechatService;

    @Autowired
    private UserService userService;

    /**
     * 微信登录接口
     * @param code 微信登录临时凭证
     * @return 登录结果，包含用户信息和token
     */
    @PostMapping("/wechat/login")
    @Operation(summary = "微信登录", description = "使用微信登录临时凭证进行登录")
    public ResultBean wechatLogin(
            @Parameter(name = "code", description = "微信登录临时凭证", required = false, example = "071a1234567890abcdef")
            @RequestParam(required = false, defaultValue = "mock-code") String code) {
        log.info("Wechat login request with code: {}", code);
        try {
            Map<String, Object> result = wechatService.wechatLogin(code);
            log.info("Wechat login successful for user: {}", ((Map<String, Object>) result.get("user")).get("id"));
            return ResultBean.success(result);
        } catch (Exception e) {
            log.error("Error processing wechat login: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    /**
     * 生成验证码接口
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @return 生成的验证码图片和key
     */
    @PostMapping("/captcha/generate")
    @Operation(summary = "生成验证码", description = "生成图形验证码")
    public ResultBean generateCaptcha(
            @Parameter(name = "deviceId", description = "设备唯一标识", required = true, example = "test-device-001")
            @RequestParam String deviceId,
            @Parameter(name = "phone", description = "手机号", required = true, example = "13800138000")
            @RequestParam String phone) {
        // 获取请求IP
        String ip = getClientIp();
        log.info("Generate captcha request from IP: {}, deviceId: {}, phone: {}", ip, deviceId, phone);
        try {
            // 生成验证码
            CaptchaService.CaptchaResult captchaResult = userService.generateCaptcha(deviceId, phone, ip);

            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("key", captchaResult.getKey());
            result.put("image", captchaResult.getImage());
            result.put("message", "验证码生成成功");

            log.info("Captcha generated successfully for phone: {}, key: {}", phone, captchaResult.getKey());
            return ResultBean.success(result, "验证码生成成功");
        } catch (Exception e) {
            log.error("Error generating captcha: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    /**
     * 发送短信验证码接口
     * @param phone 手机号
     * @param deviceId 设备唯一标识
     * @param captchaKey 图形验证码 Redis key（UUID）
     * @param captcha 用户输入的图形验证码
     * @return 发送结果
     */
    @PostMapping("/sms/send")
    @Operation(summary = "发送短信验证码", description = "发送短信验证码到指定手机号")
    public ResultBean sendSmsCode(
            @Parameter(name = "phone", description = "手机号", required = true, example = "13800138000")
            @RequestParam String phone,
            @Parameter(name = "deviceId", description = "设备唯一标识", required = true, example = "test-device-001")
            @RequestParam String deviceId,
            @Parameter(name = "captchaKey", description = "图形验证码 Redis key", required = true, example = "a1b2c3d4e5f6")
            @RequestParam String captchaKey,
            @Parameter(name = "captcha", description = "图形验证码", required = true, example = "123456")
            @RequestParam String captcha) {
        // 获取请求IP
        String ip = getClientIp();
        log.info("Send SMS code request from IP: {}, deviceId: {}, phone: {}, captcha: {}", ip, deviceId, phone, captcha);
        try {
            // 检查手机号是否已注册（仅作为日志记录，不阻止发送验证码）
            if (userService.isPhoneRegistered(phone)) {
                log.info("Phone number already registered: {}, proceeding to send SMS code", phone);
            }
            
            // 再验证验证码
            if (!userService.verifyCaptcha(deviceId, phone, captchaKey, captcha, ip)) {
                log.warn("Invalid captcha for phone: {}, captchaKey: {}", phone, captchaKey);
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "验证码无效或已过期");
                return new ResultBean("400", "验证码无效或已过期", result);
            }
            
            // 最后发送短信验证码
            boolean sent = userService.sendSmsCode(phone, deviceId, ip);
            Map<String, Object> result = new HashMap<>();
            result.put("success", sent);
            result.put("message", sent ? "短信验证码发送成功" : "短信验证码发送失败");

            log.info("SMS code sent result for phone {}: {}", phone, sent);
            if (sent) {
                return ResultBean.success(result);
            }
            return new ResultBean("500", "短信验证码发送失败", result);
        } catch (Exception e) {
            log.error("Error sending SMS code: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    /**
     * 获取客户端IP地址
     */
    private String getClientIp() {
        ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes != null) {
            return attributes.getRequest().getRemoteAddr();
        }
        return "unknown";
    }

    /**
     * 手机号注册接口
     * @param phone 手机号
     * @param code 验证码
     * @param password 密码
     * @param name 用户名
     * @return 注册结果
     */
    @PostMapping("/register")
    @Operation(summary = "手机号注册", description = "使用手机号和验证码进行注册")
    public ResultBean register(
            @Parameter(name = "phone", description = "手机号", required = true, example = "13800138000")
            @RequestParam String phone,
            @Parameter(name = "code", description = "短信验证码", required = true, example = "123456")
            @RequestParam String code,
            @Parameter(name = "password", description = "密码", required = true, example = "Test123456")
            @RequestParam String password,
            @Parameter(name = "name", description = "用户名", required = true, example = "测试用户")
            @RequestParam String name) {
        log.info("Register request for phone: {}", phone);
        try {
            // 调用用户服务进行注册
            Map<String, Object> result = userService.register(phone, code, password, name);
            
            log.info("Register result for phone {}: {}", phone, result.get("success"));
            return ResultBean.success(result);
        } catch (Exception e) {
            log.error("Error processing register: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    /**
     * 手机号登录接口
     * @param phone 手机号
     * @param password 密码
     * @return 登录结果，包含用户信息和token
     */
    @PostMapping("/login")
    @Operation(summary = "手机号登录", description = "使用手机号和密码进行登录")
    public ResultBean phoneLogin(
            @Parameter(name = "phone", description = "手机号", required = true, example = "13800138000")
            @RequestParam String phone,
            @Parameter(name = "password", description = "密码", required = true, example = "Test123456")
            @RequestParam String password) {
        log.info("Phone login request for phone: {}", phone);
        try {
            // 调用用户服务进行登录
            Map<String, Object> result = userService.phoneLogin(phone, password);
            
            log.info("Phone login result for phone {}: {}", phone, result.get("success"));
            return ResultBean.success(result);
        } catch (Exception e) {
            log.error("Error processing phone login: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    @PostMapping("/refresh")
    @Operation(summary = "刷新令牌", description = "使用 refreshToken 刷新 accessToken")
    public ResultBean refreshToken(
            @Parameter(name = "refreshToken", description = "刷新令牌", required = true)
            @RequestParam String refreshToken) {
        log.info("Refresh token request received");
        try {
            Map<String, Object> result = userService.refreshAccessToken(refreshToken);
            if (!Boolean.TRUE.equals(result.get("success"))) {
                return ResultBean.error("401", String.valueOf(result.get("message")));
            }
            return ResultBean.success(result, "刷新成功");
        } catch (Exception e) {
            log.error("Error processing refresh token: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    @GetMapping("/me")
    @Operation(summary = "获取当前用户", description = "根据登录态返回当前用户信息")
    public ResultBean getCurrentUser(@RequestAttribute("userId") Long userId) {
        log.info("Get current user request, userId: {}", userId);
        try {
            User currentUser = userService.getCurrentUser(userId);
            if (currentUser == null) {
                return ResultBean.error("404", "用户不存在");
            }
            return ResultBean.success(currentUser);
        } catch (Exception e) {
            log.error("Error fetching current user: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    @PostMapping("/logout")
    @Operation(summary = "退出登录", description = "失效当前 access token")
    public ResultBean logout(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        log.info("Logout request received");
        try {
            userService.logout(extractToken(authHeader));
            return ResultBean.success(null, "退出成功");
        } catch (Exception e) {
            log.error("Error processing logout: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    /**
     * 根据短信验证码重置密码接口
     * @param phone 手机号
     * @param code 短信验证码
     * @param newPassword 新密码
     * @return 重置结果
     */
    @PostMapping("/reset-password")
    @Operation(summary = "重置密码", description = "使用短信验证码重置密码")
    public ResultBean resetPassword(
            @Parameter(name = "phone", description = "手机号", required = true, example = "13800138000")
            @RequestParam String phone,
            @Parameter(name = "code", description = "短信验证码", required = true, example = "123456")
            @RequestParam String code,
            @Parameter(name = "newPassword", description = "新密码", required = true, example = "NewTest123456")
            @RequestParam String newPassword) {
        log.info("Reset password request for phone: {}", phone);
        try {
            // 调用用户服务进行密码重置
            Map<String, Object> result = userService.resetPassword(phone, code, newPassword);
            
            log.info("Reset password result for phone {}: {}", phone, result.get("success"));
            return ResultBean.success(result);
        } catch (Exception e) {
            log.error("Error processing reset password: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    /**
     * 游客登录接口
     * @return 游客登录结果，包含临时用户信息和token
     */
    @PostMapping("/guest/login")
    @Operation(summary = "游客登录", description = "无需注册，直接以游客身份登录")
    public ResultBean guestLogin() {
        log.info("Guest login request");
        try {
            // 生成临时游客用户信息（不持久化到数据库）
            String guestUuid = "guest-" + UUID.randomUUID().toString().replace("-", "");
            String guestName = "游客" + System.currentTimeMillis() % 10000;

            // 生成临时 token
            String guestToken = guestUuid;

            Map<String, Object> result = new HashMap<>();
            result.put("user", Map.of(
                    "id", 0,
                    "uuid", guestUuid,
                    "name", guestName,
                    "nickname", guestName,
                    "phone", "",
                    "isGuest", true
            ));
            result.put("token", guestToken);

            log.info("Guest login successful: {}", guestUuid);
            return ResultBean.success(result);
        } catch (Exception e) {
            log.error("Error processing guest login: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    /**
     * 短信验证码登录/注册
     * 用户未注册则自动注册并登录，已注册则直接登录
     * @param phone 手机号
     * @param code 短信验证码
     * @return 登录结果，包含用户信息和token
     */
    @PostMapping("/login/by-code")
    @Operation(summary = "短信验证码登录", description = "使用短信验证码登录，未注册则自动注册")
    public ResultBean loginByCode(
            @Parameter(name = "phone", description = "手机号", required = true, example = "13800138000")
            @RequestParam String phone,
            @Parameter(name = "code", description = "短信验证码", required = true, example = "123456")
            @RequestParam String code) {
        log.info("Login by code request for phone: {}", phone);
        try {
            Map<String, Object> result = userService.loginByCode(phone, code);
            log.info("Login by code result for phone {}: {}", phone, result.get("success"));
            return ResultBean.success(result);
        } catch (Exception e) {
            log.error("Error processing login by code: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    private String extractToken(String authHeader) {
        if (authHeader == null || authHeader.isBlank()) {
            return null;
        }
        if (authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7).trim();
        }
        return authHeader.trim();
    }
}
