package com.insight.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.insight.common.ResultBean;
import com.insight.entity.User;
import com.insight.service.CaptchaService;
import com.insight.service.UserService;
import com.insight.service.WechatService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class UserControllerTest {

    private MockMvc mockMvc;

    @InjectMocks
    private UserController userController;

    @Mock
    private WechatService wechatService;

    @Mock
    private UserService userService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }

    @Test
    public void testWechatLogin_Success() throws Exception {
        Map<String, Object> mockResult = new HashMap<>();
        mockResult.put("user", Map.of("id", 123L));
        mockResult.put("token", "wechat-token");

        when(wechatService.wechatLogin(anyString())).thenReturn(mockResult);

        mockMvc.perform(post("/api/users/wechat/login")
                        .param("code", "test-code"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.token").value("wechat-token"));
    }

    @Test
    public void testWechatLogin_Exception() throws Exception {
        when(wechatService.wechatLogin(anyString())).thenThrow(new RuntimeException("Wechat API failed"));

        mockMvc.perform(post("/api/users/wechat/login")
                        .param("code", "test-code"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"))
                .andExpect(jsonPath("$.message").value("Internal server error"));
    }

    @Test
    public void testGenerateCaptcha_Success() throws Exception {
        CaptchaService.CaptchaResult mockCaptcha = new CaptchaService.CaptchaResult("key-123", "image-base64", "1234");
        when(userService.generateCaptcha(anyString(), anyString(), anyString())).thenReturn(mockCaptcha);

        mockMvc.perform(post("/api/users/captcha/generate")
                        .param("deviceId", "device-1")
                        .param("phone", "13800000000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.key").value("key-123"));
    }

    @Test
    public void testGenerateCaptcha_Exception() throws Exception {
        when(userService.generateCaptcha(anyString(), anyString(), anyString())).thenThrow(new RuntimeException("Redis error"));

        mockMvc.perform(post("/api/users/captcha/generate")
                        .param("deviceId", "device-1")
                        .param("phone", "13800000000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"))
                .andExpect(jsonPath("$.message").value("Internal server error"));
    }

    @Test
    public void testSendSmsCode_Success() throws Exception {
        when(userService.isPhoneRegistered(anyString())).thenReturn(true);
        when(userService.verifyCaptcha(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(true);
        when(userService.sendSmsCode(anyString(), anyString(), anyString())).thenReturn(true);

        mockMvc.perform(post("/api/users/sms/send")
                        .param("phone", "13800000000")
                        .param("deviceId", "device-1")
                        .param("captchaKey", "key-123")
                        .param("captcha", "1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.success").value(true));
    }

    @Test
    public void testSendSmsCode_InvalidCaptcha() throws Exception {
        when(userService.verifyCaptcha(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(false);

        mockMvc.perform(post("/api/users/sms/send")
                        .param("phone", "13800000000")
                        .param("deviceId", "device-1")
                        .param("captchaKey", "key-123")
                        .param("captcha", "wrong"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("400"))
                .andExpect(jsonPath("$.message").value("验证码无效或已过期"));
    }

    @Test
    public void testSendSmsCode_SendFail() throws Exception {
        when(userService.verifyCaptcha(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(true);
        when(userService.sendSmsCode(anyString(), anyString(), anyString())).thenReturn(false);

        mockMvc.perform(post("/api/users/sms/send")
                        .param("phone", "13800000000")
                        .param("deviceId", "device-1")
                        .param("captchaKey", "key-123")
                        .param("captcha", "1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"))
                .andExpect(jsonPath("$.message").value("短信验证码发送失败"));
    }

    @Test
    public void testSendSmsCode_Exception() throws Exception {
        when(userService.verifyCaptcha(anyString(), anyString(), anyString(), anyString(), anyString())).thenThrow(new RuntimeException("SMS gateway error"));

        mockMvc.perform(post("/api/users/sms/send")
                        .param("phone", "13800000000")
                        .param("deviceId", "device-1")
                        .param("captchaKey", "key-123")
                        .param("captcha", "1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"));
    }

    @Test
    public void testRegister_Success() throws Exception {
        Map<String, Object> mockResult = Map.of("success", true, "token", "new-token");
        when(userService.register(anyString(), anyString(), anyString(), anyString())).thenReturn(mockResult);

        mockMvc.perform(post("/api/users/register")
                        .param("phone", "13800000000")
                        .param("code", "123456")
                        .param("password", "pass123")
                        .param("name", "UserA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.success").value(true));
    }

    @Test
    public void testRegister_Exception() throws Exception {
        when(userService.register(anyString(), anyString(), anyString(), anyString())).thenThrow(new RuntimeException("DB error"));

        mockMvc.perform(post("/api/users/register")
                        .param("phone", "13800000000")
                        .param("code", "123456")
                        .param("password", "pass123")
                        .param("name", "UserA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"));
    }

    @Test
    public void testPhoneLogin_Success() throws Exception {
        Map<String, Object> mockResult = Map.of("success", true, "token", "my-token");
        when(userService.phoneLogin(anyString(), anyString())).thenReturn(mockResult);

        mockMvc.perform(post("/api/users/login")
                        .param("phone", "13800000000")
                        .param("password", "pass123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.token").value("my-token"));
    }

    @Test
    public void testPhoneLogin_Exception() throws Exception {
        when(userService.phoneLogin(anyString(), anyString())).thenThrow(new RuntimeException("Auth failed"));

        mockMvc.perform(post("/api/users/login")
                        .param("phone", "13800000000")
                        .param("password", "pass123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"));
    }

    @Test
    public void testRefreshToken_Success() throws Exception {
        Map<String, Object> mockResult = Map.of("success", true, "accessToken", "new-access-token");
        when(userService.refreshAccessToken(anyString())).thenReturn(mockResult);

        mockMvc.perform(post("/api/users/refresh")
                        .param("refreshToken", "my-refresh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.accessToken").value("new-access-token"));
    }

    @Test
    public void testRefreshToken_Fail() throws Exception {
        Map<String, Object> mockResult = Map.of("success", false, "message", "Invalid refresh token");
        when(userService.refreshAccessToken(anyString())).thenReturn(mockResult);

        mockMvc.perform(post("/api/users/refresh")
                        .param("refreshToken", "bad-refresh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("401"))
                .andExpect(jsonPath("$.message").value("Invalid refresh token"));
    }

    @Test
    public void testRefreshToken_Exception() throws Exception {
        when(userService.refreshAccessToken(anyString())).thenThrow(new RuntimeException("Token service fail"));

        mockMvc.perform(post("/api/users/refresh")
                        .param("refreshToken", "my-refresh"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"));
    }

    @Test
    public void testGetCurrentUser_Success() throws Exception {
        User mockUser = new User();
        mockUser.setId(100L);
        mockUser.setName("ActiveUser");

        when(userService.getCurrentUser(anyLong())).thenReturn(mockUser);

        mockMvc.perform(get("/api/users/me")
                        .requestAttr("userId", 100L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.name").value("ActiveUser"));
    }

    @Test
    public void testGetCurrentUser_NotFound() throws Exception {
        when(userService.getCurrentUser(anyLong())).thenReturn(null);

        mockMvc.perform(get("/api/users/me")
                        .requestAttr("userId", 999L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("404"))
                .andExpect(jsonPath("$.message").value("用户不存在"));
    }

    @Test
    public void testGetCurrentUser_Exception() throws Exception {
        when(userService.getCurrentUser(anyLong())).thenThrow(new RuntimeException("DB offline"));

        mockMvc.perform(get("/api/users/me")
                        .requestAttr("userId", 100L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"));
    }

    @Test
    public void testLogout_Success() throws Exception {
        mockMvc.perform(post("/api/users/logout")
                        .header("Authorization", "Bearer my-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.message").value("退出成功"));

        verify(userService).logout("my-token");
    }

    @Test
    public void testLogout_ExceptionAndEmptyHeaders() throws Exception {
        doThrow(new RuntimeException("Redis unreachable")).when(userService).logout(anyString());
        mockMvc.perform(post("/api/users/logout")
                        .header("Authorization", "Bearer my-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"));

        mockMvc.perform(post("/api/users/logout"))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/users/logout")
                        .header("Authorization", "   "))
                .andExpect(status().isOk());

        reset(userService);
        mockMvc.perform(post("/api/users/logout")
                        .header("Authorization", "my-token-without-bearer"))
                .andExpect(status().isOk());
        verify(userService).logout("my-token-without-bearer");
    }

    @Test
    public void testResetPassword_Success() throws Exception {
        Map<String, Object> mockResult = Map.of("success", true);
        when(userService.resetPassword(anyString(), anyString(), anyString())).thenReturn(mockResult);

        mockMvc.perform(post("/api/users/reset-password")
                        .param("phone", "13800000000")
                        .param("code", "123456")
                        .param("newPassword", "newpass123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"));
    }

    @Test
    public void testResetPassword_Exception() throws Exception {
        when(userService.resetPassword(anyString(), anyString(), anyString())).thenThrow(new RuntimeException("SMS validation failed"));

        mockMvc.perform(post("/api/users/reset-password")
                        .param("phone", "13800000000")
                        .param("code", "123456")
                        .param("newPassword", "newpass123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"));
    }

    @Test
    public void testGuestLogin_Success() throws Exception {
        mockMvc.perform(post("/api/users/guest/login"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.token").isNotEmpty());
    }

    @Test
    public void testLoginByCode_Success() throws Exception {
        Map<String, Object> mockResult = Map.of("success", true, "token", "token-by-code");
        when(userService.loginByCode(anyString(), anyString())).thenReturn(mockResult);

        mockMvc.perform(post("/api/users/login/by-code")
                        .param("phone", "13800000000")
                        .param("code", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.token").value("token-by-code"));
    }

    @Test
    public void testLoginByCode_Exception() throws Exception {
        when(userService.loginByCode(anyString(), anyString())).thenThrow(new RuntimeException("Invalid code"));

        mockMvc.perform(post("/api/users/login/by-code")
                        .param("phone", "13800000000")
                        .param("code", "123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"));
    }
}
