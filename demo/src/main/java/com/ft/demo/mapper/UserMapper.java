package com.ft.demo.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ft.demo.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    User selectByUsername(String username);
}