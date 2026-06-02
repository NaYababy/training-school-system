package com.ft.demo.controller;

import com.ft.common.core.pojo.ResultMsg;
import com.ft.demo.entity.User;
import com.ft.demo.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResultMsg<User> register(@RequestParam String username,
                                    @RequestParam String password,
                                    @RequestParam(required = false) String email,
                                    @RequestParam(required = false) String phone) {
        return userService.register(username, password, email, phone);
    }

    @PostMapping("/register1")
    public ResultMsg<User> register1(@RequestParam String username,
                                    @RequestParam String password,
                                    @RequestParam(required = false) String email,
                                    @RequestParam(required = false) String phone) {
        return userService.register(username, password, email, phone);
    }

    @PostMapping("/login")
    public ResultMsg<User> login(@RequestParam String username, @RequestParam String password) {
        return userService.login(username, password);
    }

    @PutMapping("/password")
    public ResultMsg<Boolean> updatePassword(@RequestParam Long userId,
                                             @RequestParam String oldPassword,
                                             @RequestParam String newPassword) {
        return userService.updatePassword(userId, oldPassword, newPassword);
    }

    @GetMapping("/{id}")
    public ResultMsg<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id);
    }
}