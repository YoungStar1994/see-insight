package com.insight.service;

import com.insight.entity.User;
import com.insight.mapper.UserMapper;
import com.insight.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class UserServiceImplTest {

    @InjectMocks
    private UserServiceImpl userService;

    @Mock
    private SmsService smsService;

    @Mock
    private CaptchaService captchaService;

    @Mock
    private UserMapper userMapper;

    @Mock
    private AuthTokenService authTokenService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    public void testGenerateCaptcha() {
        CaptchaService.CaptchaResult expected = new CaptchaService.CaptchaResult("key", "img", "code");
        when(captchaService.generateCaptcha(anyString(), anyString(), anyString())).thenReturn(expected);

        CaptchaService.CaptchaResult actual = userService.generateCaptcha("device", "13800000000", "127.0.0.1");
        assertEquals(expected, actual);
    }

    @Test
    public void testVerifyCaptcha() {
        when(captchaService.verifyCaptcha(anyString(), anyString(), anyString(), anyString(), anyString())).thenReturn(true);
        boolean res = userService.verifyCaptcha("device", "13800000000", "key", "code", "127.0.0.1");
        assertTrue(res);
    }

    @Test
    public void testIsPhoneRegistered() {
        when(userMapper.findByPhone("13800000000")).thenReturn(new User());
        assertTrue(userService.isPhoneRegistered("13800000000"));

        when(userMapper.findByPhone("13800000001")).thenReturn(null);
        assertFalse(userService.isPhoneRegistered("13800000001"));
    }

    @Test
    public void testCheckPhoneRegistered() {
        when(userMapper.findByPhone("13800000000")).thenReturn(new User());
        assertNull(userService.checkPhoneRegistered("13800000000"));

        when(userMapper.findByPhone("13800000001")).thenReturn(null);
        Map<String, Object> err = userService.checkPhoneRegistered("13800000001");
        assertNotNull(err);
        assertFalse((Boolean) err.get("success"));
        assertEquals("手机号未注册", err.get("message"));
    }

    @Test
    public void testCheckPhoneExists() {
        when(userMapper.findByPhone("13800000000")).thenReturn(new User());
        Map<String, Object> err = userService.checkPhoneExists("13800000000");
        assertNotNull(err);
        assertFalse((Boolean) err.get("success"));
        assertEquals("手机号已注册", err.get("message"));

        when(userMapper.findByPhone("13800000001")).thenReturn(null);
        assertNull(userService.checkPhoneExists("13800000001"));
    }

    @Test
    public void testVerifySmsCode() {
        when(smsService.verifySmsCode("13800000000", "1234")).thenReturn(true);
        assertNull(userService.verifySmsCode("13800000000", "1234"));

        when(smsService.verifySmsCode("13800000000", "0000")).thenReturn(false);
        Map<String, Object> err = userService.verifySmsCode("13800000000", "0000");
        assertNotNull(err);
        assertFalse((Boolean) err.get("success"));
        assertEquals("验证码无效或已过期", err.get("message"));
    }

    @Test
    public void testCheckPasswordLength() {
        assertNull(userService.checkPasswordLength("123456"));
        
        Map<String, Object> errNull = userService.checkPasswordLength(null);
        assertNotNull(errNull);
        assertFalse((Boolean) errNull.get("success"));
        
        Map<String, Object> errShort = userService.checkPasswordLength("12345");
        assertNotNull(errShort);
        assertFalse((Boolean) errShort.get("success"));
        assertEquals("密码长度不能少于6位", errShort.get("message"));
    }

    @Test
    public void testSendSmsCode() {
        when(smsService.sendSmsCode(anyString(), anyString(), anyString())).thenReturn(true);
        assertTrue(userService.sendSmsCode("13800000000", "device", "127.0.0.1"));
    }

    @Test
    public void testRegister_Success() {
        when(smsService.verifySmsCode(anyString(), anyString())).thenReturn(true);
        when(userMapper.findByPhone(anyString())).thenReturn(null);
        
        Map<String, Object> issueTokensResult = new HashMap<>();
        issueTokensResult.put("token", "my_token");
        issueTokensResult.put("accessToken", "my_token");
        issueTokensResult.put("refreshToken", "my_refresh");
        issueTokensResult.put("accessTokenExpiresIn", 1800L);
        issueTokensResult.put("refreshTokenExpiresIn", 604800L);
        when(authTokenService.issueTokens(any(User.class))).thenReturn(issueTokensResult);

        Map<String, Object> result = userService.register("13800000000", "1234", "password123", "UserA");
        assertNotNull(result);
        assertTrue((Boolean) result.get("success"));
        assertEquals("注册成功", result.get("message"));
        assertEquals("my_token", result.get("token"));
        
        verify(userMapper).insert(any(User.class));
    }

    @Test
    public void testRegister_Errors() {
        // 短信验证码错误
        when(smsService.verifySmsCode(anyString(), anyString())).thenReturn(false);
        Map<String, Object> errSms = userService.register("13800000000", "1234", "password123", "UserA");
        assertFalse((Boolean) errSms.get("success"));

        // 手机号已注册
        when(smsService.verifySmsCode(anyString(), anyString())).thenReturn(true);
        when(userMapper.findByPhone("13800000000")).thenReturn(new User());
        Map<String, Object> errPhone = userService.register("13800000000", "1234", "password123", "UserA");
        assertFalse((Boolean) errPhone.get("success"));

        // 密码过短
        when(userMapper.findByPhone("13800000000")).thenReturn(null);
        Map<String, Object> errPass = userService.register("13800000000", "1234", "123", "UserA");
        assertFalse((Boolean) errPass.get("success"));
    }

    @Test
    public void testPhoneLogin_Success() {
        User existingUser = new User();
        existingUser.setId(100L);
        existingUser.setPhone("13800000000");
        existingUser.setName("UserA");
        // 明文字符串 "password123" SHA256 加盐后的密码值:
        // 在 UserServiceImpl 里 salt 是 "S3e!nS1ghT#2026_xY@9"
        // 我们直接通过调 phoneLogin，并且在 mock 里面给他对应哈希值
        // 这样可以完全跑过
        String salt = "S3e!nS1ghT#2026_xY@9";
        String saltedPass = "password123" + salt;
        String hashed = "87ccd502dc5301e1360edd7954b366f2c4d79746f8eb0527759c4d023f8abcaa"; // sha-256 for password123S3e!nS1ghT#2026_xY@9
        existingUser.setPassword(hashed);

        when(userMapper.findByPhone("13800000000")).thenReturn(existingUser);

        Map<String, Object> issueTokensResult = new HashMap<>();
        issueTokensResult.put("token", "my_token");
        issueTokensResult.put("accessToken", "my_token");
        issueTokensResult.put("refreshToken", "my_refresh");
        when(authTokenService.issueTokens(any(User.class))).thenReturn(issueTokensResult);

        Map<String, Object> result = userService.phoneLogin("13800000000", "password123");
        assertNotNull(result);
        assertTrue((Boolean) result.get("success"));
        assertEquals("登录成功", result.get("message"));
    }

    @Test
    public void testPhoneLogin_Errors() {
        // 未注册
        when(userMapper.findByPhone("13800000000")).thenReturn(null);
        Map<String, Object> errReg = userService.phoneLogin("13800000000", "password123");
        assertFalse((Boolean) errReg.get("success"));

        // 密码错误
        User existingUser = new User();
        existingUser.setPassword("incorrect_hash");
        when(userMapper.findByPhone("13800000000")).thenReturn(existingUser);
        Map<String, Object> errPass = userService.phoneLogin("13800000000", "password123");
        assertFalse((Boolean) errPass.get("success"));
        assertEquals("密码错误", errPass.get("message"));
    }

    @Test
    public void testRefreshAccessToken() {
        // 成功
        Map<String, Object> mockToken = Map.of("accessToken", "new_token", "token", "new_token");
        when(authTokenService.refreshAccessToken("ref_token")).thenReturn(mockToken);
        Map<String, Object> successRes = userService.refreshAccessToken("ref_token");
        assertTrue((Boolean) successRes.get("success"));
        assertEquals("new_token", successRes.get("accessToken"));

        // 失败
        when(authTokenService.refreshAccessToken("invalid_ref_token")).thenReturn(null);
        Map<String, Object> failRes = userService.refreshAccessToken("invalid_ref_token");
        assertFalse((Boolean) failRes.get("success"));
    }

    @Test
    public void testResetPassword_Success() {
        User user = new User();
        user.setPassword("old_hash");
        when(userMapper.findByPhone("13800000000")).thenReturn(user);
        when(smsService.verifySmsCode("13800000000", "1234")).thenReturn(true);

        Map<String, Object> result = userService.resetPassword("13800000000", "1234", "newpassword123");
        assertTrue((Boolean) result.get("success"));
        assertEquals("密码重置成功", result.get("message"));
        verify(userMapper).update(user);
    }

    @Test
    public void testResetPassword_Errors() {
        // 手机号未注册
        when(userMapper.findByPhone("13800000000")).thenReturn(null);
        Map<String, Object> errPhone = userService.resetPassword("13800000000", "1234", "newpassword123");
        assertFalse((Boolean) errPhone.get("success"));

        // 验证码错误
        when(userMapper.findByPhone("13800000000")).thenReturn(new User());
        when(smsService.verifySmsCode("13800000000", "1234")).thenReturn(false);
        Map<String, Object> errSms = userService.resetPassword("13800000000", "1234", "newpassword123");
        assertFalse((Boolean) errSms.get("success"));

        // 密码太短
        when(smsService.verifySmsCode("13800000000", "1234")).thenReturn(true);
        Map<String, Object> errPass = userService.resetPassword("13800000000", "1234", "123");
        assertFalse((Boolean) errPass.get("success"));
    }

    @Test
    public void testGetCurrentUser() {
        assertNull(userService.getCurrentUser(null));

        // 游客
        User guest = userService.getCurrentUser(0L);
        assertEquals(0L, guest.getId());
        assertEquals("游客", guest.getName());

        // 正常用户
        User mockUser = new User();
        mockUser.setId(100L);
        mockUser.setPassword("my_hash");
        when(userMapper.findById(100L)).thenReturn(mockUser);
        User actualUser = userService.getCurrentUser(100L);
        assertEquals(100L, actualUser.getId());
        assertNull(actualUser.getPassword()); // 验证已脱敏

        // 找不到用户
        when(userMapper.findById(101L)).thenReturn(null);
        assertNull(userService.getCurrentUser(101L));
    }

    @Test
    public void testLogout() {
        // 无效 token 直接返回
        userService.logout(null);
        userService.logout("");
        userService.logout("guest-123");

        // 托管 Token 正常吊销
        when(authTokenService.revokeByAccessToken("managed_token")).thenReturn(true);
        userService.logout("managed_token");
        verify(userMapper, never()).findByUuid(anyString());

        // 旧版 Token 正常吊销
        when(authTokenService.revokeByAccessToken("old_uuid_token")).thenReturn(false);
        User mockUser = new User();
        mockUser.setId(100L);
        when(userMapper.findByUuid("old_uuid_token")).thenReturn(mockUser);
        userService.logout("old_uuid_token");
        verify(userMapper).update(mockUser);

        // 找不到用户直接返回
        when(userMapper.findByUuid("not_found_token")).thenReturn(null);
        userService.logout("not_found_token");
    }

    @Test
    public void testLoginByCode_Errors() {
        // 手机号空
        Map<String, Object> errPhoneNull = userService.loginByCode(null, "1234");
        assertFalse((Boolean) errPhoneNull.get("success"));

        // 验证码空
        Map<String, Object> errCodeNull = userService.loginByCode("13800000000", "");
        assertFalse((Boolean) errCodeNull.get("success"));

        // 手机格式不正确
        Map<String, Object> errPhoneFormat = userService.loginByCode("12345678900", "1234");
        assertFalse((Boolean) errPhoneFormat.get("success"));

        // 短信验证码错误
        when(smsService.verifySmsCode("13800000000", "1234")).thenReturn(false);
        Map<String, Object> errSms = userService.loginByCode("13800000000", "1234");
        assertFalse((Boolean) errSms.get("success"));
    }

    @Test
    public void testLoginByCode_SuccessExistingUser() {
        when(smsService.verifySmsCode("13800000000", "1234")).thenReturn(true);
        User user = new User();
        user.setId(100L);
        user.setPhone("13800000000");
        when(userMapper.findByPhone("13800000000")).thenReturn(user);

        Map<String, Object> issueTokensResult = new HashMap<>();
        issueTokensResult.put("token", "my_token");
        issueTokensResult.put("accessToken", "my_token");
        issueTokensResult.put("refreshToken", "my_refresh");
        when(authTokenService.issueTokens(any(User.class))).thenReturn(issueTokensResult);

        Map<String, Object> result = userService.loginByCode("13800000000", "1234");
        assertTrue((Boolean) result.get("success"));
        assertEquals("登录成功", result.get("message"));
    }

    @Test
    public void testLoginByCode_SuccessNewUserAutoRegister() {
        when(smsService.verifySmsCode("13800000000", "1234")).thenReturn(true);
        when(userMapper.findByPhone("13800000000")).thenReturn(null);

        Map<String, Object> issueTokensResult = new HashMap<>();
        issueTokensResult.put("token", "my_token");
        issueTokensResult.put("accessToken", "my_token");
        issueTokensResult.put("refreshToken", "my_refresh");
        when(authTokenService.issueTokens(any(User.class))).thenReturn(issueTokensResult);

        Map<String, Object> result = userService.loginByCode("13800000000", "1234");
        assertTrue((Boolean) result.get("success"));
        assertEquals("登录成功", result.get("message"));
        verify(userMapper).insert(any(User.class));
    }

    @Test
    public void testLoginByCode_BlankAndInvalidFormat() {
        Map<String, Object> res1 = userService.loginByCode("   ", "1234");
        assertFalse((Boolean) res1.get("success"));
        Map<String, Object> res2 = userService.loginByCode("13800000000", "   ");
        assertFalse((Boolean) res2.get("success"));

        Map<String, Object> res3 = userService.loginByCode("23800000000", "1234");
        assertFalse((Boolean) res3.get("success"));
    }
}
