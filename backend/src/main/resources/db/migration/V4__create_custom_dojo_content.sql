ALTER TABLE dojo_conversations
    ADD COLUMN custom_character_id VARCHAR(64) NULL COMMENT '自定义角色ID' AFTER character_id;

CREATE TABLE custom_dojo_roles (
    id VARCHAR(64) PRIMARY KEY COMMENT '自定义角色ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(120) NOT NULL COMMENT '角色名称',
    description TEXT NOT NULL COMMENT '角色描述',
    behavior_style VARCHAR(50) NOT NULL COMMENT '行为风格',
    difficulty VARCHAR(20) NOT NULL COMMENT '难度等级',
    opening TEXT NOT NULL COMMENT '开场白',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_custom_dojo_roles_user_id (user_id),
    INDEX idx_custom_dojo_roles_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户自定义演练角色';

CREATE TABLE custom_dojo_scenarios (
    id VARCHAR(64) PRIMARY KEY COMMENT '自定义剧本ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    name VARCHAR(120) NOT NULL COMMENT '剧本名称',
    description TEXT NOT NULL COMMENT '场景描述',
    objective TEXT NOT NULL COMMENT '目标设定',
    possible_reactions TEXT NOT NULL COMMENT '对方可能反应',
    opening TEXT NOT NULL COMMENT '开场白',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_custom_dojo_scenarios_user_id (user_id),
    INDEX idx_custom_dojo_scenarios_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户自定义演练剧本';
