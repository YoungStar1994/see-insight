package com.insight.util;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * 图形验证码生成工具类
 * 使用 Java 内置 Graphics2D 生成简单验证码图片
 */
public class CaptchaUtil {

    private static final String CHARACTERS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final int WIDTH = 120;
    private static final int HEIGHT = 50;
    private static final int CODE_LENGTH = 4;

    /**
     * 生成验证码图片
     * @return CaptchaResult 包含 base64 图片和验证码文本
     */
    public static CaptchaResult generate() {
        BufferedImage image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();

        // 背景色
        g.setColor(new Color(240, 244, 250));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        SecureRandom random = new SecureRandom();

        // 生成验证码文本
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CHARACTERS.charAt(random.nextInt(CHARACTERS.length())));
        }
        String captchaCode = code.toString();

        // 绘制干扰线
        for (int i = 0; i < 4; i++) {
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200), 100));
            int x1 = random.nextInt(WIDTH);
            int y1 = random.nextInt(HEIGHT);
            int x2 = random.nextInt(WIDTH);
            int y2 = random.nextInt(HEIGHT);
            g.drawLine(x1, y1, x2, y2);
        }

        // 绘制验证码字符（每个字符独立颜色和旋转）
        int perCharWidth = (WIDTH - 20) / CODE_LENGTH;
        int startX = 15;
        for (int i = 0; i < CODE_LENGTH; i++) {
            char ch = captchaCode.charAt(i);

            // 随机颜色（蓝紫色调）
            int red = 80 + random.nextInt(100);
            int green = 50 + random.nextInt(80);
            int blue = 180 + random.nextInt(75);
            g.setColor(new Color(red, green, blue));

            // 随机字体大小和旋转
            int fontSize = 26 + random.nextInt(10);
            Font font = new Font("Arial", Font.BOLD | Font.ITALIC, fontSize);
            g.setFont(font);

            // 随机旋转角度
            double theta = (random.nextDouble() - 0.5) * 0.4;
            int charX = startX + i * perCharWidth;
            int charY = HEIGHT / 2 + fontSize / 3;

            g.rotate(theta, charX, charY);
            g.drawString(String.valueOf(ch), charX, charY);
            g.rotate(-theta, charX, charY);
        }

        // 绘制散点干扰
        for (int i = 0; i < 60; i++) {
            g.setColor(new Color(random.nextInt(200), random.nextInt(200), random.nextInt(200), 80));
            g.fillOval(random.nextInt(WIDTH), random.nextInt(HEIGHT), 2, 2);
        }

        g.dispose();

        // 转换为 Base64
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try {
            ImageIO.write(image, "PNG", baos);
        } catch (IOException e) {
            throw new RuntimeException("Failed to generate captcha image", e);
        }
        byte[] imageBytes = baos.toByteArray();
        String base64Image = "data:image/png;base64," + Base64.getEncoder().encodeToString(imageBytes);

        return new CaptchaResult(base64Image, captchaCode);
    }

    /**
     * 验证码结果封装
     */
    public static class CaptchaResult {
        private final String image;
        private final String code;

        public CaptchaResult(String image, String code) {
            this.image = image;
            this.code = code;
        }

        public String getImage() {
            return image;
        }

        public String getCode() {
            return code;
        }
    }
}
