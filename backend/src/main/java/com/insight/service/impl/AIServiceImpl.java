package com.insight.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.insight.service.AIService;
import com.insight.util.ocr.OCRUtil;
import com.insight.util.prompts.Prompts;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * AI服务实现类
 * 支持 DeepSeek 直接调用和 OpenRouter 网关调用
 */
@Service
@Slf4j
public class AIServiceImpl implements AIService {

    // DeepSeek 直接调用配置
    @Value("${deepseek.api.key}")
    private String deepseekApiKey;

    @Value("${deepseek.api.url}")
    private String deepseekApiUrl;

    // OpenRouter 网关调用配置
    @Value("${openrouter.api.key:${OPENROUTER_API_KEY:}}")
    private String openrouterApiKey;

    @Value("${openrouter.api.url:https://openrouter.ai/api/v1}")
    private String openrouterApiUrl;

    @Value("${openrouter.model:deepseek/deepseek-chat}")
    private String openrouterModel;

    private RestClient openrouterRestClient;
    private final ObjectMapper objectMapper;

    public AIServiceImpl() {
        this.objectMapper = new ObjectMapper();
    }

    @PostConstruct
    public void init() {
        if (openrouterApiKey == null || openrouterApiKey.isEmpty()) {
            log.warn("OpenRouter API Key is not configured. Please set OPENROUTER_API_KEY environment variable.");
        }

        this.openrouterRestClient = RestClient.builder()
                .baseUrl(openrouterApiUrl)
                .defaultHeader("Content-Type", "application/json")
                .defaultHeader("HTTP-Referer", "https://github.com/jesse-yang/see-insight")
                .defaultHeader("X-Title", "See Insight (Java)")
                .build();
    }

    // ============ DeepSeek 直接调用方法 ============

    /**
     * 向DeepSeek API发送请求并获取响应
     */
    @Override
    public String sendDeepSeekRequest(String message) throws Exception {
        try {
            RestClient customRestClient = RestClient.builder()
                    .baseUrl(deepseekApiUrl)
                    .defaultHeader("Authorization", "Bearer " + deepseekApiKey)
                    .defaultHeader("Content-Type", "application/json")
                    .build();

            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", "deepseek-reasoner");
            requestBody.put("messages", List.of(
                    Map.of("role", "user", "content", message)));
            requestBody.put("max_tokens", 1000);
            requestBody.put("stream", false);

            String response = customRestClient.post()
                    .uri("/chat/completions")
                    .body(requestBody)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        String errorBody = new String(res.getBody().readAllBytes(), StandardCharsets.UTF_8);
                        throw new RuntimeException("API调用失败，状态码：" + res.getStatusCode() + "，响应：" + errorBody);
                    })
                    .body(String.class);

