package com.example.UserProductBaggageSystem.service;

import com.example.UserProductBaggageSystem.dto.request.CheckInBaggageRequest;
import com.example.UserProductBaggageSystem.dto.response.BaggageResponse;
import com.example.UserProductBaggageSystem.entity.BaggageStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Map;

public interface BaggageService {
    BaggageResponse checkInBaggage(CheckInBaggageRequest request);
    BaggageResponse getBaggageByClaimId(String claimId);
    List<BaggageResponse> getBaggageByUserId(String userId);
    Page<BaggageResponse> searchBaggage(BaggageStatus status, String location, String userId, Pageable pageable);
    BaggageStatus getBaggageStatus(String claimId);
    BaggageResponse updateStatus(String claimId, BaggageStatus newStatus);
    String getBaggageLocation(String claimId);
    BaggageResponse updateLocation(String claimId, String newLocation);
    Map<BaggageStatus, Long> getStatusSummary();
    void claimBaggage(String claimId);
}