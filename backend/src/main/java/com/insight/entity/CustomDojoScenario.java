package com.insight.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomDojoScenario {
    private String id;
    private Long userId;
    private String name;
    private String description;
    private String objective;
    private String possibleReactions;
    private String opening;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
