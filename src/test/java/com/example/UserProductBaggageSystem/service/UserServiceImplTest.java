package com.example.UserProductBaggageSystem.service;

import com.example.UserProductBaggageSystem.dto.request.UserRequest;
import com.example.UserProductBaggageSystem.dto.response.UserResponse;
import com.example.UserProductBaggageSystem.entity.User;
import com.example.UserProductBaggageSystem.exception.DuplicateEmailException;
import com.example.UserProductBaggageSystem.exception.UserNotFoundException;
import com.example.UserProductBaggageSystem.mapper.UserMapper;
import com.example.UserProductBaggageSystem.repository.UserRepository;
import com.example.UserProductBaggageSystem.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User sampleUser;
    private UserResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleUser = new User();
        sampleUser.setUserId("USR-12345678");
        sampleUser.setFirstName("Nirmalendu");
        sampleUser.setLastName("Sarma");
        sampleUser.setEmail("nirmalendu.sarma@gmail.com");

        sampleResponse = new UserResponse(
                "USR-12345678", "Nirmalendu", "Sarma", "nirmalendu.sarma@gmail.com"
        );
    }

    @Test
    void registerUser_shouldSaveAndReturnUser() {
        UserRequest request = new UserRequest("Nirmalendu", "Sarma", "Nirmalendu.Sarma@Gmail.com");

        when(userRepository.existsByEmailIgnoreCase("nirmalendu.sarma@gmail.com")).thenReturn(false);
        when(userMapper.toEntity(eq(request), any(String.class))).thenReturn(sampleUser);
        when(userRepository.save(sampleUser)).thenReturn(sampleUser);
        when(userMapper.toResponse(sampleUser)).thenReturn(sampleResponse);

        UserResponse result = userService.registerUser(request);

        assertNotNull(result);
        assertEquals("Nirmalendu", result.firstName());
        assertEquals("Sarma", result.lastName());
        assertEquals("nirmalendu.sarma@gmail.com", result.email());
        verify(userRepository).save(sampleUser);
    }

    @Test
    void registerUser_shouldThrowWhenEmailAlreadyExists() {
        UserRequest request = new UserRequest("Nirmalendu", "Sarma", "nirmalendu.sarma@gmail.com");
        when(userRepository.existsByEmailIgnoreCase("nirmalendu.sarma@gmail.com")).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> userService.registerUser(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void getUserById_shouldReturnUserWhenFound() {
        when(userRepository.findById("USR-12345678")).thenReturn(Optional.of(sampleUser));
        when(userMapper.toResponse(sampleUser)).thenReturn(sampleResponse);

        UserResponse result = userService.getUserById("USR-12345678");

        assertEquals("USR-12345678", result.userId());
        assertEquals("Nirmalendu", result.firstName());
        assertEquals("Sarma", result.lastName());
    }

    @Test
    void getUserById_shouldThrowWhenNotFound() {
        when(userRepository.findById("USR-MISSING")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById("USR-MISSING"));
    }

    @Test
    void getAllUsers_shouldReturnMappedList() {
        when(userRepository.findAll()).thenReturn(List.of(sampleUser));
        when(userMapper.toResponse(sampleUser)).thenReturn(sampleResponse);

        List<UserResponse> results = userService.getAllUsers();

        assertEquals(1, results.size());
        assertEquals("nirmalendu.sarma@gmail.com", results.get(0).email());
    }
}