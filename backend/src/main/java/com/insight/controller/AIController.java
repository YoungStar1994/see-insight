package com.insight.controller;

import com.insight.common.ResultBean;
import com.insight.service.AIService;
import com.insight.util.ocr.OCRUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.extern.slf4j.Slf4j;
import net.sourceforge.tess4j.TesseractException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * AI控制器，用于处理与DeepSeek API的交互
 */
@RestController
@RequestMapping("/api/ai")
@Slf4j
@Tag(name = "AI接口", description = "与DeepSeek API交互的接口")
public class AIController {

    @Autowired
    private AIService aiService;

    // 从配置文件中读取文件保存路径
    @Value("${file.upload.path}")
    private String uploadPath;

    /**
     * 向DeepSeek发送请求并获取响应
     * @param request 请求参数，包含systemMessage（系统提示）和userMessage（用户消息）
     * @return 包含DeepSeek响应的ResultBean
     */
    @PostMapping("/deepseek")
    @Operation(summary = "向DeepSeek发送请求", description = "向DeepSeek API发送请求并获取响应")
    public ResultBean deepseek(
            @Parameter(name = "request", description = "请求参数", required = true, example = "{\"systemMessage\":\"你是一个智能助手...\",\"userMessage\":\"什么是Spring Boot？\"}")
            @RequestBody Map<String, String> request) {
        try {
            // 获取系统提示和用户消息
            String systemMessage = request.getOrDefault("systemMessage", "你是一个智能助手，帮助用户解答问题。");
            String userMessage = request.get("userMessage");

            // 验证用户消息是否存在
            if (userMessage == null || userMessage.isEmpty()) {
                return new ResultBean("400", "用户消息不能为空", null);
            }

            // 调用AI服务处理请求
            String content = aiService.sendDeepSeekRequest(userMessage);

            // 返回响应结果
            return new ResultBean("200", "success", content);
        } catch (Exception e) {
            // 记录错误日志
            log.error("DeepSeek API error: {}", e.getMessage(), e);
            // 返回错误信息
            return new ResultBean("500", "调用DeepSeek API失败: " + e.getMessage(), null);
        }
    }

    /**
     * 智能分析接口，根据用户上传的图片和文字内容进行分析
     * @param files 上传的图片文件
     * @param uuid 用户UUID
     * @param userMessage 用户文字内容
     * @return 分析结果
     */
    @PostMapping("/analyze")
    @Operation(summary = "智能分析", description = "根据用户上传的图片和文字内容进行分析")
    public ResultBean analyze(
            @Parameter(name = "files", description = "上传的图片文件", required = false) @RequestParam(value = "files", required = false) MultipartFile[] files,
            @Parameter(name = "uuid", description = "用户UUID", required = true) @RequestParam("uuid") String uuid,
            @Parameter(name = "userMessage", description = "用户文字内容", required = true) @RequestParam("userMessage") String userMessage) {
        try {
            // 调用AI服务处理智能分析
            String content = aiService.analyzeFiles(files, uuid, userMessage, uploadPath);

            // 返回响应结果
            return new ResultBean("200", "success", content);
        } catch (IllegalArgumentException e) {
            // 记录错误日志
            log.error("参数错误: {}", e.getMessage(), e);
            // 返回错误信息
            return new ResultBean("400", e.getMessage(), null);
        } catch (Exception e) {
            // 记录错误日志
            log.error("智能分析失败: {}", e.getMessage(), e);
            // 返回错误信息
            return new ResultBean("500", "智能分析失败: " + e.getMessage(), null);
        }
    }

    @PostMapping("/analyze-multimodal")
    @Operation(summary = "多模态智能分析", description = "使用 Vision 模型分析图片对话内容（直接处理图片）")
    public ResultBean analyzeMultiModal(
            @Parameter(name = "file", description = "上传的图片文件", required = true) @RequestParam("file") MultipartFile file,
            @Parameter(name = "relationship", description = "关系类型", required = false) @RequestParam(value = "relationship", required = false) String relationship) {
        try {
            // 调用AI服务处理图片多模态分析 (内部包含 OCR 和统一的语义分析)
            Map<String, Object> result = aiService.analyzeImage(file, relationship);

            // 返回响应结果，保持与 InsightController.analyze 一致的结构
            return ResultBean.success(Map.of("result", result), "分析完成");
        } catch (IllegalArgumentException e) {
            log.error("参数错误: {}", e.getMessage(), e);
            return new ResultBean("400", e.getMessage(), null);
        } catch (Exception e) {
            log.error("多模态分析失败: {}", e.getMessage(), e);
            return new ResultBean("500", "多模态分析失败: " + e.getMessage(), null);
        }
    }

    @PostMapping("/analyze-audio")
    @Operation(summary = "语音智能分析", description = "使用 Whisper 模型识别语音并分析对话内容")
    public ResultBean analyzeAudio(
            @Parameter(name = "file", description = "上传的语音文件", required = true) @RequestParam("file") MultipartFile file,
            @Parameter(name = "relationship", description = "关系类型", required = false) @RequestParam(value = "relationship", required = false) String relationship) {
        try {
            // 调用AI服务处理语音分析 (内部包含 ASR 和统一的语义分析)
            Map<String, Object> result = aiService.analyzeAudio(file, relationship);

            // 返回响应结果，保持与 InsightController.analyze 一致的结构
            return ResultBean.success(Map.of("result", result), "分析完成");
        } catch (IllegalArgumentException e) {
            log.error("参数错误: {}", e.getMessage(), e);
            return new ResultBean("400", e.getMessage(), null);
        } catch (Exception e) {
            log.error("语音分析失败: {}", e.getMessage(), e);
            return new ResultBean("500", "语音分析失败: " + e.getMessage(), null);
        }
    }
}
