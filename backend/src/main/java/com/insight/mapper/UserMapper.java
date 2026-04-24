package com.insight.mapper;

import com.insight.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;
import java.util.Map;

@Mapper
public interface UserMapper {
    List<User> findAll();
    User findById(Long id);
    Map<String, Object> findByOpenid(String openid);
    User findByPhone(String phone);
    User findByUuid(String uuid);
    void insert(User user);
    void update(User user);
    void delete(Long id);
}