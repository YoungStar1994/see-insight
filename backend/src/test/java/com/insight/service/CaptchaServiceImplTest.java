package com.insight.service;

import com.insight.service.impl.CaptchaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class CaptchaServiceImplTest {

    @InjectMocks
    private CaptchaServiceImpl captchaService;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    public void testGenerateCaptcha() {
        CaptchaService.CaptchaResult result = captchaService.generateCaptcha("127.0.0.1", "device_123", "13800138000");
        assertNotNull(result);
        assertNotNull(result.getKey());
        assertNotNull(result.getImage());
        assertNotNull(result.getCode());
        
        verify(valueOperations).set(startsWith("captcha:"), anyString(), eq(60L), eq(TimeUnit.SECONDS));
    }

    @Test
    public void testVerifyCaptcha_Success() {
        String key = "test_uuid";
        String code = "ABCD";
        
        when(valueOperations.get(eq("captcha:captcha:" + key))).thenReturn(code);

        boolean result = captchaService.verifyCaptcha("127.0.0.1", "device_123", "13800138000", "captcha:" + key, "abcd");
        assertTrue(result);

        verify(redisTemplate).delete(eq("captcha:captcha:" + key));
    }

    @Test
    public void testVerifyCaptcha_Fail() {
        String key = "test_uuid";
        String code = "ABCD";
        
        when(valueOperations.get(eq("captcha:captcha:" + key))).thenReturn(code);

        // 验证码输入错误
        boolean result = captchaService.verifyCaptcha("127.0.0.1", "device_123", "13800138000", "captcha:" + key, "WXYZ");
        assertFalse(result);

        // 验证码过期未找到
        when(valueOperations.get(anyString())).thenReturn(null);
        boolean resultExpired = captchaService.verifyCaptcha("127.0.0.1", "device_123", "13800138000", "expired_key", "ABCD");
        assertFalse(resultExpired);

        verify(redisTemplate, never()).delete(anyString());
    }
}
