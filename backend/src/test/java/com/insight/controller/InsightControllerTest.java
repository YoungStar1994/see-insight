package com.insight.controller;

import com.insight.common.ResultBean;
import com.insight.config.CustomDojoConfig;
import com.insight.config.DojoConfig;
import com.insight.service.AIService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * InsightController 单元测试
 */
@ExtendWith(MockitoExtension.class)
class InsightControllerTest {

    @Mock
    private AIService aiService;

    @Mock
    private DojoConfig dojoConfig;

    @Mock
    private CustomDojoConfig customDojoConfig;

    @Mock
    private com.insight.mapper.UserMapper userMapper;

    @Mock
    private com.insight.mapper.AnalysisHistoryMapper analysisHistoryMapper;

    @Mock
    private com.insight.mapper.DojoConversationMapper dojoConversationMapper;

    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private InsightController insightController;

    private DojoConfig.Character mockCharacter;
    private DojoConfig.Scenario mockScenario;

    @BeforeEach
    void setUp() {
        mockCharacter = new DojoConfig.Character(
                "controller",
                "控制型人格 (The Controller)",
                "极度自信、喜欢指手画脚",
                List.of("强势", "贬低"),
                "你怎么现在才来？"
        );

        mockScenario = new DojoConfig.Scenario(
                "refuse_loan",
                "拒绝借钱",
                "你的老同学找你借5万块钱",
                "Hard",
                "controller",
                "老同学，借我5万"
        );
    }

    @Test
    @DisplayName("analyze - 正常分析请求应返回成功")
    void analyze_ValidRequest_ReturnsSuccess() throws Exception {
        // Arrange
        Map<String, String> request = new HashMap<>();
        request.put("content", "今天你怎么又迟到了？");
        request.put("relationship", "情侣关系");

        Map<String, Object> parsedResult = Map.of("atmosphere", "cloudy");

        when(aiService.analyzeText(anyString(), anyString())).thenReturn(parsedResult);

        // Act
        ResultBean result = insightController.analyze(request);

        // Assert
        assertEquals("200", result.getCode());
        assertEquals("分析完成", result.getMessage());
        assertNotNull(result.getData());

        verify(aiService).analyzeText(eq("今天你怎么又迟到了？"), eq("情侣关系"));
    }

    @Test
    @DisplayName("analyze - 空内容应返回 400 错误")
    void analyze_EmptyContent_ReturnsBadRequest() {
        // Arrange
        Map<String, String> request = new HashMap<>();
        request.put("content", "");

        // Act
        ResultBean result = insightController.analyze(request);

        // Assert
        assertEquals("400", result.getCode());
        assertEquals("内容不能为空", result.getMessage());
        assertNull(result.getData());

        verifyNoInteractions(aiService);
    }

    @Test
    @DisplayName("analyze - 内容超长应返回 400 错误")
    void analyze_ContentTooLong_ReturnsBadRequest() {
        // Arrange
        Map<String, String> request = new HashMap<>();
        request.put("content", "a".repeat(10001));

        // Act
        ResultBean result = insightController.analyze(request);

        // Assert
        assertEquals("400", result.getCode());
        assertTrue(result.getMessage().contains("10000"));
    }

    @Test
    @DisplayName("dojoChat - 正常对话请求应返回成功")
    void dojoChat_ValidRequest_ReturnsSuccess() {
        // Arrange
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(1L);

        Map<String, Object> request = new HashMap<>();
        request.put("messages", List.of(Map.of("role", "user", "content", "你好")));
        request.put("characterId", "controller");

        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("choices", List.of(Map.of(
                "message", Map.of("content", "{\"reply\":\"哼\",\"feedback\":{\"score\":50}}")
        )));

        Map<String, Object> parsedResult = Map.of(
                "reply", "哼",
                "feedback", Map.of("score", 50)
        );

        when(dojoConfig.getDefaultCharacter()).thenReturn(mockCharacter);
        when(dojoConfig.getCharacter("controller")).thenReturn(mockCharacter);
        when(aiService.chatCompletion(anyList(), anyDouble(), anyInt(), anyBoolean()))
                .thenReturn(mockResponse);
        when(aiService.parseResponse(mockResponse)).thenReturn(parsedResult);
        when(aiService.getReasoningDetails(mockResponse)).thenReturn(null);

        // Act
        ResultBean result = insightController.dojoChat(mockRequest, request);

        // Assert
        assertEquals("200", result.getCode());
        assertEquals("对话完成", result.getMessage());
        assertNotNull(result.getData());
    }

    @Test
    @DisplayName("dojoChat - 空消息列表应返回 400 错误")
    void dojoChat_EmptyMessages_ReturnsBadRequest() {
        // Arrange
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        Map<String, Object> request = new HashMap<>();
        request.put("messages", List.of());

        // Act
        ResultBean result = insightController.dojoChat(mockRequest, request);

        // Assert
        assertEquals("400", result.getCode());
        assertEquals("消息列表不能为空", result.getMessage());
    }

