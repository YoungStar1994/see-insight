package com.insight.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.insight.service.impl.AIServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.MockitoAnnotations;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class AIServiceImplTest {

    @InjectMocks
    private AIServiceImpl aiService;

    @Mock
    private RestClient openrouterRestClient;

    @Mock
    private RestClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    private RestClient.RequestBodySpec requestBodySpec;

    @Mock
    private RestClient.ResponseSpec responseSpec;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        ReflectionTestUtils.setField(aiService, "openrouterRestClient", openrouterRestClient);
        ReflectionTestUtils.setField(aiService, "openrouterApiKey", "fake-openrouter-key");
        ReflectionTestUtils.setField(aiService, "openrouterApiUrl", "https://openrouter.ai/api/v1");
        ReflectionTestUtils.setField(aiService, "openrouterModel", "deepseek/deepseek-chat");
        ReflectionTestUtils.setField(aiService, "deepseekApiKey", "fake-deepseek-key");
        ReflectionTestUtils.setField(aiService, "deepseekApiUrl", "https://api.deepseek.com");

        // 配置默认的流式 RestClient 打桩
        lenient().when(requestBodyUriSpec.uri(anyString())).thenReturn(requestBodySpec);
        lenient().doReturn(requestBodySpec).when(requestBodySpec).header(anyString(), anyString());
        lenient().doReturn(requestBodySpec).when(requestBodySpec).body(any(Object.class));
        lenient().doReturn(requestBodySpec).when(requestBodySpec).body(any(Map.class));
        lenient().doReturn(requestBodySpec).when(requestBodySpec).body(any(List.class));
        lenient().doReturn(requestBodySpec).when(requestBodySpec).body(any(String.class));
        lenient().doReturn(responseSpec).when(requestBodySpec).retrieve();
        lenient().doReturn(responseSpec).when(responseSpec).onStatus(any(), any());
    }

    private void mockRestClientChain(RestClient client, String responseBody) {
        when(client.post()).thenReturn(requestBodyUriSpec);
        when(responseSpec.body(String.class)).thenReturn(responseBody);
    }

    private Map<String, Object> openRouterResponse(String content) {
        Map<String, Object> response = new HashMap<>();
        Map<String, Object> message = new HashMap<>();
        message.put("content", content);
        Map<String, Object> choice = new HashMap<>();
        choice.put("message", message);
        response.put("choices", List.of(choice));
        return response;
    }

    @Test
    public void testSendDeepSeekRequest_Success() throws Exception {
        String mockResponse = "{\"choices\":[{\"message\":{\"content\":\"Hello from DeepSeek\"}}]}";

        try (MockedStatic<RestClient> restClientMockedStatic = mockStatic(RestClient.class)) {
            RestClient.Builder builder = mock(RestClient.Builder.class);
            restClientMockedStatic.when(RestClient::builder).thenReturn(builder);
            when(builder.baseUrl(anyString())).thenReturn(builder);
            when(builder.defaultHeader(anyString(), anyString())).thenReturn(builder);
            
            RestClient mockDsClient = mock(RestClient.class);
            when(builder.build()).thenReturn(mockDsClient);
            
            mockRestClientChain(mockDsClient, mockResponse);

            String result = aiService.sendDeepSeekRequest("Say Hello");
            assertEquals("Hello from DeepSeek", result);
        }
    }

    @Test
    public void testSendDeepSeekRequest_ErrorResponse() {
        try (MockedStatic<RestClient> restClientMockedStatic = mockStatic(RestClient.class)) {
            RestClient.Builder builder = mock(RestClient.Builder.class);
            restClientMockedStatic.when(RestClient::builder).thenReturn(builder);
            when(builder.baseUrl(anyString())).thenReturn(builder);
            when(builder.defaultHeader(anyString(), anyString())).thenReturn(builder);
            
            RestClient mockDsClient = mock(RestClient.class);
            when(builder.build()).thenReturn(mockDsClient);
            
            when(mockDsClient.post()).thenReturn(requestBodyUriSpec);
            when(responseSpec.onStatus(any(), any())).thenThrow(new RuntimeException("API Call Failed"));

            assertThrows(RuntimeException.class, () -> {
                aiService.sendDeepSeekRequest("Say Hello");
            });
        }
    }

    @Test
    public void testAnalyzeFiles_InvalidArgs() {
        assertThrows(IllegalArgumentException.class, () -> {
            aiService.analyzeFiles(null, null, "Hello", "/tmp");
        });
        assertThrows(IllegalArgumentException.class, () -> {
            aiService.analyzeFiles(null, "uuid-123", "", "/tmp");
        });
    }

    @Test
    public void testAnalyzeFiles_SuccessWithMockFiles() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getOriginalFilename()).thenReturn("screenshot.png");
        when(mockFile.getBytes()).thenReturn("fake-image-bytes".getBytes());
        
        MultipartFile[] files = new MultipartFile[]{mockFile};
        
        String mockResponse = "{\"choices\":[{\"message\":{\"content\":\"Analysis complete\"}}]}";

        try (MockedStatic<RestClient> restClientMockedStatic = mockStatic(RestClient.class)) {
            RestClient.Builder builder = mock(RestClient.Builder.class);
            restClientMockedStatic.when(RestClient::builder).thenReturn(builder);
            when(builder.baseUrl(anyString())).thenReturn(builder);
            when(builder.defaultHeader(anyString(), anyString())).thenReturn(builder);
            
            RestClient mockDsClient = mock(RestClient.class);
            when(builder.build()).thenReturn(mockDsClient);
            
            mockRestClientChain(mockDsClient, mockResponse);

            String result = aiService.analyzeFiles(files, "uuid-123", "Help me decode", "./target/test-uploads");
            assertEquals("Analysis complete", result);
        }
    }

    @Test
    public void testChatCompletion_Success() {
        String mockResponse = "{\"choices\":[{\"message\":{\"content\":\"{\\\"result\\\":\\\"ok\\\"}\"}}]}";
        
        mockRestClientChain(openrouterRestClient, mockResponse);

        List<Map<String, Object>> messages = List.of(Map.of("role", "user", "content", "hi"));
        Map<String, Object> result = aiService.chatCompletion(messages, 0.7, 100, true);
        assertNotNull(result);
        assertTrue(result.containsKey("choices"));
    }

    @Test
    public void testChatCompletion_NoApiKey() {
        ReflectionTestUtils.setField(aiService, "openrouterApiKey", null);
        assertThrows(RuntimeException.class, () -> {
            aiService.chatCompletion(new ArrayList<>(), 0.7, 100, false);
        });
    }

    @Test
    public void testParseResponse_Success() throws Exception {
        Map<String, Object> mockResponse = new HashMap<>();
        List<Map<String, Object>> choices = new ArrayList<>();
        Map<String, Object> choice = new HashMap<>();
        Map<String, Object> message = new HashMap<>();
        message.put("content", "```json\n{\"subtext\":\"friendly\"}\n```");
        choice.put("message", message);
        choices.add(choice);
        mockResponse.put("choices", choices);

        Map<String, Object> result = aiService.parseResponse(mockResponse);
        assertNotNull(result);
        assertEquals("friendly", result.get("subtext"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testParseResponse_NormalizesCompleteDecisionFields() {
        String content = """
                {
                  "analysisSummary": "关系中存在明显试探。",
                  "riskLevel": {"level": "high", "label": "高风险", "reason": "持续越界"},
                  "priorityInsight": {"title": "边界被测试", "summary": "对方在试探你的底线", "whyItMatters": "下一步需要清晰回应"},
                  "evidenceQuotes": [{"quote": "你怎么又不回我", "speaker": "对方", "signal": "控制", "interpretation": "用责备制造压力"}],
                  "confidence": {"score": 0.82, "label": "高", "limits": ["缺少前文"]},
                  "nextReplies": [{"style": "firm", "label": "坚定回应", "text": "我会在方便时回复，但不接受被指责。", "whenToUse": "对方持续施压时", "risk": "可能短暂激化"}],
                  "actionPlan": [{"step": 1, "title": "先稳住节奏", "description": "不要被对方催促牵走节奏"}],
                  "followUpQuestions": ["之前是否有类似情况？"]
                }
                """;

        Map<String, Object> result = aiService.parseResponse(openRouterResponse(content));

        Map<String, Object> riskLevel = (Map<String, Object>) result.get("riskLevel");
        assertEquals("high", riskLevel.get("level"));
        assertEquals("高风险", riskLevel.get("label"));

        List<Map<String, Object>> replies = (List<Map<String, Object>>) result.get("nextReplies");
        assertEquals("firm", replies.get(0).get("style"));
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testParseResponse_FillsMissingDecisionFields() {
        Map<String, Object> result = aiService.parseResponse(openRouterResponse("{\"analysisSummary\":\"旧格式结果\"}"));

        assertEquals("旧格式结果", result.get("analysisSummary"));
        assertTrue(result.containsKey("riskLevel"));
        assertTrue(result.containsKey("priorityInsight"));
        assertTrue(result.containsKey("evidenceQuotes"));
        assertTrue(result.containsKey("confidence"));
        assertTrue(result.containsKey("nextReplies"));
        assertTrue(result.containsKey("actionPlan"));
        assertTrue(result.containsKey("followUpQuestions"));

        Map<String, Object> confidence = (Map<String, Object>) result.get("confidence");
        assertEquals("低", confidence.get("label"));
        assertEquals(0.0, ((Number) confidence.get("score")).doubleValue());
    }

    @Test
    public void testParseResponse_InvalidJsonThrowsReadableError() {
        RuntimeException ex = assertThrows(RuntimeException.class, () -> {
            aiService.parseResponse(openRouterResponse("not json"));
        });

        assertTrue(ex.getMessage().contains("AI 响应解析失败"));
    }

    @Test
    public void testParseResponse_EmptyChoices() {
        Map<String, Object> mockResponse = new HashMap<>();
        assertThrows(RuntimeException.class, () -> {
            aiService.parseResponse(mockResponse);
        });
    }

    @Test
    public void testGetReasoningDetails() {
        Map<String, Object> mockResponse = new HashMap<>();
        List<Map<String, Object>> choices = new ArrayList<>();
        Map<String, Object> choice = new HashMap<>();
        Map<String, Object> message = new HashMap<>();
        Map<String, Object> reasoning = Map.of("thinking", "deeply");
        message.put("reasoning_details", reasoning);
        choice.put("message", message);
        choices.add(choice);
        mockResponse.put("choices", choices);

        Map<String, Object> result = aiService.getReasoningDetails(mockResponse);
        assertNotNull(result);
        assertEquals("deeply", result.get("thinking"));

        // No choices test
        assertNull(aiService.getReasoningDetails(new HashMap<>()));
    }

    @Test
    public void testAnalyzeImage_Success() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getBytes()).thenReturn("fake-image".getBytes());
        when(mockFile.getContentType()).thenReturn("image/png");

        String mockOcrResponse = "{\"choices\":[{\"message\":{\"content\":\"OCR Text Content\"}}]}";
        String mockAnalyzeResponse = "{\"choices\":[{\"message\":{\"content\":\"{\\\"strategies\\\":[\\\"be kind\\\"]}\"}}]}";

        when(openrouterRestClient.post()).thenReturn(requestBodyUriSpec);
        // 第一次调用返回 OCR 识别文本，第二次调用返回分析结果 JSON
        when(responseSpec.body(String.class))
                .thenReturn(mockOcrResponse)
                .thenReturn(mockAnalyzeResponse);

        Map<String, Object> result = aiService.analyzeImage(mockFile, "friend");
        assertNotNull(result);
        assertEquals("OCR Text Content", result.get("extractedContent"));
        assertNotNull(result.get("strategies"));
    }

    @Test
    public void testAnalyzeAudio_Success() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getBytes()).thenReturn("fake-audio".getBytes());
        when(mockFile.getContentType()).thenReturn("audio/wav");

        String mockAsrResponse = "{\"choices\":[{\"message\":{\"content\":\"ASR Audio Content\"}}]}";
        String mockAnalyzeResponse = "{\"choices\":[{\"message\":{\"content\":\"{\\\"emotions\\\":[\\\"happy\\\"]}\"}}]}";

        when(openrouterRestClient.post()).thenReturn(requestBodyUriSpec);
        // ASR + Analyze
        when(responseSpec.body(String.class))
                .thenReturn(mockAsrResponse)
                .thenReturn(mockAnalyzeResponse);

        Map<String, Object> result = aiService.analyzeAudio(mockFile, "spouse");
        assertNotNull(result);
        assertEquals("ASR Audio Content", result.get("extractedContent"));
        assertNotNull(result.get("emotions"));
    }

    @Test
    public void testExtractTextFromImage_EmptyFile() {
        assertThrows(IllegalArgumentException.class, () -> {
            aiService.extractTextFromImage(null);
        });
    }

    @Test
    public void testExtractTextFromAudio_EmptyFile() {
        assertThrows(IllegalArgumentException.class, () -> {
            aiService.extractTextFromAudio(null);
        });
    }

    @Test
    public void testInit() {
        ReflectionTestUtils.setField(aiService, "openrouterApiKey", "");
        aiService.init();
        assertNotNull(ReflectionTestUtils.getField(aiService, "openrouterRestClient"));
    }

    @Test
    public void testInit_NullKey() {
        ReflectionTestUtils.setField(aiService, "openrouterApiKey", null);
        aiService.init();
        assertNotNull(ReflectionTestUtils.getField(aiService, "openrouterRestClient"));
    }

    @Test
    public void testExtractTextFromImage_Errors() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> {
            aiService.extractTextFromImage(mockFile);
        });

        MultipartFile validMockFile = mock(MultipartFile.class);
        when(validMockFile.isEmpty()).thenReturn(false);
        when(validMockFile.getBytes()).thenReturn("fake-bytes".getBytes());
        when(validMockFile.getContentType()).thenReturn("image/png");

        Map<String, Object> emptyChoicesResponse = Map.of("choices", List.of());
        mockRestClientChain(openrouterRestClient, objectMapper.writeValueAsString(emptyChoicesResponse));

        assertThrows(RuntimeException.class, () -> {
            aiService.extractTextFromImage(validMockFile);
        });
    }

    @Test
    public void testExtractTextFromAudio_Errors() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(true);
        assertThrows(IllegalArgumentException.class, () -> {
            aiService.extractTextFromAudio(mockFile);
        });

        MultipartFile validMockFile = mock(MultipartFile.class);
        when(validMockFile.isEmpty()).thenReturn(false);
        when(validMockFile.getBytes()).thenReturn("fake-bytes".getBytes());
        when(validMockFile.getContentType()).thenReturn("audio/wav");

        Map<String, Object> emptyChoicesResponse = Map.of("choices", List.of());
        mockRestClientChain(openrouterRestClient, objectMapper.writeValueAsString(emptyChoicesResponse));

        assertThrows(RuntimeException.class, () -> {
            aiService.extractTextFromAudio(validMockFile);
        });

        when(validMockFile.getContentType()).thenReturn("audiowav");
        assertThrows(RuntimeException.class, () -> {
            aiService.extractTextFromAudio(validMockFile);
        });
    }

    @Test
    public void testAnalyzeFiles_Errors() throws Exception {
        MultipartFile mockFile = mock(MultipartFile.class);
        when(mockFile.isEmpty()).thenReturn(false);
        when(mockFile.getOriginalFilename()).thenReturn("doc.txt");

        MultipartFile[] files = new MultipartFile[]{mockFile};
        assertThrows(IllegalArgumentException.class, () -> {
            aiService.analyzeFiles(files, "uuid", "msg", "/tmp");
        });

        MultipartFile emptyFile = mock(MultipartFile.class);
        when(emptyFile.isEmpty()).thenReturn(true);
        MultipartFile[] filesWithEmpty = new MultipartFile[]{emptyFile};

        String mockResponse = "{\"choices\":[{\"message\":{\"content\":\"Analysis complete\"}}]}";
        try (MockedStatic<RestClient> restClientMockedStatic = mockStatic(RestClient.class)) {
            RestClient.Builder builder = mock(RestClient.Builder.class);
            restClientMockedStatic.when(RestClient::builder).thenReturn(builder);
            when(builder.baseUrl(anyString())).thenReturn(builder);
            when(builder.defaultHeader(anyString(), anyString())).thenReturn(builder);
            RestClient mockDsClient = mock(RestClient.class);
            when(builder.build()).thenReturn(mockDsClient);
            mockRestClientChain(mockDsClient, mockResponse);

            String result = aiService.analyzeFiles(filesWithEmpty, "uuid", "msg", "/tmp");
            assertEquals("Analysis complete", result);
        }
    }

    @Test
    public void testChatCompletion_CornerCases() {
        String mockResponse = "{\"choices\":[{\"message\":{\"content\":\"{\\\"result\\\":\\\"ok\\\"}\"}}]}";
        mockRestClientChain(openrouterRestClient, mockResponse);

        List<Map<String, Object>> messages = List.of(Map.of("role", "user", "content", "hi"));
        Map<String, Object> result = aiService.chatCompletion(messages, null, null, null);
        assertNotNull(result);

        Map<String, Object> resultReasoning = aiService.chatCompletion(messages, null, null, true);
        assertNotNull(resultReasoning);
    }

    @Test
    public void testParseResponse_Errors() {
        Map<String, Object> responseWithNullContent = Map.of(
            "choices", List.of(Map.of("message", new HashMap<String, Object>() {{ put("content", null); }}))
        );
        assertThrows(RuntimeException.class, () -> {
            aiService.parseResponse(responseWithNullContent);
        });

        Map<String, Object> resp1 = Map.of("choices", List.of(Map.of("message", Map.of("content", "```json\n{\"a\":1}\n```"))));
        assertEquals(1, aiService.parseResponse(resp1).get("a"));

        Map<String, Object> resp2 = Map.of("choices", List.of(Map.of("message", Map.of("content", "```\n{\"b\":2}\n```"))));
        assertEquals(2, aiService.parseResponse(resp2).get("b"));
    }

    @Test
    public void testGetReasoningDetails_Errors() {
        Map<String, Object> responseWithoutReasoning = Map.of(
            "choices", List.of(Map.of("message", Map.of("content", "hello")))
        );
        assertNull(aiService.getReasoningDetails(responseWithoutReasoning));
    }
}
