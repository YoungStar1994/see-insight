package com.insight.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * AI服务接口，用于处理与DeepSeek API的交互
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
}
