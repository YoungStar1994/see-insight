package com.insight.util.prompts;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Prompts 单元测试
 */
class PromptsTest {

    @Test
    @DisplayName("getAnalysisSystemPrompt - 应包含关系背景")
    void getAnalysisSystemPrompt_ContainsRelationship() {
        String prompt = Prompts.getAnalysisSystemPrompt("情侣关系");

        assertTrue(prompt.contains("情侣关系"));
    }

    @Test
    @DisplayName("getAnalysisSystemPrompt - 应包含三个心理学模型")
    void getAnalysisSystemPrompt_ContainsAllModels() {
        String prompt = Prompts.getAnalysisSystemPrompt("一般关系");

        // TA 模型
        assertTrue(prompt.contains("交互分析"));
        assertTrue(prompt.contains("Transactional Analysis"));

        // 四耳模型
        assertTrue(prompt.contains("沟通四耳模型"));
        assertTrue(prompt.contains("Four-Sides Model"));

        // 冰山理论
        assertTrue(prompt.contains("萨提亚冰山理论"));
        assertTrue(prompt.contains("Satir Iceberg"));
    }

    @Test
    @DisplayName("getAnalysisSystemPrompt - 应包含 JSON 格式要求")
    void getAnalysisSystemPrompt_ContainsJsonFormat() {
        String prompt = Prompts.getAnalysisSystemPrompt("一般关系");

        assertTrue(prompt.contains("subtext"));
        assertTrue(prompt.contains("emotions"));
        assertTrue(prompt.contains("powerBalance"));
        assertTrue(prompt.contains("icebergAnalysis"));
        assertTrue(prompt.contains("egoAnalysis"));
        assertTrue(prompt.contains("strategies"));
        assertTrue(prompt.contains("atmosphere"));
        assertTrue(prompt.contains("analysisSummary"));
    }

    @Test
    @DisplayName("getAnalysisSystemPrompt - 应包含产品化决策字段")
    void getAnalysisSystemPrompt_ContainsDecisionFields() {
        String prompt = Prompts.getAnalysisSystemPrompt("职场关系");

        assertTrue(prompt.contains("riskLevel"));
        assertTrue(prompt.contains("priorityInsight"));
        assertTrue(prompt.contains("evidenceQuotes"));
        assertTrue(prompt.contains("confidence"));
        assertTrue(prompt.contains("nextReplies"));
        assertTrue(prompt.contains("actionPlan"));
        assertTrue(prompt.contains("followUpQuestions"));
    }

    @Test
    @DisplayName("getAnalysisSystemPrompt - 应要求证据和限制而非思维链")
    void getAnalysisSystemPrompt_ContainsEvidenceNotChainOfThoughtRule() {
        String prompt = Prompts.getAnalysisSystemPrompt("一般关系");

        assertTrue(prompt.contains("不要输出完整思维链"));
        assertTrue(prompt.contains("引用原文关键句"));
        assertTrue(prompt.contains("置信度"));
        assertTrue(prompt.contains("不确定因素"));
    }

    @Test
    @DisplayName("getDojoSystemPrompt - 应包含角色信息")
    void getDojoSystemPrompt_ContainsCharacterInfo() {
        String prompt = Prompts.getDojoSystemPrompt(
                "控制型人格",
                "极度自信、喜欢指手画脚",
                "强势、贬低",
                null
        );

        assertTrue(prompt.contains("控制型人格"));
        assertTrue(prompt.contains("极度自信"));
        assertTrue(prompt.contains("强势、贬低"));
    }

    @Test
    @DisplayName("getDojoSystemPrompt - 应包含上下文提示")
    void getDojoSystemPrompt_ContainsContextPrompt() {
        String prompt = Prompts.getDojoSystemPrompt(
                "角色名",
                "描述",
                "特点",
                "\n当前剧本：【拒绝借钱】\n"
        );

        assertTrue(prompt.contains("当前剧本：【拒绝借钱】"));
    }

    @Test
    @DisplayName("getDojoSystemPrompt - 应包含 JSON 格式要求")
    void getDojoSystemPrompt_ContainsJsonFormat() {
        String prompt = Prompts.getDojoSystemPrompt("角色", "描述", "特点", null);

        assertTrue(prompt.contains("\"reply\""));
        assertTrue(prompt.contains("\"feedback\""));
        assertTrue(prompt.contains("\"score\""));
        assertTrue(prompt.contains("\"analysis\""));
        assertTrue(prompt.contains("\"suggestion\""));
    }

    @Test
    @DisplayName("getDojoSystemPrompt - 应包含交互规则")
    void getDojoSystemPrompt_ContainsInteractionRules() {
        String prompt = Prompts.getDojoSystemPrompt("角色", "描述", "特点", null);

        assertTrue(prompt.contains("情绪压力机制"));
        assertTrue(prompt.contains("温和而坚定"));
    }

    @Test
    @DisplayName("getOcrPrompt - 应包含 OCR 识别规则")
    void getOcrPrompt_ContainsRequiredRules() {
        String prompt = Prompts.getOcrPrompt();

        assertTrue(prompt.contains("OCR 文字识别"));
        assertTrue(prompt.contains("复原图片中的社交对话"));
        assertTrue(prompt.contains("对话原文"));
        assertTrue(prompt.contains("不要包含任何分析"));
    }
}
