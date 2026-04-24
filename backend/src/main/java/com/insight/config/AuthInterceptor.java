package com.insight.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.insight.common.ResultBean;
import com.insight.service.AuthTokenService;
import com.insight.entity.User;
import com.insight.mapper.UserMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.PrintWriter;

/**
 * 全局认证拦截器
 * 拦截请求，解析 Token (UUID)，并将查到的 userId 注入 request 作用域中。
 */
@Slf4j
@Component
public class AuthInterceptor implements HandlerInterceptor {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthTokenService authTokenService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 放行跨域 OPTIONS 请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.replace("Bearer ", "").trim();

            if (!token.isEmpty()) {
                // 游客 token 不入库，直接放行
                if (token.startsWith("guest-")) {
                    request.setAttribute("userId", 0L);
                    log.debug("Guest user authenticated. token: {}", token);
                    return true;
                }

                Long userId = authTokenService.resolveUserId(token);
                if (userId != null) {
                    request.setAttribute("userId", userId);
                    log.debug("User authenticated successfully by access token. UserId: {}", userId);
                    return true;
                }

                User user = userMapper.findByUuid(token);
                if (user != null) {
                    request.setAttribute("userId", user.getId());
                    log.debug("User authenticated successfully by legacy token. UserId: {}", user.getId());
                    return true;
                }
            }
        }

        // 认证失败，返回 401
        log.warn("Authentication failed. Invalid or missing token from IP: {}", request.getRemoteAddr());
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        PrintWriter writer = response.getWriter();
        ResultBean result = new ResultBean("401", "未登录或token无效", null);
        writer.write(objectMapper.writeValueAsString(result));
        writer.flush();
        writer.close();
        return false;
    }
}
