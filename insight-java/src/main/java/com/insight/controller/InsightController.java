package com.insight.controller;

import com.insight.common.ResultBean;
import com.insight.config.DojoConfig;
import com.insight.service.AIService;
import com.insight.util.prompts.Prompts;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Insight 分析控制器
 * 提供对话分析和演练场功能的 API
 */
@RestController
@RequestMapping("/insight")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "Insight 分析接口", description = "社交对话深度分析和演练场功能")
public class InsightController {

    private final AIService aiService;
    private final DojoConfig dojoConfig;

    /**
     * 社交对话深度分析
     *
     * @param request 请求体，包含 content 和 relationship
     * @return 分析结果
     */
    @PostMapping("/analyze")
    @Operation(summary = "对话分析", description = "使用心理学模型对社交对话进行深度分析")
    public ResultBean analyze(
            @Parameter(description = "分析请求", required = true)
            @RequestBody Map<String, String> request) {

        String content = request.get("content");
        String relationship = request.getOrDefault("relationship", "一般人际关系");

        // 参数验证
        if (content == null || content.isBlank()) {
            return ResultBean.badRequest("内容不能为空");
        }

        if (content.length() > 10000) {
            return ResultBean.badRequest("内容长度不能超过 10000 字符");
        }

        try {
            log.info("Analyze request - relationship: {}, content length: {}",
                    relationship, content.length());

            // 生成系统提示词
            String systemPrompt = Prompts.getAnalysisSystemPrompt(relationship);

            // 构建消息列表
            List<Map<String, Object>> messages = new ArrayList<>();
            messages.add(Map.of("role", "system", "content", systemPrompt));
            messages.add(Map.of("role", "user", "content", content));

            // 调用 AI 服务
            Map<String, Object> response = aiService.chatCompletion(
                    messages, 1.0, 2000, true);

            // 解析响应
            Map<String, Object> result = aiService.parseResponse(response);

            log.info("Analyze completed successfully");
            return ResultBean.success(Map.of("result", result), "分析完成");

        } catch (Exception e) {
            log.error("Analyze failed: {}", e.getMessage(), e);
            return ResultBean.error("分析失败: " + e.getMessage());
        }
    }

    /**
     * 演练场对话
     *
     * @param request 请求体，包含 messages, characterId, scenarioId
     * @return 角色回复和反馈
     */
    @PostMapping("/dojo/chat")
    @Operation(summary = "演练场对话", description = "与虚拟角色进行对话练习")
    public ResultBean dojoChat(
            @Parameter(description = "对话请求", required = true)
            @RequestBody Map<String, Object> request) {

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> messages = (List<Map<String, Object>>) request.get("messages");
        String characterId = (String) request.get("characterId");
        String scenarioId = (String) request.get("scenarioId");

        // 参数验证
        if (messages == null || messages.isEmpty()) {
            return ResultBean.badRequest("消息列表不能为空");
        }

        if (messages.size() > 100) {
            return ResultBean.badRequest("消息历史最多 100 条");
        }

        try {
            // 确定角色和上下文
            DojoConfig.Character character = dojoConfig.getDefaultCharacter();
            String contextPrompt = "";

            if (scenarioId != null && !scenarioId.isEmpty()) {
                DojoConfig.Scenario scenario = dojoConfig.getScenario(scenarioId);
                if (scenario != null) {
                    character = dojoConfig.getCharacter(scenario.getCharacterBase());
                    if (character == null) {
                        character = dojoConfig.getDefaultCharacter();
                    }
                    contextPrompt = String.format("\n当前剧本：【%s】\n剧本任务：%s\n",
                            scenario.getName(), scenario.getDescription());
                }
            } else if (characterId != null && !characterId.isEmpty()) {
                DojoConfig.Character selectedChar = dojoConfig.getCharacter(characterId);
                if (selectedChar != null) {
                    character = selectedChar;
                }
            }

            // 生成系统提示词
            String systemPrompt = Prompts.getDojoSystemPrompt(
                    character.getName(),
                    character.getDescription(),
                    String.join("、", character.getTraits()),
                    contextPrompt
            );

            // 构建消息列表
            List<Map<String, Object>> formattedMessages = new ArrayList<>();
            formattedMessages.add(Map.of("role", "system", "content", systemPrompt));

            for (Map<String, Object> msg : messages) {
                Map<String, Object> formattedMsg = new HashMap<>();
                formattedMsg.put("role", msg.get("role"));
                formattedMsg.put("content", msg.get("content"));

                // 保留 reasoning_details 如果存在
                if (msg.containsKey("reasoning_details")) {
                    formattedMsg.put("reasoning_details", msg.get("reasoning_details"));
                }

                formattedMessages.add(formattedMsg);
            }

            log.info("Dojo chat request - character: {}, messages count: {}",
                    character.getId(), messages.size());

            // 调用 AI 服务
            Map<String, Object> response = aiService.chatCompletion(
                    formattedMessages, 0.8, 1000, true);

            // 解析响应
            Map<String, Object> result = aiService.parseResponse(response);

            // 添加推理详情（如果有）
            Map<String, Object> reasoningDetails = aiService.getReasoningDetails(response);
            if (reasoningDetails != null) {
                result.put("reasoning_details", reasoningDetails);
            }

            log.info("Dojo chat completed successfully");
            return ResultBean.success(result, "对话完成");

        } catch (Exception e) {
            log.error("Dojo chat failed: {}", e.getMessage(), e);
            return ResultBean.error("对话失败: " + e.getMessage());
        }
    }

    /**
     * 获取演练场配置
     *
     * @return 角色和场景配置
     */
    @GetMapping("/dojo/config")
    @Operation(summary = "获取演练场配置", description = "获取可用的角色和场景列表")
    public ResultBean getDojoConfig() {
        try {
            Map<String, Object> config = new HashMap<>();
            config.put("characters", dojoConfig.getCharacters());
            config.put("scenarios", dojoConfig.getScenarios());

            return ResultBean.success(config, "获取配置成功");
        } catch (Exception e) {
            log.error("Get dojo config failed: {}", e.getMessage(), e);
            return ResultBean.error("获取配置失败: " + e.getMessage());
        }
    }

    /**
     * 健康检查接口
     */
    @GetMapping("/health")
    @Operation(summary = "健康检查", description = "检查服务是否正常运行")
    public ResultBean healthCheck() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "ok");
        status.put("time", java.time.Instant.now().toString());
        status.put("service", "insight-java");

        return ResultBean.success(status);
    }
}

