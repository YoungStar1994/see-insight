package com.insight.service;

/**
 * 验证码服务接口，用于生成和验证验证码
 */
public interface CaptchaService {

    /**
     * 生成验证码
     * @param ip 请求IP
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @return CaptchaResult 包含图片Base64和验证码
     */
    CaptchaResult generateCaptcha(String ip, String deviceId, String phone);

    /**
     * 验证验证码
     * @param ip 请求IP
     * @param deviceId 设备唯一标识
     * @param phone 手机号
     * @param captchaKey 验证码 Redis key（UUID）
     * @param userInput 用户输入的验证码
     * @return 验证结果
     */
    boolean verifyCaptcha(String ip, String deviceId, String phone, String captchaKey, String userInput);

    /**
     * 验证码结果封装
     */
    public static class CaptchaResult {
        private final String key;
        private final String image;
        private final String code;

        public CaptchaResult(String key, String image, String code) {
            this.key = key;
            this.image = image;
            this.code = code;
        }

        public String getKey() {
            return key;
        }

        public String getImage() {
            return image;
        }

        public String getCode() {
            return code;
        }
    }
}
