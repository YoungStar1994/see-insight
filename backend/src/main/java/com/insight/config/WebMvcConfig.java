package com.insight.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 配置
 * 注册全局拦截器
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/insight/**")   // 拦截所有的业务接口
                .addPathPatterns("/api/ai/**")    // 拦截部分AI通用接口，如需放开可单独 exclude
                .addPathPatterns("/api/users/me")
                .excludePathPatterns(
                        "/api/users/wechat/login",
                        "/api/users/captcha/generate",
                        "/api/users/sms/send",
                        "/api/users/register",
                        "/api/users/login",
                        "/api/users/reset-password",
                        "/api/users/guest/login",
                        "/api/users/login/by-code",
                        "/api/users/refresh",
                        "/api/users/logout"
                )
                .excludePathPatterns("/insight/health", "/insight/analyze", "/insight/dojo/chat", "/insight/dojo/config") // 公共免登录接口不拦截
                .excludePathPatterns("/swagger-ui/**", "/v3/api-docs/**"); // Swagger等静态资源不拦截
    }
}
