package com.insight.service;

import com.insight.entity.User;
import com.insight.service.impl.AuthTokenServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class AuthTokenServiceImplTest {

    private AuthTokenServiceImpl authTokenService;

    @Mock
    private RedisService redisService;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        authTokenService = new AuthTokenServiceImpl(redisService);
    }

    @Test
    public void testIssueTokens() {
        User user = new User();
        user.setId(123L);

        Map<String, Object> tokens = authTokenService.issueTokens(user);
        assertNotNull(tokens);
        assertTrue(tokens.containsKey("token"));
        assertTrue(tokens.containsKey("accessToken"));
        assertTrue(tokens.containsKey("refreshToken"));
        assertEquals(1800L, tokens.get("accessTokenExpiresIn"));
        assertEquals(7 * 24 * 60 * 60L, tokens.get("refreshTokenExpiresIn"));

        verify(redisService, times(3)).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));
    }

    @Test
    public void testResolveUserId_Success() {
        when(redisService.get(eq("auth:access:test_token"))).thenReturn("123");
        Long userId = authTokenService.resolveUserId("test_token");
        assertEquals(123L, userId);
    }

    @Test
    public void testResolveUserId_NullOrBlank() {
        assertNull(authTokenService.resolveUserId(null));
        assertNull(authTokenService.resolveUserId(""));
        assertNull(authTokenService.resolveUserId("   "));
    }

    @Test
    public void testResolveUserId_NotFound() {
        when(redisService.get(anyString())).thenReturn(null);
        assertNull(authTokenService.resolveUserId("not_exist"));
    }

    @Test
    public void testResolveUserId_NumberFormatException() {
        when(redisService.get(anyString())).thenReturn("abc");
        assertNull(authTokenService.resolveUserId("invalid_val"));
    }

    @Test
    public void testRefreshAccessToken_Success() {
        when(redisService.get(eq("auth:refresh:refresh_token"))).thenReturn("123");

        Map<String, Object> tokens = authTokenService.refreshAccessToken("refresh_token");
        assertNotNull(tokens);
        assertTrue(tokens.containsKey("token"));
        assertTrue(tokens.containsKey("accessToken"));
        assertEquals("refresh_token", tokens.get("refreshToken"));
        assertEquals(1800L, tokens.get("accessTokenExpiresIn"));

        verify(redisService, times(2)).set(anyString(), anyString(), anyLong(), any(TimeUnit.class));
    }

    @Test
    public void testRefreshAccessToken_NullOrBlank() {
        assertNull(authTokenService.refreshAccessToken(null));
        assertNull(authTokenService.refreshAccessToken(""));
    }

    @Test
    public void testRefreshAccessToken_NotFound() {
        when(redisService.get(anyString())).thenReturn(null);
        assertNull(authTokenService.refreshAccessToken("not_exist"));
    }

    @Test
    public void testRefreshAccessToken_NumberFormatException() {
        when(redisService.get(anyString())).thenReturn("abc");
        assertNull(authTokenService.refreshAccessToken("invalid_val"));
    }

    @Test
    public void testRevokeByAccessToken_Success() {
        when(redisService.exists(eq("auth:access:test_token"))).thenReturn(true);
        when(redisService.get(eq("auth:access:refresh:test_token"))).thenReturn("refresh_token");

        boolean result = authTokenService.revokeByAccessToken("test_token");
        assertTrue(result);

        verify(redisService).delete("auth:access:test_token");
        verify(redisService).delete("auth:access:refresh:test_token");
        verify(redisService).delete("auth:refresh:refresh_token");
    }

    @Test
    public void testRevokeByAccessToken_NullOrBlank() {
        assertFalse(authTokenService.revokeByAccessToken(null));
        assertFalse(authTokenService.revokeByAccessToken(""));
    }

    @Test
    public void testRevokeByAccessToken_NotExist() {
        when(redisService.exists(anyString())).thenReturn(false);
        assertFalse(authTokenService.revokeByAccessToken("not_exist"));
    }

    @Test
    public void testRevokeByAccessToken_SuccessWithoutRefreshToken() {
        when(redisService.exists(eq("auth:access:test_token"))).thenReturn(true);
        when(redisService.get(eq("auth:access:refresh:test_token"))).thenReturn(null);

        boolean result = authTokenService.revokeByAccessToken("test_token");
        assertTrue(result);

        verify(redisService).delete("auth:access:test_token");
        verify(redisService).delete("auth:access:refresh:test_token");
        verify(redisService, never()).delete(startsWith("auth:refresh:"));
    }
}
