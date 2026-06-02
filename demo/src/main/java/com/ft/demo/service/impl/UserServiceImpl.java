package com.ft.demo.service.impl;

import com.ft.common.core.pojo.ResultMsg;
import com.ft.demo.entity.User;
import com.ft.demo.mapper.UserMapper;
import com.ft.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public ResultMsg<User> register(String username, String password, String email, String phone) {
        User existingUser = userMapper.selectByUsername(username);
        if (existingUser != null) {
            return ResultMsg.error("用户名已存在");
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setPhone(phone);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        userMapper.insert(user);
        return ResultMsg.success("注册成功", user);
    }

    @Override
    public ResultMsg<User> login(String username, String password) {
        User user = userMapper.selectByUsername(username);
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            return ResultMsg.error("用户名或密码错误");
        }
        return ResultMsg.success("登录成功", user);
    }

    @Override
    @Transactional
    public ResultMsg<Boolean> updatePassword(Long userId, String oldPassword, String newPassword) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return ResultMsg.error("用户不存在");
        }

        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            return ResultMsg.error("原密码错误");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(LocalDateTime.now());
        boolean success = userMapper.updateById(user) > 0;
        
        if (success) {
            return ResultMsg.success("密码修改成功", true);
        }
        return ResultMsg.error("密码修改失败");
    }

    @Override
    public ResultMsg<User> getUserById(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            return ResultMsg.error("用户不存在");
        }
        return ResultMsg.success(user);
    }
}