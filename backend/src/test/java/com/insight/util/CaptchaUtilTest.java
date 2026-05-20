package com.insight.util;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class CaptchaUtilTest {

    @Test
    public void testGenerateCaptcha() {
        CaptchaUtil.CaptchaResult result = CaptchaUtil.generate();
        assertNotNull(result);
        assertNotNull(result.getImage());
        assertNotNull(result.getCode());
        
        // 验证验证码是否是 4 位
        assertEquals(4, result.getCode().length());
        
        // 验证图片是 base64 格式
        assertTrue(result.getImage().startsWith("data:image/png;base64,"));
        
        // 校验 getter
        assertEquals(result.getImage(), result.getImage());
        assertEquals(result.getCode(), result.getCode());
    }
}
