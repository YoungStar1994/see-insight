package com.insight.controller;

import com.insight.common.ResultBean;
import com.insight.service.AIService;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 测试控制器，用于测试DeepSeek API
 */
@RestController
@RequestMapping("/api/test")
@Slf4j
@Tag(name = "测试接口", description = "用于测试DeepSeek API的接口")
public class TestController {

    @Autowired
    private AIService aiService;

    /**
     * 发送消息到DeepSeek API
     * @param request 请求参数，包含message字段
     * @return DeepSeek API的响应
     */
    @PostMapping("/deepseek")
    @Operation(summary = "发送消息到DeepSeek", description = "接收用户输入的消息并发送到DeepSeek API")
    public ResultBean sendToDeepSeek(
            @Parameter(name = "request", description = "请求参数", required = true, example = "{\"message\":\"什么是Spring Boot？\"}")
            @RequestBody Map<String, String> request) {
        try {
            // 获取消息内容
            String message = request.get("message");
            if (message == null || message.isEmpty()) {
                return new ResultBean("400", "消息内容不能为空", null);
            }

            // 设置系统提示
            String systemMessage = "你是一个智能助手，根据用户的问题给出详细的回答。";

            // 调用AI服务发送消息到DeepSeek
            String content = aiService.sendDeepSeekRequest(message);

            // 返回响应结果
            return new ResultBean("200", "success", content);
        } catch (Exception e) {
            // 记录错误日志
            log.error("调用DeepSeek API失败: {}", e.getMessage(), e);
            // 返回错误信息
            return new ResultBean("500", "调用DeepSeek API失败: " + e.getMessage(), null);
        }
    }

    /**
     * 通过GET请求发送消息到DeepSeek API
     * @param message 消息内容
     * @return DeepSeek API的响应
     */
    @GetMapping("/deepseek")
    @Operation(summary = "通过GET请求发送消息到DeepSeek", description = "通过GET请求接收用户输入的消息并发送到DeepSeek API")
    public ResultBean sendToDeepSeekByGet(
            @Parameter(name = "message", description = "消息内容", required = true, example = "什么是Spring Boot？")
            @RequestParam("message") String message) {
        try {
            if (message == null || message.isEmpty()) {
                return new ResultBean("400", "消息内容不能为空", null);
            }
            log.info("收到GET请求，消息内容: {}", message);
            // 调用AI服务发送消息到DeepSeek
            String content = aiService.sendDeepSeekRequest(message);
            log.info("调用DeepSeek API成功，响应内容: {}", content);
            // 返回响应结果
            return new ResultBean("200", "success", content);
        } catch (Exception e) {
            // 记录错误日志
            log.error("调用DeepSeek API失败: {}", e.getMessage(), e);
            // 返回错误信息
            return new ResultBean("500", "调用DeepSeek API失败: " + e.getMessage(), null);
        }
    }
}
