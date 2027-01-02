package com.urbaneye.user.service;

import com.urbaneye.user.dto.UserRegistrationRequest;
import com.urbaneye.user.dto.UserResponse;

public interface UserService {

    UserResponse registerUser(
            UserRegistrationRequest request);
}