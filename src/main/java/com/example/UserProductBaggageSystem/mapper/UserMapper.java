package com.example.UserProductBaggageSystem.mapper;

import com.example.UserProductBaggageSystem.dto.request.UserRequest;
import com.example.UserProductBaggageSystem.dto.response.UserResponse;
import com.example.UserProductBaggageSystem.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRequest request, String generatedUserId) {
        User user = new User();
        user.setUserId(generatedUserId);
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setEmail(request.email().trim().toLowerCase());
        return user;
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(user.getUserId(), user.getFirstName(), user.getLastName(), user.getEmail());
    }
}