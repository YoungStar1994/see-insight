package com.insight.mapper;

import com.insight.entity.CustomDojoRole;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CustomDojoRoleMapper {

    @Insert("INSERT INTO custom_dojo_roles (id, user_id, name, description, behavior_style, difficulty, opening) " +
            "VALUES (#{id}, #{userId}, #{name}, #{description}, #{behaviorStyle}, #{difficulty}, #{opening})")
    int insert(CustomDojoRole role);

    @Select("SELECT * FROM custom_dojo_roles WHERE user_id = #{userId} ORDER BY created_at DESC")
    List<CustomDojoRole> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM custom_dojo_roles WHERE user_id = #{userId} AND id = #{id} LIMIT 1")
    CustomDojoRole selectByUserIdAndId(@Param("userId") Long userId, @Param("id") String id);
}
