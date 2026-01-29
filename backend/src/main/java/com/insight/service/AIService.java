package com.insight.service;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * AI服务接口，用于处理与 AI API 的交互
 * 支持 DeepSeek 直接调用和 OpenRouter 网关调用
 */
public interface AIService {

    /**
     * 向DeepSeek API发送请求并获取响应
     * @param message 用户消息
     * @return DeepSeek API的响应内容
     * @throws Exception 调用过程中可能出现的异常
     */
    String sendDeepSeekRequest(String message) throws Exception;

    /**
     * 智能分析，根据用户上传的图片和文字内容进行分析
     * @param files 上传的图片文件
     * @param uuid 用户UUID
     * @param userMessage 用户文字内容
     * @param uploadPath 文件保存路径
     * @return 分析结果
     * @throws Exception 分析过程中可能出现的异常
     */
    String analyzeFiles(MultipartFile[] files, String uuid, String userMessage, String uploadPath) throws Exception;

    /**
     * 图片识别与分析（两级处理：OCR -> 语义分析）
     * @param file 上传的图片文件
     * @param relationship 关系类型
     * @return 统一格式的分析结果（包含 subtext, emotions, icebergAnalysis 等）
     * @throws Exception 处理过程中可能出现的异常
     */
    Map<String, Object> analyzeImage(MultipartFile file, String relationship) throws Exception;

    /**
     * 从图片中提取文字内容（OCR）
     * @param file 图片文件
     * @return 提取出的文字
     * @throws Exception 提取失败
     */
    String extractTextFromImage(MultipartFile file) throws Exception;

    /**
     * 统一的文字深度分析逻辑
     * @param content 对话内容
     * @param relationship 关系类型
     * @return 解析后的 Map 格式结果
     * @throws Exception 分析失败
     */
    Map<String, Object> analyzeText(String content, String relationship) throws Exception;

    /**
     * 语音识别与分析（两级处理：ASR -> 语义分析）
     * @param file 上传的语音文件
     * @param relationship 关系类型
     * @return 统一格式的分析结果（包含 subtext, emotions, icebergAnalysis 等）
     * @throws Exception 处理过程中可能出现的异常
     */
    Map<String, Object> analyzeAudio(MultipartFile file, String relationship) throws Exception;

    /**
     * 从语音文件中提取文字内容（ASR）
     * @param file 语音文件
     * @return 提取出的文字
     * @throws Exception 提取失败
     */
    String extractTextFromAudio(MultipartFile file) throws Exception;

    // ============ OpenRouter 相关方法 ============

    /**
     * 通过 OpenRouter 发送聊天完成请求
     *
     * @param messages    消息列表
     * @param temperature 温度参数（创造性，0-2）
     * @param maxTokens   最大令牌数
     * @param reasoning   是否启用推理模式
     * @return API 响应 Map
     */
    Map<String, Object> chatCompletion(List<Map<String, Object>> messages,
                                       Double temperature,
                                       Integer maxTokens,
                                       Boolean reasoning);

    /**
     * 解析 API 响应，提取 JSON 内容
     *
     * @param response API 响应对象
     * @return 解析后的 Map
     */
    Map<String, Object> parseResponse(Map<String, Object> response);

    /**
     * 获取响应中的推理详情（如果有）
     *
     * @param response API 响应对象
     * @return 推理详情 Map，如果没有则返回 null
     */
    Map<String, Object> getReasoningDetails(Map<String, Object> response);
}

