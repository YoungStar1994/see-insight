package com.insight.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class CustomDojoRole {
    private String id;
    private Long userId;
    private String name;
    private String description;
    private String behaviorStyle;
    private String difficulty;
    private String opening;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
