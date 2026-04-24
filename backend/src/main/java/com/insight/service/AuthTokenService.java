package com.insight.service;

import com.insight.entity.User;

import java.util.Map;

public interface AuthTokenService {

    Map<String, Object> issueTokens(User user);

    Long resolveUserId(String accessToken);

    Map<String, Object> refreshAccessToken(String refreshToken);

    boolean revokeByAccessToken(String accessToken);
}
