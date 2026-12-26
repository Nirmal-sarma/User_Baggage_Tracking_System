package com.example.UserProductBaggageSystem.dto.response;

import com.example.UserProductBaggageSystem.entity.BaggageStatus;

public record BaggageResponse(String claimId, String location, BaggageStatus status, String userId) {}