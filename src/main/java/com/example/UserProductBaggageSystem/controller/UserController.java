package com.example.UserProductBaggageSystem.controller;

import com.example.UserProductBaggageSystem.dto.request.UserRequest;
import com.example.UserProductBaggageSystem.dto.response.BaggageResponse;
import com.example.UserProductBaggageSystem.dto.response.UserResponse;
import com.example.UserProductBaggageSystem.service.BaggageService;
import com.example.UserProductBaggageSystem.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;
    private final BaggageService baggageService;

    public UserController(UserService userService, BaggageService baggageService) {
        this.userService = userService;
        this.baggageService = baggageService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> registerUser(@Valid @RequestBody UserRequest request) {
        UserResponse created = userService.registerUser(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.userId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable String userId) {
        return ResponseEntity.ok(userService.getUserById(userId));
    }

    @GetMapping("/{userId}/baggage")
    public ResponseEntity<List<BaggageResponse>> getUserBaggage(@PathVariable String userId) {
        return ResponseEntity.ok(baggageService.getBaggageByUserId(userId));
    }
}