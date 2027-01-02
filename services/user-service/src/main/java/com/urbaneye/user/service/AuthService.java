package com.urbaneye.user.service;

import com.urbaneye.user.dto.LoginRequest;
import com.urbaneye.user.dto.LoginResponse;
import com.urbaneye.user.dto.UserResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    UserResponse getCurrentUser(Long userId);
}