package com.insight.service.impl;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.insight.service.AIService;
import com.insight.util.ocr.OCRUtil;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI服务实现类，用于处理与DeepSeek API的交互
 */
@Service
@Slf4j
public class AIServiceImpl implements AIService {

    @Value("${deepseek.api.key}")
    private String apiKey;

    @Value("${deepseek.api.url}")
    private String apiUrl;

    /**
     * 向DeepSeek API发送请求并获取响应
     * 
     * @param message 系统提示消息
     * @return DeepSeek API的响应内容
     * @throws Exception 调用过程中可能出现的异常
     */
    @Override
    public String sendDeepSeekRequest(String message) throws Exception {
        try {
            // 创建RestClient - 使用标准配置
            RestClient customRestClient = RestClient.builder()
                    .baseUrl(apiUrl)
                    .defaultHeader("Authorization", "Bearer " + apiKey)
                    .defaultHeader("Content-Type", "application/json")
                    .build();

            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-reasoner"); // 或 "deepseek-chat"
            requestBody.put("messages", List.of(
                    Map.of("role", "user", "content", message)));
            requestBody.put("max_tokens", 1000);
            // 可选：添加流式支持，如果不需要可删除
            requestBody.put("stream", false);

            // 发送请求并处理响应
            String response = customRestClient.post()
                    .uri("/chat/completions")
                    .body(requestBody)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        // 关键改进：捕获并抛出包含详细错误信息的异常
                        String errorBody = new String(res.getBody().readAllBytes(), StandardCharsets.UTF_8);
                        throw new RuntimeException("API调用失败，状态码：" + res.getStatusCode() + "，响应：" + errorBody);
                    })
                    .body(String.class);

            // 解析JSON响应
            ObjectMapper mapper = new ObjectMapper();
            JsonNode root = mapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isMissingNode() || !choices.isArray() || choices.size() == 0) {
                throw new RuntimeException("API响应格式异常，未找到choices: " + response);
            }
            return choices.get(0).path("message").path("content").asText();

        } catch (RuntimeException e) {
            // 直接重新抛出我们自定义的包含详细错误的异常
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("调用DeepSeek API失败: " + e.getMessage(), e);
        }
    }

    /**
     * 智能分析，根据用户上传的图片和文字内容进行分析
     * 
     * @param files       上传的图片文件
     * @param uuid        用户UUID
     * @param userMessage 用户文字内容
     * @param uploadPath  文件保存路径
     * @return 分析结果
     * @throws Exception 分析过程中可能出现的异常
     */
    @Override
    public String analyzeFiles(MultipartFile[] files, String uuid, String userMessage, String uploadPath)
            throws Exception {
        // 验证参数 - files现在是可选的
        // 不需要验证files是否为空，允许用户不上传文件
        if (uuid == null || uuid.isEmpty()) {
            throw new IllegalArgumentException("请提供用户UUID");
        }
        if (userMessage == null || userMessage.isEmpty()) {
            throw new IllegalArgumentException("用户文字内容不能为空");
        }

        // 处理图片，提取文字
        StringBuilder imageTextBuilder = new StringBuilder();
        if (files != null && files.length > 0) {
            // 创建用户UUID文件夹
            String userDirPath = uploadPath + File.separator + uuid;
            File userDir = new File(userDirPath);
            if (!userDir.exists()) {
                if (!userDir.mkdirs()) {
                    throw new IOException("创建用户文件夹失败");
                }
            }

            for (MultipartFile file : files) {
                // 验证文件是否为空
                if (file.isEmpty()) {
                    continue;
                }

                // 验证文件类型
                String originalFilename = file.getOriginalFilename();
                if (originalFilename == null || !isAllowedFileType(originalFilename)) {
                    throw new IllegalArgumentException("只允许上传PNG和JPG文件");
                }

                // 生成保存文件名
                String fileName = System.currentTimeMillis() + "_" + originalFilename;
                String filePath = userDirPath + File.separator + fileName;

                // 保存文件
                File destFile = new File(filePath);
                file.transferTo(destFile);

                // 使用OCRUtil提取图片中的文字
                try {
                    String extractedText = OCRUtil.recognizeText(destFile);
                    if (extractedText != null && !extractedText.isEmpty()) {
                        imageTextBuilder.append("图片内容: ").append(extractedText).append("\n");
                    }
                } catch (TesseractException e) {
                    log.error("OCR 识别失败: {}", e.getMessage(), e);
                    // 继续处理其他图片，不中断流程
                }
            }
        }

        // 构建完整的用户消息
        StringBuilder fullMessageBuilder = new StringBuilder();
        fullMessageBuilder.append("用户问题: ").append(userMessage).append("\n");
        if (imageTextBuilder.length() > 0) {
            fullMessageBuilder.append(imageTextBuilder.toString());
        }
        String fullMessage = fullMessageBuilder.toString();

        // 设置系统提示
        String systemMessage = "你是一个智能分析助手，根据用户提供的图片内容和文字问题，给出详细的分析结果。";

        // 调用AI服务处理请求
        return sendDeepSeekRequest(fullMessage);
    }

    /**
     * 验证文件类型是否允许上传
     * 
     * @param filename 文件名
     * @return 是否允许上传
     */
    private boolean isAllowedFileType(String filename) {
        // 转换为小写并检查扩展名
        String lowerFilename = filename.toLowerCase();
        return lowerFilename.endsWith(".png") || lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg");
    }
}
