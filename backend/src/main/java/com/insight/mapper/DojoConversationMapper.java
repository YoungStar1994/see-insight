package com.insight.mapper;

import com.insight.entity.DojoConversation;
import org.apache.ibatis.annotations.*;
import java.util.List;

@Mapper
public interface DojoConversationMapper {
    
    @Insert("INSERT INTO dojo_conversations (user_id, session_id, character_id, custom_character_id, scenario_id, messages, feedback_score, feedback_analysis, feedback_suggestion) " +
            "VALUES (#{userId}, #{sessionId}, #{characterId}, #{customCharacterId}, #{scenarioId}, #{messages}, #{feedbackScore}, #{feedbackAnalysis}, #{feedbackSuggestion})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(DojoConversation conversation);
    
    @Select("SELECT * FROM dojo_conversations WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}")
    List<DojoConversation> selectByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT * FROM dojo_conversations WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<DojoConversation> selectAllByUserId(@Param("userId") Long userId);
    
    @Select("SELECT * FROM dojo_conversations WHERE session_id = #{sessionId} ORDER BY created_at ASC")
    List<DojoConversation> selectBySessionId(@Param("sessionId") String sessionId);
    
    @Select("SELECT COUNT(*) FROM dojo_conversations WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);
}
