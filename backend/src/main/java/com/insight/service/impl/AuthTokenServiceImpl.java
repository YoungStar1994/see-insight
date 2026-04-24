package com.insight.service.impl;

import com.insight.entity.User;
import com.insight.service.AuthTokenService;
import com.insight.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
public class AuthTokenServiceImpl implements AuthTokenService {

    private static final String ACCESS_TOKEN_PREFIX = "auth:access:";
    private static final String REFRESH_TOKEN_PREFIX = "auth:refresh:";
    private static final String ACCESS_REFRESH_MAPPING_PREFIX = "auth:access:refresh:";
    private static final long ACCESS_TOKEN_EXPIRE_MINUTES = 30L;
    private static final long REFRESH_TOKEN_EXPIRE_DAYS = 7L;

    private final RedisService redisService;

    @Override
    public Map<String, Object> issueTokens(User user) {
        String accessToken = UUID.randomUUID().toString().replace("-", "");
        String refreshToken = UUID.randomUUID().toString().replace("-", "");

        redisService.set(buildAccessKey(accessToken), String.valueOf(user.getId()), ACCESS_TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
        redisService.set(buildRefreshKey(refreshToken), String.valueOf(user.getId()), REFRESH_TOKEN_EXPIRE_DAYS, TimeUnit.DAYS);
        redisService.set(buildAccessRefreshMappingKey(accessToken), refreshToken, ACCESS_TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);

        Map<String, Object> tokenResult = new HashMap<>();
        tokenResult.put("token", accessToken);
        tokenResult.put("accessToken", accessToken);
        tokenResult.put("refreshToken", refreshToken);
        tokenResult.put("accessTokenExpiresIn", ACCESS_TOKEN_EXPIRE_MINUTES * 60);
        tokenResult.put("refreshTokenExpiresIn", REFRESH_TOKEN_EXPIRE_DAYS * 24 * 60 * 60);
        return tokenResult;
    }

    @Override
    public Long resolveUserId(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            return null;
        }

        Object cachedUserId = redisService.get(buildAccessKey(accessToken));
        if (cachedUserId == null) {
            return null;
        }

        try {
            return Long.parseLong(String.valueOf(cachedUserId));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    @Override
    public Map<String, Object> refreshAccessToken(String refreshToken) {
        if (refreshToken == null || refreshToken.isBlank()) {
            return null;
        }

        Object cachedUserId = redisService.get(buildRefreshKey(refreshToken));
        if (cachedUserId == null) {
            return null;
        }

        Long userId;
        try {
            userId = Long.parseLong(String.valueOf(cachedUserId));
        } catch (NumberFormatException exception) {
            return null;
        }

        String newAccessToken = UUID.randomUUID().toString().replace("-", "");
        redisService.set(buildAccessKey(newAccessToken), String.valueOf(userId), ACCESS_TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);
        redisService.set(buildAccessRefreshMappingKey(newAccessToken), refreshToken, ACCESS_TOKEN_EXPIRE_MINUTES, TimeUnit.MINUTES);

        Map<String, Object> tokenResult = new HashMap<>();
        tokenResult.put("token", newAccessToken);
        tokenResult.put("accessToken", newAccessToken);
        tokenResult.put("refreshToken", refreshToken);
        tokenResult.put("accessTokenExpiresIn", ACCESS_TOKEN_EXPIRE_MINUTES * 60);
        return tokenResult;
    }

    @Override
    public boolean revokeByAccessToken(String accessToken) {
        if (accessToken == null || accessToken.isBlank()) {
            return false;
        }

        String accessKey = buildAccessKey(accessToken);
        if (!redisService.exists(accessKey)) {
            return false;
        }

        Object refreshToken = redisService.get(buildAccessRefreshMappingKey(accessToken));
        redisService.delete(accessKey);
        redisService.delete(buildAccessRefreshMappingKey(accessToken));
        if (refreshToken != null) {
            redisService.delete(buildRefreshKey(String.valueOf(refreshToken)));
        }
        return true;
    }

    private String buildAccessKey(String accessToken) {
        return ACCESS_TOKEN_PREFIX + accessToken;
    }

    private String buildRefreshKey(String refreshToken) {
        return REFRESH_TOKEN_PREFIX + refreshToken;
    }

    private String buildAccessRefreshMappingKey(String accessToken) {
        return ACCESS_REFRESH_MAPPING_PREFIX + accessToken;
    }
}
