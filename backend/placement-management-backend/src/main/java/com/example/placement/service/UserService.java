package com.example.placement.service;

import com.example.placement.entity.User;

public interface UserService {

    User registerUser(User user);

    User loginUser(String username, String password);
}