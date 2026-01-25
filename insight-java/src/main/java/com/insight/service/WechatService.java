package com.insight.service;

import java.util.Map;

/**
 * 微信服务接口，用于处理微信相关的业务逻辑
 */
public interface WechatService {

    /**
     * 微信登录
     * @param code 微信登录临时凭证
     * @return 登录结果，包含用户信息和token
     */
    Map<String, Object> wechatLogin(String code);
}
