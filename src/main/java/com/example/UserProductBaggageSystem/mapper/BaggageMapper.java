package com.example.UserProductBaggageSystem.mapper;

import com.example.UserProductBaggageSystem.dto.response.BaggageResponse;
import com.example.UserProductBaggageSystem.entity.Baggage;
import org.springframework.stereotype.Component;

@Component
public class BaggageMapper {

    public BaggageResponse toResponse(Baggage baggage) {
        return new BaggageResponse(
                baggage.getClaimId(),
                baggage.getLocation(),
                baggage.getStatus(),
                baggage.getUser().getUserId()
        );
    }
}