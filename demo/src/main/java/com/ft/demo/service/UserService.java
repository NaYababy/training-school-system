package com.ft.demo.service;

import com.ft.common.core.pojo.ResultMsg;
import com.ft.demo.entity.User;

public interface UserService {

    ResultMsg<User> register(String username, String password, String email, String phone);

    ResultMsg<User> login(String username, String password);

    ResultMsg<Boolean> updatePassword(Long userId, String oldPassword, String newPassword);

    ResultMsg<User> getUserById(Long userId);
}