    @Test
    @DisplayName("dojoChat - 使用场景ID应正确加载场景")
    void dojoChat_WithScenarioId_LoadsScenario() {
        // Arrange
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(1L);

        Map<String, Object> request = new HashMap<>();
        request.put("messages", List.of(Map.of("role", "user", "content", "好的")));
        request.put("scenarioId", "refuse_loan");

        Map<String, Object> mockResponse = new HashMap<>();
        mockResponse.put("choices", List.of(Map.of(
                "message", Map.of("content", "{\"reply\":\"test\"}")
        )));

        when(dojoConfig.getDefaultCharacter()).thenReturn(mockCharacter);
        when(dojoConfig.getScenario("refuse_loan")).thenReturn(mockScenario);
        when(dojoConfig.getCharacter("controller")).thenReturn(mockCharacter);
        when(aiService.chatCompletion(anyList(), anyDouble(), anyInt(), anyBoolean()))
                .thenReturn(mockResponse);
        when(aiService.parseResponse(mockResponse)).thenReturn(Map.of("reply", "test"));
        when(aiService.getReasoningDetails(mockResponse)).thenReturn(null);

        // Act
        ResultBean result = insightController.dojoChat(mockRequest, request);

        // Assert
        assertEquals("200", result.getCode());
        verify(dojoConfig).getScenario("refuse_loan");
    }

