package com.insight.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DojoConversation {
    private Long id;
    private Long userId;
    private String sessionId;
    private String characterId;
    private String customCharacterId;
    private String scenarioId;
    private String messages; // JSON string
    private Integer feedbackScore;
    private String feedbackAnalysis;
    private String feedbackSuggestion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
