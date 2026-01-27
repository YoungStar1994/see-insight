package com.insight.controller;

import com.alibaba.fastjson.JSON;
import com.insight.common.ResultBean;
import com.insight.service.UserService;
import com.insight.service.WechatService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
@Slf4j
@Tag(name = "用户接口", description = "用户相关的接口")
public class UserController {

    @Autowired
    private WechatService wechatService;

    @Autowired
    private UserService userService;

    // JSON 序列化工具（使用 FastJSON）

    /**
     * 微信登录接口
     * @param code 微信登录临时凭证
     * @return 登录结果，包含用户信息和token
     */
    @PostMapping("/wechat/login")
    @Operation(summary = "微信登录", description = "使用微信登录临时凭证进行登录")
    public ResultBean wechatLogin(
            @Parameter(name = "code", description = "微信登录临时凭证", required = true, example = "071a1234567890abcdef")
            @RequestParam String code) {
        log.info("Wechat login request with code: {}", code);
        try {
            Map<String, Object> result = wechatService.wechatLogin(code);
            log.info("Wechat login successful for user: {}", ((com.insight.entity.User) result.get("user")).getId());
            String jsonData = JSON.toJSONString(result);
            return new ResultBean("200", "success", jsonData);
        } catch (Exception e) {
            log.error("Error processing wechat login: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    /**
     * 生成验证码接口
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @return 生成的验证码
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
            String captcha = userService.generateCaptcha(deviceId, phone, ip);
            
            Map<String, Object> result = new HashMap<>();
            result.put("success", true);
            result.put("captcha", captcha);
            result.put("message", "验证码生成成功");
            
            log.info("Captcha generated successfully for phone: {}", phone);
            String jsonData = JSON.toJSONString(result);
            return new ResultBean("200", "success", jsonData);
        } catch (Exception e) {
            log.error("Error generating captcha: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }

    /**
     * 发送短信验证码接口
     * @param phone 手机号
     * @param deviceId 设备唯一标识
     * @param captcha 验证码
     * @return 发送结果
     */
    @PostMapping("/sms/send")
    @Operation(summary = "发送短信验证码", description = "发送短信验证码到指定手机号")
    public ResultBean sendSmsCode(
            @Parameter(name = "phone", description = "手机号", required = true, example = "13800138000")
            @RequestParam String phone,
            @Parameter(name = "deviceId", description = "设备唯一标识", required = true, example = "test-device-001")
            @RequestParam String deviceId,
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
            if (!userService.verifyCaptcha(deviceId, phone, captcha, ip)) {
                log.warn("Invalid captcha for phone: {}", phone);
                Map<String, Object> result = new HashMap<>();
                result.put("success", false);
                result.put("message", "验证码无效或已过期");
                return new ResultBean("400", "Invalid captcha", JSON.toJSONString(result));
            }
            
            // 最后发送短信验证码
            boolean sent = userService.sendSmsCode(phone, deviceId, ip);
            Map<String, Object> result = new HashMap<>();
            result.put("success", sent);
            result.put("message", sent ? "短信验证码发送成功" : "短信验证码发送失败");
            
            log.info("SMS code sent result for phone {}: {}", phone, sent);
            return new ResultBean(sent ? "200" : "500", sent ? "success" : "Send failed", JSON.toJSONString(result));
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
            String jsonData = JSON.toJSONString(result);
            return new ResultBean("200", "success", jsonData);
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
            String jsonData = JSON.toJSONString(result);
            return new ResultBean("200", "success", jsonData);
        } catch (Exception e) {
            log.error("Error processing phone login: {}", e.getMessage());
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
            String jsonData = JSON.toJSONString(result);
            return new ResultBean("200", "success", jsonData);
        } catch (Exception e) {
            log.error("Error processing reset password: {}", e.getMessage());
            return new ResultBean("500", "Internal server error", "{}");
        }
    }
}

