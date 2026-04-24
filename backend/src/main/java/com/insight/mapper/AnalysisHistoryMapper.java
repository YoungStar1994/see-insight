package com.insight.mapper;

import com.insight.entity.AnalysisHistory;
import org.apache.ibatis.annotations.*;

import java.util.List;
import java.util.Map;

@Mapper
public interface AnalysisHistoryMapper {
    
    @Insert("INSERT INTO analysis_history (user_id, conversation_text, relationship, subtext, emotions, power_balance, flags, strategies, analysis_summary) " +
            "VALUES (#{userId}, #{conversationText}, #{relationship}, #{subtext}, #{emotions}, #{powerBalance}, #{flags}, #{strategies}, #{analysisSummary})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(AnalysisHistory history);
    
    @Select("SELECT * FROM analysis_history WHERE user_id = #{userId} ORDER BY created_at DESC LIMIT #{limit} OFFSET #{offset}")
    List<AnalysisHistory> selectByUserId(@Param("userId") Long userId, @Param("offset") int offset, @Param("limit") int limit);

    @Select("SELECT * FROM analysis_history WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<AnalysisHistory> selectAllByUserId(@Param("userId") Long userId);
    
    @Select("SELECT COUNT(*) FROM analysis_history WHERE user_id = #{userId}")
    int countByUserId(@Param("userId") Long userId);

    @Select("SELECT DATE(created_at) as date, COUNT(*) as count FROM analysis_history WHERE user_id = #{userId} AND created_at >= DATE_SUB(NOW(), INTERVAL #{days} DAY) GROUP BY DATE(created_at) ORDER BY date ASC")
    List<Map<String, Object>> countByDays(@Param("userId") Long userId, @Param("days") int days);
}