    @Test
    @DisplayName("getDojoConfig - 应返回角色和场景配置")
    void getDojoConfig_ReturnsConfig() {
        // Arrange
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(1L);

        Map<String, DojoConfig.Character> characters = Map.of("controller", mockCharacter);
        Map<String, DojoConfig.Scenario> scenarios = Map.of("refuse_loan", mockScenario);
        Map<String, Object> characterView = Map.of("controller", Map.of("name", "控制型人格 (The Controller)"));
        Map<String, Object> scenarioView = Map.of("refuse_loan", Map.of("name", "拒绝借钱"));

        when(dojoConfig.getCharacters()).thenReturn(characters);
        when(dojoConfig.getScenarios()).thenReturn(scenarios);
        when(customDojoConfig.buildCharactersView(characters, 1L)).thenReturn(characterView);
        when(customDojoConfig.buildScenariosView(scenarios, 1L)).thenReturn(scenarioView);
        when(customDojoConfig.getCustomRoleViews(1L)).thenReturn(List.of());
        when(customDojoConfig.getCustomScenarioViews(1L)).thenReturn(List.of());

        // Act
        ResultBean result = insightController.getDojoConfig(mockRequest);

        // Assert
        assertEquals("200", result.getCode());
        assertEquals("获取配置成功", result.getMessage());

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) result.getData();
        assertNotNull(data.get("characters"));
        assertNotNull(data.get("scenarios"));
        assertNotNull(data.get("customRoles"));
        assertNotNull(data.get("customScenarios"));
    }

    @Test
    @DisplayName("saveCustomRole - 正常请求应返回成功")
    void saveCustomRole_ValidRequest_ReturnsSuccess() {
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(1L);

        Map<String, String> req = new HashMap<>();
        req.put("name", "边界压迫者");
        req.put("description", "总喜欢逼问你的底线");
        req.put("behaviorStyle", "控制型");
        req.put("difficulty", "困难");

        com.insight.entity.CustomDojoRole role = new com.insight.entity.CustomDojoRole();
        role.setId("custom-role-1");
        role.setName("边界压迫者");
        role.setDescription("总喜欢逼问你的底线");
        role.setBehaviorStyle("控制型");
        role.setDifficulty("困难");
        role.setOpening("先按我的规则来。");

        when(customDojoConfig.saveCustomRole(1L, "边界压迫者", "总喜欢逼问你的底线", "控制型", "困难"))
                .thenReturn(role);
        when(customDojoConfig.toRoleView(role)).thenReturn(Map.of("id", "custom-role-1", "name", "边界压迫者"));

        ResultBean result = insightController.saveCustomRole(mockRequest, req);
        assertEquals("200", result.getCode());
    }

    @Test
    @DisplayName("saveCustomScenario - 正常请求应返回成功")
    void saveCustomScenario_ValidRequest_ReturnsSuccess() {
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(1L);

        Map<String, String> req = new HashMap<>();
        req.put("name", "绩效谈判");
        req.put("description", "你需要争取合理资源");
        req.put("objective", "拿到明确支持");
        req.put("possibleReactions", "对方会反复压价并转移话题");

        com.insight.entity.CustomDojoScenario scenario = new com.insight.entity.CustomDojoScenario();
        scenario.setId("custom-scenario-1");
        scenario.setName("绩效谈判");
        scenario.setDescription("你需要争取合理资源");
        scenario.setObjective("拿到明确支持");
        scenario.setPossibleReactions("对方会反复压价并转移话题");
        scenario.setOpening("对方会反复压价并转移话题");

        when(customDojoConfig.saveCustomScenario(1L, "绩效谈判", "你需要争取合理资源", "拿到明确支持", "对方会反复压价并转移话题"))
                .thenReturn(scenario);
        when(customDojoConfig.toScenarioView(scenario)).thenReturn(Map.of("id", "custom-scenario-1", "name", "绩效谈判"));

        ResultBean result = insightController.saveCustomScenario(mockRequest, req);
        assertEquals("200", result.getCode());
    }

    @Test
    @DisplayName("healthCheck - 应返回健康状态")
    void healthCheck_ReturnsHealthStatus() {
        // Act
        ResultBean result = insightController.healthCheck();

        // Assert
        assertEquals("200", result.getCode());

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) result.getData();
        assertEquals("ok", data.get("status"));
        assertEquals("insight-java", data.get("service"));
        assertNotNull(data.get("time"));
    }

    @Test
    @DisplayName("saveAnalysisHistory - 无效 token 应返回 401")
    void saveAnalysisHistory_InvalidToken_ReturnsUnauthorized() {
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(null);
        ResultBean result = insightController.saveHistory(mockRequest, new HashMap<>());
        assertEquals("401", result.getCode());
    }

    @Test
    @DisplayName("saveAnalysisHistory - 正常请求应返回成功")
    void saveAnalysisHistory_ValidRequest_ReturnsSuccess() {
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(1L);
        
        Map<String, String> req = new HashMap<>();
        req.put("conversationText", "test");
        when(analysisHistoryMapper.insert(any())).thenAnswer(invocation -> {
            com.insight.entity.AnalysisHistory arg = invocation.getArgument(0);
            arg.setId(100L);
            return 1;
        });

        ResultBean result = insightController.saveHistory(mockRequest, req);
        assertEquals("200", result.getCode());
        assertNotNull(result.getData());
    }

    @Test
    @DisplayName("getHistoryList - 正常请求应返回分页数据")
    void getHistoryList_ValidRequest_ReturnsSuccess() {
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(1L);
        
        when(analysisHistoryMapper.selectByUserId(eq(1L), anyInt(), anyInt())).thenReturn(new ArrayList<>());
        when(analysisHistoryMapper.countByUserId(eq(1L))).thenReturn(0);

        ResultBean result = insightController.getHistoryList(mockRequest, 1, 10);
        assertEquals("200", result.getCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) result.getData();
        assertNotNull(data.get("list"));
        assertEquals(0, data.get("total"));
    }

    @Test
    @DisplayName("saveDojoHistory - 正常请求应返回成功")
    void saveDojoHistory_ValidRequest_ReturnsSuccess() {
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(1L);
        
        Map<String, Object> req = new HashMap<>();
        req.put("sessionId", "session-123");
        when(dojoConversationMapper.insert(any())).thenAnswer(invocation -> {
            com.insight.entity.DojoConversation arg = invocation.getArgument(0);
            arg.setId(200L);
            return 1;
        });

        ResultBean result = insightController.saveDojoHistory(mockRequest, req);
        assertEquals("200", result.getCode());
        assertNotNull(result.getData());
    }

    @Test
    @DisplayName("getDojoHistoryList - 正常请求应返回数据")
    void getDojoHistoryList_ValidRequest_ReturnsSuccess() {
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(1L);
        
        when(dojoConversationMapper.selectByUserId(eq(1L), anyInt(), anyInt())).thenReturn(new ArrayList<>());
        when(dojoConversationMapper.countByUserId(eq(1L))).thenReturn(0);

        ResultBean result = insightController.getDojoHistoryList(mockRequest, 1, 10);
        assertEquals("200", result.getCode());
    }

    @Test
    @DisplayName("getDashboardStats - 正常请求应返回统计数据")
    void getDashboardStats_ValidRequest_ReturnsSuccess() {
        jakarta.servlet.http.HttpServletRequest mockRequest = mock(jakarta.servlet.http.HttpServletRequest.class);
        when(mockRequest.getAttribute("userId")).thenReturn(1L);
        
        when(analysisHistoryMapper.countByUserId(1L)).thenReturn(10);
        when(dojoConversationMapper.countByUserId(1L)).thenReturn(5);

        ResultBean result = insightController.getDashboardStats(mockRequest);
        assertEquals("200", result.getCode());
        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) result.getData();
        assertEquals(10, data.get("analysisCount"));
        assertEquals(5, data.get("dojoCount"));
        assertEquals(1.0, data.get("wisdomScore"));
    }
}
