package com.insight.controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.insight.common.ResultBean;
import com.insight.config.CustomDojoConfig;
import com.insight.config.DojoConfig;
import com.insight.entity.AnalysisHistory;
import com.insight.entity.CustomDojoRole;
import com.insight.entity.CustomDojoScenario;
import com.insight.entity.DojoConversation;
import com.insight.entity.User;
import com.insight.mapper.AnalysisHistoryMapper;
import com.insight.mapper.UserMapper;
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
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    private static final Pattern ENGLISH_WORD_PATTERN = Pattern.compile("[A-Za-z][A-Za-z\\-]{2,}");
    private static final Pattern CHINESE_SEGMENT_PATTERN = Pattern.compile("[\\u4e00-\\u9fa5]{2,8}");
    private static final Set<String> STOP_WORDS = Set.of(
            "我们", "你们", "他们", "这个", "那个", "一种", "已经", "因为", "所以", "但是", "如果",
            "然后", "就是", "不是", "没有", "什么", "怎么", "这样", "时候", "自己", "需要", "可能",
            "感觉", "问题", "对方", "进行", "通过", "让我", "你的", "我的", "他的", "她的", "以及",
            "分析", "总结", "记录", "情况", "出现", "当前", "最近", "仍然", "正在", "继续"
    );
    private static final List<Map<String, Object>> DEFAULT_KEYWORDS = List.of(
            createKeywordItem("洞察力", 12),
            createKeywordItem("边界感", 10),
            createKeywordItem("共情力", 9),
            createKeywordItem("识别力", 8),
            createKeywordItem("稳定度", 7)
    );
    private static final List<Map<String, Object>> DEFAULT_PATTERNS = List.of(
            createPatternItem("煤气灯识别", 40),
            createPatternItem("情感勒索", 25),
            createPatternItem("共情响应", 20),
            createPatternItem("边界设立", 15)
    );
    private static final List<Map<String, Object>> DEFAULT_RADAR = List.of(
            createRadarItem("风险识别", 72),
            createRadarItem("边界感", 68),
            createRadarItem("共情力", 74),
            createRadarItem("洞察力", 80),
            createRadarItem("稳定度", 66)
    );
    private static final Map<String, List<String>> PATTERN_RULES = createPatternRules();

    private final AIService aiService;
    private final DojoConfig dojoConfig;
    private final CustomDojoConfig customDojoConfig;
    private final AnalysisHistoryMapper analysisHistoryMapper;
    private final UserMapper userMapper;
    private final DojoConversationMapper dojoConversationMapper;
    private final ObjectMapper objectMapper;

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
            jakarta.servlet.http.HttpServletRequest httpRequest,
            @Parameter(description = "对话请求", required = true)
            @RequestBody Map<String, Object> request) {

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> messages = (List<Map<String, Object>>) request.get("messages");
        String characterId = (String) request.get("characterId");
        String scenarioId = (String) request.get("scenarioId");
        Long userId = (Long) httpRequest.getAttribute("userId");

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
                } else {
                    CustomDojoScenario customScenario = customDojoConfig.getCustomScenario(userId, scenarioId);
                    if (customScenario != null) {
                        DojoConfig.Character customOpponent = customDojoConfig.buildScenarioOpponent(customScenario);
                        if (customOpponent != null) {
                            character = customOpponent;
                        }
                        contextPrompt = customDojoConfig.buildScenarioPrompt(customScenario);
                    }
                }
            } else if (characterId != null && !characterId.isEmpty()) {
                DojoConfig.Character selectedChar = dojoConfig.getCharacter(characterId);
                if (selectedChar != null) {
                    character = selectedChar;
                } else {
                    DojoConfig.Character customCharacter = customDojoConfig.getCustomCharacter(userId, characterId);
                    if (customCharacter != null) {
                        character = customCharacter;
                    }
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
    public ResultBean getDojoConfig(jakarta.servlet.http.HttpServletRequest request) {
        try {
            Long userId = (Long) request.getAttribute("userId");
            Map<String, Object> config = new HashMap<>();
            config.put("characters", customDojoConfig.buildCharactersView(dojoConfig.getCharacters(), userId));
            config.put("scenarios", customDojoConfig.buildScenariosView(dojoConfig.getScenarios(), userId));
            config.put("customRoles", customDojoConfig.getCustomRoleViews(userId));
            config.put("customScenarios", customDojoConfig.getCustomScenarioViews(userId));

            return ResultBean.success(config, "获取配置成功");
        } catch (Exception e) {
            log.error("Get dojo config failed: {}", e.getMessage(), e);
            return ResultBean.error("获取配置失败: " + e.getMessage());
        }
    }

    @PostMapping("/dojo/custom-role")
    @Operation(summary = "保存自定义角色", description = "保存当前用户创建的演练角色")
    public ResultBean saveCustomRole(
            jakarta.servlet.http.HttpServletRequest request,
            @RequestBody Map<String, String> payload) {

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId <= 0L) {
            return ResultBean.error("401", "登录后才可创建自定义角色");
        }

        String name = safeTrim(payload.get("name"));
        String description = safeTrim(payload.get("description"));
        String behaviorStyle = safeTrim(payload.get("behaviorStyle"));
        String difficulty = safeTrim(payload.get("difficulty"));

        if (name.isBlank() || description.isBlank() || behaviorStyle.isBlank() || difficulty.isBlank()) {
            return ResultBean.badRequest("角色名称、描述、行为风格和难度不能为空");
        }

        try {
            CustomDojoRole role = customDojoConfig.saveCustomRole(userId, name, description, behaviorStyle, difficulty);
            return ResultBean.success(Map.of(
                    "id", role.getId(),
                    "role", customDojoConfig.toRoleView(role)
            ), "自定义角色保存成功");
        } catch (Exception e) {
            log.error("Save custom role failed: {}", e.getMessage(), e);
            return ResultBean.error("保存自定义角色失败: " + e.getMessage());
        }
    }

    @GetMapping("/dojo/custom-roles")
    @Operation(summary = "获取自定义角色列表", description = "获取当前用户创建的自定义角色")
    public ResultBean getCustomRoles(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId <= 0L) {
            return ResultBean.success(Map.of("list", List.of()), "获取自定义角色成功");
        }

        try {
            return ResultBean.success(
                    Map.of("list", customDojoConfig.getCustomRoleViews(userId)),
                    "获取自定义角色成功"
            );
        } catch (Exception e) {
            log.error("Get custom roles failed: {}", e.getMessage(), e);
            return ResultBean.error("获取自定义角色失败: " + e.getMessage());
        }
    }

    @PostMapping("/dojo/custom-scenario")
    @Operation(summary = "保存自定义剧本", description = "保存当前用户创建的演练剧本")
    public ResultBean saveCustomScenario(
            jakarta.servlet.http.HttpServletRequest request,
            @RequestBody Map<String, String> payload) {

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId <= 0L) {
            return ResultBean.error("401", "登录后才可创建自定义剧本");
        }

        String name = safeTrim(payload.get("name"));
        String description = safeTrim(payload.get("description"));
        String objective = safeTrim(payload.get("objective"));
        String possibleReactions = safeTrim(payload.get("possibleReactions"));

        if (name.isBlank() || description.isBlank() || objective.isBlank() || possibleReactions.isBlank()) {
            return ResultBean.badRequest("剧本名称、场景描述、目标设定和对方反应不能为空");
        }

        try {
            CustomDojoScenario scenario = customDojoConfig.saveCustomScenario(userId, name, description, objective, possibleReactions);
            return ResultBean.success(Map.of(
                    "id", scenario.getId(),
                    "scenario", customDojoConfig.toScenarioView(scenario)
            ), "自定义剧本保存成功");
        } catch (Exception e) {
            log.error("Save custom scenario failed: {}", e.getMessage(), e);
            return ResultBean.error("保存自定义剧本失败: " + e.getMessage());
        }
    }

    @GetMapping("/dojo/custom-scenarios")
    @Operation(summary = "获取自定义剧本列表", description = "获取当前用户创建的自定义剧本")
    public ResultBean getCustomScenarios(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null || userId <= 0L) {
            return ResultBean.success(Map.of("list", List.of()), "获取自定义剧本成功");
        }

        try {
            return ResultBean.success(
                    Map.of("list", customDojoConfig.getCustomScenarioViews(userId)),
                    "获取自定义剧本成功"
            );
        } catch (Exception e) {
            log.error("Get custom scenarios failed: {}", e.getMessage(), e);
            return ResultBean.error("获取自定义剧本失败: " + e.getMessage());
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
            jakarta.servlet.http.HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 1. 从拦截器中获取用户ID
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResultBean.error("未登录或token无效");
        }

        // 2. 计算offset
        int offset = (page - 1) * size;

        // 3. 查询数据
        List<AnalysisHistory> list = analysisHistoryMapper.selectByUserId(userId, offset, size);
        int total = analysisHistoryMapper.countByUserId(userId);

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
            jakarta.servlet.http.HttpServletRequest httpRequest,
            @Parameter(description = "分析历史数据", required = true)
            @RequestBody Map<String, String> request) {

        // 1. 从拦截器获取用户ID
        Long userId = (Long) httpRequest.getAttribute("userId");
        if (userId == null || userId == 0L) {
            log.warn("Save history failed: invalid token or guest user");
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
            history.setUserId(userId);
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

            log.info("Save history success: userId={}, historyId={}", userId, history.getId());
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
            jakarta.servlet.http.HttpServletRequest httpRequest,
            @Parameter(description = "对话历史数据", required = true)
            @RequestBody Map<String, Object> request) {

        // 1. 验证拦截器里的用户ID
        Long userId = (Long) httpRequest.getAttribute("userId");
        if (userId == null || userId == 0L) {
            log.warn("Save dojo history failed: invalid token or guest user");
            return ResultBean.error("401", "未登录或token无效");
        }

        try {
            // 2. 创建DojoConversation对象
            DojoConversation conversation = new DojoConversation();
            conversation.setUserId(userId);
            conversation.setSessionId((String) request.get("sessionId"));
            conversation.setCharacterId((String) request.get("characterId"));
            conversation.setCustomCharacterId((String) request.get("customCharacterId"));
            conversation.setScenarioId((String) request.get("scenarioId"));
            conversation.setMessages((String) request.get("messages"));
            conversation.setFeedbackScore((Integer) request.get("feedbackScore"));
            conversation.setFeedbackAnalysis((String) request.get("feedbackAnalysis"));
            conversation.setFeedbackSuggestion((String) request.get("feedbackSuggestion"));

            // 3. 保存到数据库
            dojoConversationMapper.insert(conversation);

            log.info("Save dojo history success: userId={}, conversationId={}", userId, conversation.getId());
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
            jakarta.servlet.http.HttpServletRequest request,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        // 1. 取出用户ID
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResultBean.error("未登录或token无效");
        }

        // 2. 计算offset
        int offset = (page - 1) * size;

        // 3. 查询数据
        List<DojoConversation> list = dojoConversationMapper.selectByUserId(userId, offset, size);
        int total = dojoConversationMapper.countByUserId(userId);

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
            jakarta.servlet.http.HttpServletRequest request) {

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResultBean.error("未登录或token无效");
        }

        try {
            int analysisCount = analysisHistoryMapper.countByUserId(userId);
            int dojoCount = dojoConversationMapper.countByUserId(userId);
            List<AnalysisHistory> histories = analysisHistoryMapper.selectAllByUserId(userId);
            int flagCount = calculateFlagCount(histories);
            double wisdomScore = Math.min(10.0, Math.round((analysisCount * 0.05 + dojoCount * 0.1) * 10.0) / 10.0);

            Map<String, Object> stats = new HashMap<>();
            stats.put("analysisCount", analysisCount);
            stats.put("dojoCount", dojoCount);
            stats.put("flagCount", flagCount);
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
            jakarta.servlet.http.HttpServletRequest request,
            @RequestParam(defaultValue = "30") int days) {

        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResultBean.error("未登录或token无效");
        }

        try {
            List<Map<String, Object>> trends = analysisHistoryMapper.countByDays(userId, days);
            Map<String, Object> data = new HashMap<>();
            data.put("trends", trends);
            data.put("days", days);
            return ResultBean.success(data);
        } catch (Exception e) {
            log.error("Get dashboard trends failed: {}", e.getMessage(), e);
            return ResultBean.error("获取趋势数据失败: " + e.getMessage());
        }
    }

    @GetMapping("/dashboard/keywords")
    @Operation(summary = "关键词云", description = "根据用户历史分析记录生成高频关键词")
    public ResultBean getDashboardKeywords(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResultBean.error("未登录或token无效");
        }

        try {
            List<AnalysisHistory> histories = analysisHistoryMapper.selectAllByUserId(userId);
            Map<String, Object> data = new HashMap<>();
            data.put("keywords", buildKeywordCloud(histories));
            return ResultBean.success(data);
        } catch (Exception e) {
            log.error("Get dashboard keywords failed: {}", e.getMessage(), e);
            return ResultBean.error("获取关键词云失败: " + e.getMessage());
        }
    }

    @GetMapping("/dashboard/patterns")
    @Operation(summary = "模式分布", description = "根据用户历史分析记录生成识别模式分布")
    public ResultBean getDashboardPatterns(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResultBean.error("未登录或token无效");
        }

        try {
            List<AnalysisHistory> histories = analysisHistoryMapper.selectAllByUserId(userId);
            Map<String, Object> data = new HashMap<>();
            data.put("patterns", buildPatternDistribution(histories));
            return ResultBean.success(data);
        } catch (Exception e) {
            log.error("Get dashboard patterns failed: {}", e.getMessage(), e);
            return ResultBean.error("获取模式分布失败: " + e.getMessage());
        }
    }

    @GetMapping("/dashboard/radar")
    @Operation(summary = "雷达图", description = "根据用户历史分析记录和演练数据生成能力雷达图")
    public ResultBean getDashboardRadar(jakarta.servlet.http.HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null) {
            return ResultBean.error("未登录或token无效");
        }

        try {
            List<AnalysisHistory> histories = analysisHistoryMapper.selectAllByUserId(userId);
            List<DojoConversation> conversations = dojoConversationMapper.selectAllByUserId(userId);

            Map<String, Object> data = new HashMap<>();
            data.put("radar", buildRadarData(histories, conversations));
            return ResultBean.success(data);
        } catch (Exception e) {
            log.error("Get dashboard radar failed: {}", e.getMessage(), e);
            return ResultBean.error("获取雷达图数据失败: " + e.getMessage());
        }
    }

    private List<Map<String, Object>> buildKeywordCloud(List<AnalysisHistory> histories) {
        if (histories == null || histories.isEmpty()) {
            return DEFAULT_KEYWORDS;
        }

        Map<String, Integer> keywordCounts = new HashMap<>();
        for (AnalysisHistory history : histories) {
            addKeyword(keywordCounts, history.getRelationship(), 3);

            for (Map<String, Object> flag : readMapList(history.getFlags())) {
                addKeyword(keywordCounts, stringValue(flag.get("type")), 5);
                addKeyword(keywordCounts, stringValue(flag.get("label")), 4);
                for (String term : extractTermsFromText(stringValue(flag.get("description")))) {
                    addKeyword(keywordCounts, term, 1);
                }
            }

            for (Map<String, Object> emotion : readMapList(history.getEmotions())) {
                addKeyword(keywordCounts, stringValue(emotion.get("label")), 3);
            }

            for (String term : extractTermsFromText(history.getAnalysisSummary())) {
                addKeyword(keywordCounts, term, 1);
            }

            for (String term : extractTermsFromText(history.getPowerBalance())) {
                addKeyword(keywordCounts, term, 2);
            }
        }

        List<Map<String, Object>> result = keywordCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry::getKey))
                .limit(14)
                .map(entry -> createKeywordItem(entry.getKey(), entry.getValue()))
                .toList();

        return result.isEmpty() ? DEFAULT_KEYWORDS : result;
    }

    private int calculateFlagCount(List<AnalysisHistory> histories) {
        if (histories == null || histories.isEmpty()) {
            return 0;
        }

        int total = 0;
        for (AnalysisHistory history : histories) {
            total += readMapList(history.getFlags()).size();
        }
        return total;
    }

    private List<Map<String, Object>> buildPatternDistribution(List<AnalysisHistory> histories) {
        if (histories == null || histories.isEmpty()) {
            return DEFAULT_PATTERNS;
        }

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (String patternName : PATTERN_RULES.keySet()) {
            counts.put(patternName, 0);
        }

        for (AnalysisHistory history : histories) {
            String signalText = buildSignalText(history);
            for (Map.Entry<String, List<String>> entry : PATTERN_RULES.entrySet()) {
                if (containsAny(signalText, entry.getValue())) {
                    counts.put(entry.getKey(), counts.get(entry.getKey()) + 1);
                }
            }
        }

        int total = counts.values().stream().mapToInt(Integer::intValue).sum();
        if (total <= 0) {
            return DEFAULT_PATTERNS;
        }

        List<Map<String, Object>> patterns = new ArrayList<>();
        int accumulated = 0;
        int index = 0;

        for (Map.Entry<String, Integer> entry : counts.entrySet()) {
            int percentage = index == counts.size() - 1
                    ? Math.max(0, 100 - accumulated)
                    : (int) Math.round(entry.getValue() * 100.0 / total);
            accumulated += percentage;
            patterns.add(createPatternItem(entry.getKey(), percentage));
            index++;
        }

        return patterns;
    }

    private List<Map<String, Object>> buildRadarData(List<AnalysisHistory> histories, List<DojoConversation> conversations) {
        if ((histories == null || histories.isEmpty()) && (conversations == null || conversations.isEmpty())) {
            return DEFAULT_RADAR;
        }

        int analysisCount = histories == null ? 0 : histories.size();
        int dojoCount = conversations == null ? 0 : conversations.size();
        int flagCount = calculateFlagCount(histories);
        int uniqueKeywords = buildKeywordCloud(histories).size();
        int boundaryHits = countSignals(histories, PATTERN_RULES.get("边界设立"));
        int empathyHits = countSignals(histories, PATTERN_RULES.get("共情响应"));
        int stabilityHits = countSignals(histories, Arrays.asList("平衡", "稳定", "清晰", "冷静", "理性", "修复"));
        double avgFeedbackScore = calculateAverageFeedbackScore(conversations);

        List<Map<String, Object>> radar = new ArrayList<>();
        radar.add(createRadarItem("风险识别", clampScore(28 + analysisCount * 6 + flagCount * 10)));
        radar.add(createRadarItem("边界感", clampScore(24 + boundaryHits * 16 + dojoCount * 4)));
        radar.add(createRadarItem("共情力", clampScore(30 + empathyHits * 14 + (int) Math.round(avgFeedbackScore * 4))));
        radar.add(createRadarItem("洞察力", clampScore(32 + analysisCount * 7 + uniqueKeywords * 2)));
        radar.add(createRadarItem("稳定度", clampScore(26 + stabilityHits * 14 + dojoCount * 3 + (int) Math.round(avgFeedbackScore * 4))));
        return radar;
    }

    private double calculateAverageFeedbackScore(List<DojoConversation> conversations) {
        if (conversations == null || conversations.isEmpty()) {
            return 6.5;
        }

        int total = 0;
        int count = 0;
        for (DojoConversation conversation : conversations) {
            if (conversation.getFeedbackScore() != null) {
                total += conversation.getFeedbackScore();
                count++;
            }
        }
        return count == 0 ? 6.5 : total * 1.0 / count;
    }

    private int countSignals(List<AnalysisHistory> histories, List<String> keywords) {
        if (histories == null || histories.isEmpty() || keywords == null || keywords.isEmpty()) {
            return 0;
        }

        int count = 0;
        for (AnalysisHistory history : histories) {
            if (containsAny(buildSignalText(history), keywords)) {
                count++;
            }
        }
        return count;
    }

    private String buildSignalText(AnalysisHistory history) {
        StringBuilder builder = new StringBuilder();
        appendText(builder, history.getRelationship());
        appendText(builder, history.getAnalysisSummary());
        appendText(builder, history.getPowerBalance());
        appendText(builder, history.getStrategies());

        for (Map<String, Object> flag : readMapList(history.getFlags())) {
            appendText(builder, stringValue(flag.get("type")));
            appendText(builder, stringValue(flag.get("label")));
            appendText(builder, stringValue(flag.get("description")));
        }

        for (Map<String, Object> emotion : readMapList(history.getEmotions())) {
            appendText(builder, stringValue(emotion.get("label")));
        }

        return builder.toString();
    }

    private void appendText(StringBuilder builder, String text) {
        if (text != null && !text.isBlank()) {
            builder.append(text).append(' ');
        }
    }

    private boolean containsAny(String text, List<String> keywords) {
        if (text == null || text.isBlank() || keywords == null || keywords.isEmpty()) {
            return false;
        }

        String lowerText = text.toLowerCase();
        for (String keyword : keywords) {
            if (keyword != null && !keyword.isBlank() && lowerText.contains(keyword.toLowerCase())) {
                return true;
            }
        }
        return false;
    }

    private List<String> extractTermsFromText(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }

        LinkedHashSet<String> terms = new LinkedHashSet<>();
        Matcher englishMatcher = ENGLISH_WORD_PATTERN.matcher(text);
        while (englishMatcher.find()) {
            String term = englishMatcher.group().toLowerCase();
            if (!STOP_WORDS.contains(term)) {
                terms.add(term);
            }
        }

        Matcher chineseMatcher = CHINESE_SEGMENT_PATTERN.matcher(text);
        while (chineseMatcher.find()) {
            String segment = chineseMatcher.group();
            if (segment.length() <= 4) {
                if (isMeaningfulTerm(segment)) {
                    terms.add(segment);
                }
                continue;
            }

            for (int size = 2; size <= 4; size++) {
                for (int i = 0; i <= segment.length() - size; i++) {
                    String candidate = segment.substring(i, i + size);
                    if (isMeaningfulTerm(candidate)) {
                        terms.add(candidate);
                    }
                }
            }
        }

        return new ArrayList<>(terms).subList(0, Math.min(terms.size(), 8));
    }

    private boolean isMeaningfulTerm(String term) {
        if (term == null || term.isBlank()) {
            return false;
        }
        if (term.length() < 2 || term.length() > 8) {
            return false;
        }
        return !STOP_WORDS.contains(term);
    }

    private void addKeyword(Map<String, Integer> keywordCounts, String rawWord, int weight) {
        if (rawWord == null) {
            return;
        }

        String word = rawWord.trim();
        if (!isMeaningfulTerm(word) || weight <= 0) {
            return;
        }
        keywordCounts.merge(word, weight, Integer::sum);
    }

    private List<Map<String, Object>> readMapList(String json) {
        if (json == null || json.isBlank()) {
            return List.of();
        }

        try {
            return objectMapper.readValue(json, new TypeReference<List<Map<String, Object>>>() {
            });
        } catch (Exception e) {
            log.debug("Read json list failed: {}", e.getMessage());
            return List.of();
        }
    }

    private String stringValue(Object value) {
        return value == null ? "" : String.valueOf(value);
    }

    private int clampScore(int value) {
        return Math.max(18, Math.min(96, value));
    }

    private static Map<String, List<String>> createPatternRules() {
        Map<String, List<String>> rules = new LinkedHashMap<>();
        rules.put("煤气灯识别", List.of("煤气灯", "gaslight", "扭曲事实", "否定感受", "操控认知"));
        rules.put("情感勒索", List.of("情感勒索", "道德绑架", "内疚", "威胁", "亏欠", "勒索"));
        rules.put("共情响应", List.of("共情", "理解", "支持", "接纳", "尊重", "温和"));
        rules.put("边界设立", List.of("边界", "界限", "拒绝", "原则", "坚定", "firm"));
        return rules;
    }

    private String safeTrim(String value) {
        return value == null ? "" : value.trim();
    }

    private static Map<String, Object> createKeywordItem(String word, int count) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("word", word);
        item.put("count", count);
        return item;
    }

    private static Map<String, Object> createPatternItem(String name, int percentage) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("name", name);
        item.put("percentage", percentage);
        return item;
    }

    private static Map<String, Object> createRadarItem(String label, int value) {
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("label", label);
        item.put("value", value);
        return item;
    }
}
