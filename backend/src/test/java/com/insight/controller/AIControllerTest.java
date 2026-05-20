package com.insight.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.insight.common.ResultBean;
import com.insight.service.AIService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class AIControllerTest {

    private MockMvc mockMvc;

    @InjectMocks
    private AIController aiController;

    @Mock
    private AIService aiService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(aiController).build();
        ReflectionTestUtils.setField(aiController, "uploadPath", "./target/test-uploads");
    }

    @Test
    public void testDeepseek_Success() throws Exception {
        Map<String, String> request = new HashMap<>();
        request.put("userMessage", "Hello, DeepSeek!");

        when(aiService.sendDeepSeekRequest(eq("Hello, DeepSeek!"))).thenReturn("Hello, user!");

        mockMvc.perform(post("/api/ai/deepseek")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data").value("Hello, user!"));
    }

    @Test
    public void testDeepseek_EmptyMessage() throws Exception {
        Map<String, String> request = new HashMap<>();
        request.put("userMessage", "");

        mockMvc.perform(post("/api/ai/deepseek")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("400"))
                .andExpect(jsonPath("$.message").value("用户消息不能为空"));
    }

    @Test
    public void testDeepseek_Exception() throws Exception {
        Map<String, String> request = new HashMap<>();
        request.put("userMessage", "Hello");

        when(aiService.sendDeepSeekRequest(anyString())).thenThrow(new RuntimeException("DeepSeek offline"));

        mockMvc.perform(post("/api/ai/deepseek")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"))
                .andExpect(jsonPath("$.message").value("调用DeepSeek API失败: DeepSeek offline"));
    }

    @Test
    public void testAnalyze_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("files", "test.png", "image/png", "fake-image".getBytes());

        when(aiService.analyzeFiles(any(), anyString(), anyString(), anyString())).thenReturn("AI File Analysis");

        mockMvc.perform(multipart("/api/ai/analyze")
                        .file(file)
                        .param("uuid", "uuid-123")
                        .param("userMessage", "Please analyze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data").value("AI File Analysis"));
    }

    @Test
    public void testAnalyze_ParamError() throws Exception {
        when(aiService.analyzeFiles(any(), anyString(), anyString(), anyString())).thenThrow(new IllegalArgumentException("Invalid UUID"));

        mockMvc.perform(multipart("/api/ai/analyze")
                        .param("uuid", "")
                        .param("userMessage", "Please analyze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("400"))
                .andExpect(jsonPath("$.message").value("Invalid UUID"));
    }

    @Test
    public void testAnalyze_Exception() throws Exception {
        when(aiService.analyzeFiles(any(), anyString(), anyString(), anyString())).thenThrow(new RuntimeException("Server crash"));

        mockMvc.perform(multipart("/api/ai/analyze")
                        .param("uuid", "uuid-123")
                        .param("userMessage", "Please analyze"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"))
                .andExpect(jsonPath("$.message").value("智能分析失败: Server crash"));
    }

    @Test
    public void testAnalyzeMultiModal_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "image.jpg", "image/jpeg", "fake-data".getBytes());
        Map<String, Object> mockResult = Map.of("emotions", "happy");

        when(aiService.analyzeImage(any(MultipartFile.class), anyString())).thenReturn(mockResult);

        mockMvc.perform(multipart("/api/ai/analyze-multimodal")
                        .file(file)
                        .param("relationship", "spouse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.result.emotions").value("happy"));
    }

    @Test
    public void testAnalyzeMultiModal_ParamError() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "image.jpg", "image/jpeg", "fake-data".getBytes());
        when(aiService.analyzeImage(any(MultipartFile.class), anyString())).thenThrow(new IllegalArgumentException("Null image"));

        mockMvc.perform(multipart("/api/ai/analyze-multimodal")
                        .file(file)
                        .param("relationship", "spouse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("400"))
                .andExpect(jsonPath("$.message").value("Null image"));
    }

    @Test
    public void testAnalyzeMultiModal_Exception() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "image.jpg", "image/jpeg", "fake-data".getBytes());
        when(aiService.analyzeImage(any(MultipartFile.class), anyString())).thenThrow(new RuntimeException("API key invalid"));

        mockMvc.perform(multipart("/api/ai/analyze-multimodal")
                        .file(file)
                        .param("relationship", "spouse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"));
    }

    @Test
    public void testAnalyzeAudio_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "audio.wav", "audio/wav", "fake-audio".getBytes());
        Map<String, Object> mockResult = Map.of("strategies", "listening");

        when(aiService.analyzeAudio(any(MultipartFile.class), anyString())).thenReturn(mockResult);

        mockMvc.perform(multipart("/api/ai/analyze-audio")
                        .file(file)
                        .param("relationship", "spouse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("200"))
                .andExpect(jsonPath("$.data.result.strategies").value("listening"));
    }

    @Test
    public void testAnalyzeAudio_ParamError() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "audio.wav", "audio/wav", "fake-audio".getBytes());
        when(aiService.analyzeAudio(any(MultipartFile.class), anyString())).thenThrow(new IllegalArgumentException("Null audio"));

        mockMvc.perform(multipart("/api/ai/analyze-audio")
                        .file(file)
                        .param("relationship", "spouse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("400"))
                .andExpect(jsonPath("$.message").value("Null audio"));
    }

    @Test
    public void testAnalyzeAudio_Exception() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "audio.wav", "audio/wav", "fake-audio".getBytes());
        when(aiService.analyzeAudio(any(MultipartFile.class), anyString())).thenThrow(new RuntimeException("ASR service failed"));

        mockMvc.perform(multipart("/api/ai/analyze-audio")
                        .file(file)
                        .param("relationship", "spouse"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("500"));
    }
}
