package com.example.UserProductBaggageSystem.service.impl;

import com.example.UserProductBaggageSystem.dto.request.UserRequest;
import com.example.UserProductBaggageSystem.dto.response.UserResponse;
import com.example.UserProductBaggageSystem.entity.User;
import com.example.UserProductBaggageSystem.exception.DuplicateEmailException;
import com.example.UserProductBaggageSystem.exception.UserNotFoundException;
import com.example.UserProductBaggageSystem.mapper.UserMapper;
import com.example.UserProductBaggageSystem.repository.UserRepository;
import com.example.UserProductBaggageSystem.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public UserResponse registerUser(UserRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("Email already registered: " + normalizedEmail);
        }
        String userId = "USR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        User saved = userRepository.save(userMapper.toEntity(request, userId));
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException("User not found: " + userId));
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }
}