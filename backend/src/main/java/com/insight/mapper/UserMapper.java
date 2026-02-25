package com.insight.mapper;

import com.insight.entity.User;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface UserMapper {
    List<User> findAll();
    User findById(Long id);
    User findByOpenid(String openid);
    User findByPhone(String phone);
    User findByUuid(String uuid);
    void insert(User user);
    void update(User user);
    void delete(Long id);
}