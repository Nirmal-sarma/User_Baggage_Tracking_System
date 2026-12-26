package com.example.UserProductBaggageSystem.service;

import com.example.UserProductBaggageSystem.dto.request.UserRequest;
import com.example.UserProductBaggageSystem.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse registerUser(UserRequest request);
    UserResponse getUserById(String userId);
    List<UserResponse> getAllUsers();
}