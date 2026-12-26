package com.example.UserProductBaggageSystem.dto.request;

import jakarta.validation.constraints.NotBlank;

public record CheckInBaggageRequest(
        @NotBlank(message = "User ID is required") String userId,
        String location
) {}