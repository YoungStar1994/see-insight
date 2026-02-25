CREATE TABLE dojo_conversations (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID，关联user表',
    session_id VARCHAR(100) NOT NULL COMMENT '会话ID，用于标识一次完整的演练',
    character_id VARCHAR(50) COMMENT '角色ID',
    scenario_id VARCHAR(50) COMMENT '剧本ID',
    messages JSON NOT NULL COMMENT '对话消息数组',
    feedback_score INT COMMENT 'AI反馈评分(0-100)',
    feedback_analysis TEXT COMMENT 'AI反馈分析',
    feedback_suggestion TEXT COMMENT 'AI改进建议',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_user_id (user_id),
    INDEX idx_session_id (session_id),
    INDEX idx_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='演练场对话记录表';