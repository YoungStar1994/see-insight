package com.insight.mapper;

import com.insight.entity.CustomDojoScenario;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CustomDojoScenarioMapper {

    @Insert("INSERT INTO custom_dojo_scenarios (id, user_id, name, description, objective, possible_reactions, opening) " +
            "VALUES (#{id}, #{userId}, #{name}, #{description}, #{objective}, #{possibleReactions}, #{opening})")
    int insert(CustomDojoScenario scenario);

    @Select("SELECT * FROM custom_dojo_scenarios WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<CustomDojoScenario> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM custom_dojo_scenarios WHERE user_id = #{userId} AND id = #{id} LIMIT 1")
    CustomDojoScenario selectByUserIdAndId(@Param("userId") Long userId, @Param("id") String id);
}
