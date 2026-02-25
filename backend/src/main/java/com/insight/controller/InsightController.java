package com.insight.controller;

import com.insight.common.ResultBean;
import com.insight.config.DojoConfig;
import com.insight.entity.AnalysisHistory;
import com.insight.entity.User;
import com.insight.mapper.AnalysisHistoryMapper;
import com.insight.mapper.UserMapper;
import com.insight.entity.DojoConversation;
import com.insight.mapper.DojoConversationMapper;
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
    private final AnalysisHistoryMapper analysisHistoryMapper;
    private final UserMapper userMapper;
    private final DojoConversationMapper dojoConversationMapper;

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

            // 调用 AI 服务进行统一深度分析
            Map<String, Object> result = aiService.analyzeText(content, relationship);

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

    /**
     * 分页查询用户分析历史
     *
     * @param authHeader Authorization header with Bearer token
     * @param page       页码，默认1
     * @param size       每页大小，默认10
     * @return 分页的历史记录
     */
    @GetMapping("/history/list")
    @Operation(summary = "查询分析历史", description = "分页查询用户的分析历史记录")
    public ResultBean getHistoryList(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 1. 验证token
        String token = authHeader.replace("Bearer ", "");
        User user = userMapper.findByUuid(token);
        if (user == null) {
            return ResultBean.error("未登录或token无效");
        }

        // 2. 计算offset
        int offset = (page - 1) * size;

        // 3. 查询数据
        List<AnalysisHistory> list = analysisHistoryMapper.selectByUserId(user.getId(), offset, size);
        int total = analysisHistoryMapper.countByUserId(user.getId());

        // 4. 构建响应
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", total);
        data.put("page", page);
        data.put("size", size);

        return ResultBean.success(data);
    }

    /**
     * 保存分析历史
     *
     * @param authHeader Authorization头，包含Bearer token
     * @param request     请求体，包含分析历史数据
     * @return 保存结果
     */
    @PostMapping("/history/save")
    @Operation(summary = "保存分析历史", description = "保存用户的对话分析历史记录")
    public ResultBean saveHistory(
            @Parameter(description = "Authorization头", required = true)
            @RequestHeader("Authorization") String authHeader,
            @Parameter(description = "分析历史数据", required = true)
            @RequestBody Map<String, String> request) {

        // 1. 从Authorization头中提取token
        String token = authHeader.replace("Bearer ", "");

        // 2. 通过token获取用户ID
        User user = userMapper.findByUuid(token);
        if (user == null) {
            log.warn("Save history failed: invalid token");
            return ResultBean.error("401", "未登录或token无效");
        }

        // 3. 参数验证
        String conversationText = request.get("conversationText");
        if (conversationText == null || conversationText.isBlank()) {
            return ResultBean.badRequest("对话文本不能为空");
        }

        try {
            // 4. 创建AnalysisHistory对象
            AnalysisHistory history = new AnalysisHistory();
            history.setUserId(user.getId());
            history.setConversationText(conversationText);
            history.setRelationship(request.get("relationship"));
            history.setSubtext(request.get("subtext"));
            history.setEmotions(request.get("emotions"));
            history.setPowerBalance(request.get("powerBalance"));
            history.setFlags(request.get("flags"));
            history.setStrategies(request.get("strategies"));
            history.setAnalysisSummary(request.get("analysisSummary"));

            // 5. 保存到数据库
            analysisHistoryMapper.insert(history);

            log.info("Save history success: userId={}, historyId={}", user.getId(), history.getId());
            return ResultBean.success(Map.of("id", history.getId()), "保存成功");

        } catch (Exception e) {
            log.error("Save history failed: {}", e.getMessage(), e);
            return ResultBean.error("保存失败: " + e.getMessage());
        }
    }

    /**
     * 保存演练场对话历史
     *
     * @param authHeader Authorization头，包含Bearer token
     * @param request     请求体，包含对话历史数据
     * @return 保存结果
     */
    @PostMapping("/dojo/history/save")
    @Operation(summary = "保存演练场对话", description = "保存用户的演练场对话记录")
    public ResultBean saveDojoHistory(
            @Parameter(description = "Authorization头", required = true)
            @RequestHeader("Authorization") String authHeader,
            @Parameter(description = "对话历史数据", required = true)
            @RequestBody Map<String, Object> request) {

        // 1. 验证token
        String token = authHeader.replace("Bearer ", "");
        User user = userMapper.findByUuid(token);
        if (user == null) {
            log.warn("Save dojo history failed: invalid token");
            return ResultBean.error("401", "未登录或token无效");
        }

        try {
            // 2. 创建DojoConversation对象
            DojoConversation conversation = new DojoConversation();
            conversation.setUserId(user.getId());
            conversation.setSessionId((String) request.get("sessionId"));
            conversation.setCharacterId((String) request.get("characterId"));
            conversation.setScenarioId((String) request.get("scenarioId"));
            conversation.setMessages((String) request.get("messages"));
            conversation.setFeedbackScore((Integer) request.get("feedbackScore"));
            conversation.setFeedbackAnalysis((String) request.get("feedbackAnalysis"));
            conversation.setFeedbackSuggestion((String) request.get("feedbackSuggestion"));

            // 3. 保存到数据库
            dojoConversationMapper.insert(conversation);

            log.info("Save dojo history success: userId={}, conversationId={}", user.getId(), conversation.getId());
            return ResultBean.success(Map.of("id", conversation.getId()), "保存成功");

        } catch (Exception e) {
            log.error("Save dojo history failed: {}", e.getMessage(), e);
            return ResultBean.error("保存失败: " + e.getMessage());
        }
    }

    /**
     * 分页查询演练场历史记录
     *
     * @param authHeader Authorization头，包含Bearer token
     * @param page       页码，默认1
     * @param size       每页大小，默认10
     * @return 分页的历史记录
     */
    @GetMapping("/dojo/history/list")
    @Operation(summary = "查询演练场历史", description = "分页查询用户的演练场对话记录")
    public ResultBean getDojoHistoryList(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 1. 验证token
        String token = authHeader.replace("Bearer ", "");
        User user = userMapper.findByUuid(token);
        if (user == null) {
            return ResultBean.error("未登录或token无效");
        }

        // 2. 计算offset
        int offset = (page - 1) * size;

        // 3. 查询数据
        List<DojoConversation> list = dojoConversationMapper.selectByUserId(user.getId(), offset, size);
        int total = dojoConversationMapper.countByUserId(user.getId());

        // 4. 构建响应
        Map<String, Object> data = new HashMap<>();
        data.put("list", list);
        data.put("total", total);
        data.put("page", page);
        data.put("size", size);

        return ResultBean.success(data);
    }


    /**
     * Dashboard 统计数据
     */
    @GetMapping("/dashboard/stats")
    @Operation(summary = "Dashboard统计", description = "获取用户分析次数、演练次数等统计数据")
    public ResultBean getDashboardStats(
            @RequestHeader("Authorization") String authHeader) {

        String token = authHeader.replace("Bearer ", "");
        User user = userMapper.findByUuid(token);
        if (user == null) {
            return ResultBean.error("未登录或token无效");
        }

        try {
            int analysisCount = analysisHistoryMapper.countByUserId(user.getId());
            int dojoCount = dojoConversationMapper.countByUserId(user.getId());
            double wisdomScore = Math.min(10.0, Math.round((analysisCount * 0.05 + dojoCount * 0.1) * 10.0) / 10.0);

            Map<String, Object> stats = new HashMap<>();
            stats.put("analysisCount", analysisCount);
            stats.put("dojoCount", dojoCount);
            stats.put("wisdomScore", wisdomScore);

            return ResultBean.success(stats);
        } catch (Exception e) {
            log.error("Get dashboard stats failed: {}", e.getMessage(), e);
            return ResultBean.error("获取统计数据失败: " + e.getMessage());
        }
    }

    /**
     * 成长曲线数据
     */
    @GetMapping("/dashboard/trends")
    @Operation(summary = "成长曲线", description = "获取用户指定天数内的分析趋势数据")
    public ResultBean getDashboardTrends(
            @RequestHeader("Authorization") String authHeader,
            @RequestParam(defaultValue = "30") int days) {

        String token = authHeader.replace("Bearer ", "");
        User user = userMapper.findByUuid(token);
        if (user == null) {
            return ResultBean.error("未登录或token无效");
        }

        try {
            List<Map<String, Object>> trends = analysisHistoryMapper.countByDays(user.getId(), days);
            Map<String, Object> data = new HashMap<>();
            data.put("trends", trends);
            data.put("days", days);
            return ResultBean.success(data);
        } catch (Exception e) {
            log.error("Get dashboard trends failed: {}", e.getMessage(), e);
            return ResultBean.error("获取趋势数据失败: " + e.getMessage());
        }
    }
}
