package com.example.UserProductBaggageSystem.dto.request;

import jakarta.validation.constraints.NotBlank;

public record UpdateLocationRequest(
        @NotBlank(message = "Location is required") String location
) {}