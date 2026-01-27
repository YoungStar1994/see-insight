package com.insight.service.impl;

import com.insight.entity.User;
import com.insight.mapper.UserMapper;
import com.insight.service.WechatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.Map;

/**
 * 微信服务实现类，用于处理微信相关的业务逻辑
 */
@Service
@Slf4j
public class WechatServiceImpl implements WechatService {

    @Autowired
    private UserMapper userMapper;

    private final RestTemplate restTemplate = new RestTemplate();

    // 微信小程序 AppID 和 AppSecret
    @Value("${wechat.appid}")
    private String appId;
    
    @Value("${wechat.appsecret}")
    private String appSecret;

    /**
     * 微信登录
     * @param code 微信登录临时凭证
     * @return 登录结果，包含用户信息和token
     */
    @Override
    public Map<String, Object> wechatLogin(String code) {
        log.info("Wechat login with code: {}", code);

        // 1. 调用微信接口获取 openid 和 session_key
        Map<String, Object> sessionInfo = getSessionInfo(code);
        String openid = (String) sessionInfo.get("openid");
        String unionid = (String) sessionInfo.get("unionid");

        // 2. 根据 openid 查询用户
        User user = userMapper.findByOpenid(openid);

        // 3. 如果用户不存在，创建新用户
        if (user == null) {
            user = createUser(openid, unionid);
            log.info("Created new user with openid: {}", openid);
        } else {
            log.info("Found existing user with openid: {}", openid);
        }

        // 4. 生成登录凭证（这里简化处理，实际项目中应该使用 JWT）
        String token = generateToken(user.getId());

        // 5. 返回登录结果
        Map<String, Object> result = new HashMap<>();
        result.put("user", user);
        result.put("token", token);
        return result;
    }

    /**
     * 调用微信接口获取 session_info
     */
    private Map<String, Object> getSessionInfo(String code) {
        String url = String.format("https://api.weixin.qq.com/sns/jscode2session?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                appId, appSecret, code);
        log.debug("Calling wechat API: {}", url);

        // 实际项目中应该使用 restTemplate.getForObject 调用微信接口
        // 这里简化处理，直接返回模拟数据
        Map<String, Object> sessionInfo = new HashMap<>();
        sessionInfo.put("openid", "mock-openid-" + System.currentTimeMillis());
        sessionInfo.put("session_key", "mock-session-key");
        sessionInfo.put("unionid", "mock-unionid");
        return sessionInfo;
    }

    /**
     * 创建新用户
     */
    private User createUser(String openid, String unionid) {
        User user = new User();
        user.setOpenid(openid);
        user.setUnionid(unionid);
        user.setName("Wechat User" + System.currentTimeMillis());
        user.setPassword(""); // 微信登录用户不需要密码
        userMapper.insert(user);
        return user;
    }

    /**
     * 生成登录凭证
     */
    private String generateToken(Long userId) {
        // 实际项目中应该使用 JWT 生成 token
        return "mock-token-" + userId + "-" + System.currentTimeMillis();
    }
}
