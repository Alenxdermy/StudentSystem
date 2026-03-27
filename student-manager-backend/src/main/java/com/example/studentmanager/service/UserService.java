package com.example.studentmanager.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.studentmanager.entity.User;

import java.util.Map;

public interface UserService extends IService<User> {
    Map<String, Object> login(String username, String password);
    void register(User user);
}
