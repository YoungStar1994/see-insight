package com.insight.entity;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 分析历史记录实体类
 */
public class AnalysisHistory implements Serializable {
    
    /**
     * 主键ID
     */
    private Long id;
    
    /**
     * 用户ID，关联user表
     */
    private Long userId;
    
    /**
     * 原始对话文本
     */
    private String conversationText;
    
    /**
     * 关系类型
     */
    private String relationship;
    
    /**
     * 潜台词分析结果（JSON字符串）
     */
    private String subtext;
    
    /**
     * 情感分析结果（JSON字符串）
     */
    private String emotions;
    
    /**
     * 权力平衡状态
     */
    private String powerBalance;
    
    /**
     * 风险标志识别结果（JSON字符串）
     */
    private String flags;
    
    /**
     * 策略建议（JSON字符串）
     */
    private String strategies;
    
    /**
     * 分析摘要
     */
    private String analysisSummary;
    
    /**
     * 创建时间
     */
    private LocalDateTime createdAt;
    
    /**
     * 更新时间
     */
    private LocalDateTime updatedAt;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getConversationText() {
        return conversationText;
    }

    public void setConversationText(String conversationText) {
        this.conversationText = conversationText;
    }

    public String getRelationship() {
        return relationship;
    }

    public void setRelationship(String relationship) {
        this.relationship = relationship;
    }

    public String getSubtext() {
        return subtext;
    }

    public void setSubtext(String subtext) {
        this.subtext = subtext;
    }

    public String getEmotions() {
        return emotions;
    }

    public void setEmotions(String emotions) {
        this.emotions = emotions;
    }

    public String getPowerBalance() {
        return powerBalance;
    }

    public void setPowerBalance(String powerBalance) {
        this.powerBalance = powerBalance;
    }

    public String getFlags() {
        return flags;
    }

    public void setFlags(String flags) {
        this.flags = flags;
    }

    public String getStrategies() {
        return strategies;
    }

    public void setStrategies(String strategies) {
        this.strategies = strategies;
    }

    public String getAnalysisSummary() {
        return analysisSummary;
    }

    public void setAnalysisSummary(String analysisSummary) {
        this.analysisSummary = analysisSummary;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}