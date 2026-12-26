package com.example.UserProductBaggageSystem.dto.request;

import com.example.UserProductBaggageSystem.entity.BaggageStatus;
import jakarta.validation.constraints.NotNull;

public record UpdateStatusRequest(
        @NotNull(message = "Status is required") BaggageStatus status
) {}