            JsonNode root = objectMapper.readTree(response);
            JsonNode choices = root.path("choices");
            if (choices.isMissingNode() || !choices.isArray() || choices.isEmpty()) {
                throw new RuntimeException("API响应格式异常，未找到choices: " + response);
            }
            return choices.get(0).path("message").path("content").asText();

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("调用DeepSeek API失败: " + e.getMessage(), e);
        }
    }

    /**
     * 智能分析，根据用户上传的图片和文字内容进行分析
     */
    @Override
    public String analyzeFiles(MultipartFile[] files, String uuid, String userMessage, String uploadPath)
            throws Exception {
        if (uuid == null || uuid.isEmpty()) {
            throw new IllegalArgumentException("请提供用户UUID");
        }
        if (userMessage == null || userMessage.isEmpty()) {
            throw new IllegalArgumentException("用户文字内容不能为空");
        }

        StringBuilder imageTextBuilder = new StringBuilder();
        if (files != null && files.length > 0) {
            String userDirPath = uploadPath + File.separator + uuid;
            File userDir = new File(userDirPath);
            if (!userDir.exists()) {
                if (!userDir.mkdirs()) {
                    throw new IOException("创建用户文件夹失败");
                }
            }

            for (MultipartFile file : files) {
                if (file.isEmpty()) {
                    continue;
                }

                String originalFilename = file.getOriginalFilename();
                if (originalFilename == null || !isAllowedFileType(originalFilename)) {
                    throw new IllegalArgumentException("只允许上传PNG和JPG文件");
                }

                // 防御路径遍历漏洞：清理原始文件名
                String safeFilename = originalFilename.replaceAll("[\\\\/:*?\"<>|]", "_");
                String fileName = System.currentTimeMillis() + "_" + safeFilename;
                String filePath = userDirPath + File.separator + fileName;

                File destFile = new File(filePath);
                file.transferTo(destFile);

                try {
                    String extractedText = OCRUtil.recognizeText(destFile);
                    if (extractedText != null && !extractedText.isEmpty()) {
                        imageTextBuilder.append("图片内容: ").append(extractedText).append("\n");
                    }
                } catch (TesseractException e) {
                    log.error("OCR 识别失败: {}", e.getMessage(), e);
                } finally {
                    // 修复临时文件泄露：无论识别成功与否，删除上传到磁盘的图片文件
                    if (destFile.exists()) {
                        if (!destFile.delete()) {
                            log.warn("未能成功删除临时文件: {}", destFile.getAbsolutePath());
                        }
                    }
                }
            }
        }

        StringBuilder fullMessageBuilder = new StringBuilder();
        fullMessageBuilder.append("用户问题: ").append(userMessage).append("\n");
        if (imageTextBuilder.length() > 0) {
            fullMessageBuilder.append(imageTextBuilder.toString());
        }

        return sendDeepSeekRequest(fullMessageBuilder.toString());
    }
    @Override
    public Map<String, Object> analyzeImage(MultipartFile file, String relationship) throws Exception {
        // 1. 提取文字 (OCR)
        String extractedText = extractTextFromImage(file);

        // 2. 深度分析
        Map<String, Object> analysisResult = analyzeText(extractedText, relationship);

        // 3. 将提取的文字也返回给前端
        Map<String, Object> result = new HashMap<>(analysisResult);
        result.put("extractedContent", extractedText);

        return result;
    }

    @Override
    public String extractTextFromImage(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传的图片不能为空");
        }

        byte[] bytes = file.getBytes();
        String base64Image = Base64.getEncoder().encodeToString(bytes);
        String mimeType = file.getContentType();
        if (mimeType == null) mimeType = "image/jpeg";

        // 构建 OCR 专门请求
        Map<String, Object> textContent = new HashMap<>();
        textContent.put("type", "text");
        textContent.put("text", Prompts.getOcrPrompt());

        Map<String, Object> imageContent = new HashMap<>();
        imageContent.put("type", "image_url");
        Map<String, String> imageUrl = new HashMap<>();
        imageUrl.put("url", "data:" + mimeType + ";base64," + base64Image);
        imageContent.put("image_url", imageUrl);

        List<Map<String, Object>> messages = List.of(
            Map.of("role", "user", "content", List.of(textContent, imageContent))
        );

        String originalModel = this.openrouterModel;
        try {
            this.openrouterModel = "google/gemini-3-flash-preview";
            Map<String, Object> response = chatCompletion(messages, 0.1, 1000, false);
            
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new RuntimeException("OCR response has no choices");
            }
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");
        } finally {
            this.openrouterModel = originalModel;
        }
    }

    @Override
    public Map<String, Object> analyzeText(String content, String relationship) throws Exception {
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("分析内容不能为空");
        }

        String systemPrompt = Prompts.getAnalysisSystemPrompt(relationship);
        
        List<Map<String, Object>> messages = new ArrayList<>();
        messages.add(Map.of("role", "system", "content", systemPrompt));
        messages.add(Map.of("role", "user", "content", content));

        // 调用 AI 服务，启用推理
        Map<String, Object> response = chatCompletion(messages, 1.0, 2000, true);
        
        // 解析 JSON 响应
        return parseResponse(response);
    }

    @Override
    public Map<String, Object> analyzeAudio(MultipartFile file, String relationship) throws Exception {
        // 1. 语音转文字 (ASR)
        String extractedText = extractTextFromAudio(file);

        // 2. 深度分析
        Map<String, Object> analysisResult = analyzeText(extractedText, relationship);

        // 3. 将提取的文字也返回给前端
        Map<String, Object> result = new HashMap<>(analysisResult);
        result.put("extractedContent", extractedText);

        return result;
    }

    @Override
    public String extractTextFromAudio(MultipartFile file) throws Exception {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("上传的语音文件不能为空");
        }

        byte[] bytes = file.getBytes();
        String base64Audio = Base64.getEncoder().encodeToString(bytes);
        String mimeType = file.getContentType();
        if (mimeType == null) mimeType = "audio/wav";

        // 构建 ASR 专门请求
        Map<String, Object> textContent = new HashMap<>();
        textContent.put("type", "text");
        textContent.put("text", Prompts.getAudioTranscriptionPrompt());

        Map<String, Object> audioContent = new HashMap<>();
        audioContent.put("type", "input_audio");
        Map<String, String> inputAudio = new HashMap<>();
        inputAudio.put("data", base64Audio);
        // 提取音频格式，如 "audio/wav" -> "wav"
        String format = mimeType.contains("/") ? mimeType.substring(mimeType.lastIndexOf("/") + 1) : "wav";
        inputAudio.put("format", format);
        audioContent.put("input_audio", inputAudio);

        List<Map<String, Object>> messages = List.of(
            Map.of("role", "user", "content", List.of(textContent, audioContent))
        );

        String originalModel = this.openrouterModel;
        try {
            // 使用支持音频的模型进行语音识别
            this.openrouterModel = "openai/gpt-4o-mini-audio-preview";
            Map<String, Object> response = chatCompletion(messages, 0.1, 2000, false);
            
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new RuntimeException("ASR response has no choices");
            }
            Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
            return (String) message.get("content");
        } finally {
            this.openrouterModel = originalModel;
        }
    }

    // ============ OpenRouter 网关调用方法 ============

    /**
     * 通过 OpenRouter 发送聊天完成请求
     */
    @Override
    public Map<String, Object> chatCompletion(List<Map<String, Object>> messages,
                                               Double temperature,
                                               Integer maxTokens,
                                               Boolean reasoning) {
        if (openrouterApiKey == null || openrouterApiKey.isEmpty()) {
            throw new RuntimeException("API Key is not configured. Please set OPENROUTER_API_KEY in environment variable");
        }

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("model", openrouterModel);
        requestBody.put("messages", messages);
        requestBody.put("temperature", temperature != null ? temperature : 1.0);
        requestBody.put("max_tokens", maxTokens != null ? maxTokens : 2000);
        requestBody.put("response_format", Map.of("type", "json_object"));

        if (Boolean.TRUE.equals(reasoning)) {
            requestBody.put("reasoning", Map.of("enabled", true));
        }

        try {
            log.debug("Sending request to OpenRouter API: {}", openrouterApiUrl);

            String response = openrouterRestClient.post()
                    .uri("/chat/completions")
                    .header("Authorization", "Bearer " + openrouterApiKey)
                    .body(requestBody)
                    .retrieve()
                    .onStatus(HttpStatusCode::isError, (req, res) -> {
                        String errorBody = new String(res.getBody().readAllBytes(), StandardCharsets.UTF_8);
                        log.error("OpenRouter API Error: status={}, body={}", res.getStatusCode(), errorBody);
                        throw new RuntimeException("API调用失败，状态码：" + res.getStatusCode() + "，响应：" + errorBody);
                    })
                    .body(String.class);

            log.debug("Received response from OpenRouter API");
            return objectMapper.readValue(response, new TypeReference<Map<String, Object>>() {});

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("OpenRouter Request Error: {}", e.getMessage(), e);
            throw new RuntimeException("AI 服务请求失败: " + e.getMessage(), e);
        }
    }

    /**
     * 解析 API 响应，提取 JSON 内容
     */
    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> parseResponse(Map<String, Object> response) {
        try {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new RuntimeException("AI response has no choices");
            }

            Map<String, Object> firstChoice = choices.get(0);
            Map<String, Object> message = (Map<String, Object>) firstChoice.get("message");
            String content = (String) message.get("content");

            if (content == null || content.isEmpty()) {
                throw new RuntimeException("AI response content is empty");
            }

            content = cleanJsonContent(content);
            Map<String, Object> parsed = objectMapper.readValue(content, new TypeReference<Map<String, Object>>() {});
            return normalizeAnalysisResult(parsed);

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            log.error("Parse Response Error: {}", e.getMessage(), e);
            throw new RuntimeException("AI 响应解析失败: " + e.getMessage(), e);
        }
    }

    private Map<String, Object> normalizeAnalysisResult(Map<String, Object> result) {
        Map<String, Object> normalized = new LinkedHashMap<>(result);

        normalized.putIfAbsent("riskLevel", Map.of(
                "level", "medium",
                "label", "中风险",
                "reason", stringValue(result.get("analysisSummary"), "模型未返回风险依据，请结合上下文谨慎判断")
        ));

        normalized.putIfAbsent("priorityInsight", Map.of(
                "title", "核心判断",
                "summary", stringValue(result.get("analysisSummary"), "当前结果缺少核心判断摘要"),
                "whyItMatters", "建议结合证据和上下文后再决定回应方式"
        ));

        normalized.putIfAbsent("evidenceQuotes", List.of());
        normalized.putIfAbsent("nextReplies", buildFallbackReplies(result.get("strategies")));
        normalized.putIfAbsent("actionPlan", List.of(
                Map.of("step", 1, "title", "先确认事实", "description", "回看原文，区分事实、情绪和推测"),
                Map.of("step", 2, "title", "选择回应强度", "description", "根据关系和风险等级选择温和、坚定或降温回应"),
                Map.of("step", 3, "title", "保留边界", "description", "回应后观察对方是否尊重你的界限")
        ));
        normalized.putIfAbsent("followUpQuestions", List.of("这段对话前后发生了什么？", "你希望这次沟通达到什么结果？"));
        normalized.putIfAbsent("confidence", Map.of(
                "score", 0.0,
                "label", "低",
                "limits", List.of("模型未返回置信度信息", "需要更多上下文确认判断")
        ));

        return normalized;
    }

    private List<Map<String, Object>> buildFallbackReplies(Object strategies) {
        if (!(strategies instanceof Map<?, ?> strategiesMap)) {
            return List.of();
        }

        List<Map<String, Object>> replies = new ArrayList<>();
        Object soft = strategiesMap.get("soft");
        Object firm = strategiesMap.get("firm");

        String softText = extractSuggestionText(soft);
        if (!softText.isBlank()) {
            replies.add(Map.of(
                    "style", "soft",
                    "label", "温和回应",
                    "text", softText,
                    "whenToUse", "希望维持连接并降低对抗时",
                    "risk", "可能不足以阻止持续越界"
            ));
        }

        String firmText = extractSuggestionText(firm);
        if (!firmText.isBlank()) {
            replies.add(Map.of(
                    "style", "firm",
                    "label", "坚定回应",
                    "text", firmText,
                    "whenToUse", "需要明确边界时",
                    "risk", "可能让对方短暂不适或反击"
            ));
        }

        return replies;
    }

    private String extractSuggestionText(Object value) {
        if (value instanceof String text) {
            return text;
        }
        if (value instanceof Map<?, ?> map) {
            Object suggestion = map.get("suggestion");
            if (suggestion instanceof String text) {
                return text;
            }
        }
        return "";
    }

    private String stringValue(Object value, String fallback) {
        if (value instanceof String text && !text.isBlank()) {
            return text;
        }
        return fallback;
    }

    /**
     * 获取响应中的推理详情
     */
    @Override
    @SuppressWarnings("unchecked")
    public Map<String, Object> getReasoningDetails(Map<String, Object> response) {
        try {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) response.get("choices");
            if (choices == null || choices.isEmpty()) {
                return null;
            }

            Map<String, Object> firstChoice = choices.get(0);
            Map<String, Object> message = (Map<String, Object>) firstChoice.get("message");

            if (message.containsKey("reasoning_details")) {
                return (Map<String, Object>) message.get("reasoning_details");
            }

            return null;
        } catch (Exception e) {
            log.warn("Failed to extract reasoning details: {}", e.getMessage());
            return null;
        }
    }

    // ============ 工具方法 ============

    private boolean isAllowedFileType(String filename) {
        String lowerFilename = filename.toLowerCase();
        return lowerFilename.endsWith(".png") || lowerFilename.endsWith(".jpg") || lowerFilename.endsWith(".jpeg");
    }

    private String cleanJsonContent(String content) {
        if (content == null) {
            return null;
        }

        String trimmed = content.trim();

        if (trimmed.startsWith("```json")) {
            trimmed = trimmed.substring(7);
        } else if (trimmed.startsWith("```")) {
            trimmed = trimmed.substring(3);
        }

        if (trimmed.endsWith("```")) {
            trimmed = trimmed.substring(0, trimmed.length() - 3);
        }

        return trimmed.trim();
    }
}
