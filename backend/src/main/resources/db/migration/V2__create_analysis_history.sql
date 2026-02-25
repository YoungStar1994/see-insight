CREATE TABLE analysis_history (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID，关联user表',
    conversation_text TEXT COMMENT '原始对话文本',
    relationship VARCHAR(100) COMMENT '关系类型',
    subtext JSON COMMENT '潜台词分析结果',
    emotions JSON COMMENT '情感分析结果',
    power_balance VARCHAR(100) COMMENT '权力平衡状态',
    flags JSON COMMENT '风险标志识别结果',
    strategies JSON COMMENT '策略建议',
    analysis_summary TEXT COMMENT '分析摘要',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分析历史记录表';