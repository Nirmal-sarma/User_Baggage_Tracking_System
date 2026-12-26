package com.example.UserProductBaggageSystem.controller;

import com.example.UserProductBaggageSystem.dto.request.CheckInBaggageRequest;
import com.example.UserProductBaggageSystem.dto.request.UpdateLocationRequest;
import com.example.UserProductBaggageSystem.dto.request.UpdateStatusRequest;
import com.example.UserProductBaggageSystem.dto.response.BaggageResponse;
import com.example.UserProductBaggageSystem.entity.BaggageStatus;
import com.example.UserProductBaggageSystem.service.BaggageService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/baggage")
public class BaggageController {

    private final BaggageService baggageService;

    public BaggageController(BaggageService baggageService) {
        this.baggageService = baggageService;
    }

    @PostMapping
    public ResponseEntity<BaggageResponse> checkIn(@Valid @RequestBody CheckInBaggageRequest request) {
        BaggageResponse created = baggageService.checkInBaggage(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.claimId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{claimId}")
    public ResponseEntity<BaggageResponse> getBaggage(@PathVariable String claimId) {
        return ResponseEntity.ok(baggageService.getBaggageByClaimId(claimId));
    }

    @GetMapping
    public ResponseEntity<Page<BaggageResponse>> searchBaggage(
            @RequestParam(required = false) BaggageStatus status,
            @RequestParam(required = false) String location,
            @RequestParam(required = false) String userId,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(baggageService.searchBaggage(status, location, userId, pageable));
    }

    @GetMapping("/{claimId}/status")
    public ResponseEntity getStatus(@PathVariable String claimId) {
        return ResponseEntity.ok(Map.of(
                "claimId", claimId,
                "status", baggageService.getBaggageStatus(claimId).name()
        ));
    }

    @PatchMapping("/{claimId}/status")
    public ResponseEntity<BaggageResponse> updateStatus(
            @PathVariable String claimId,
            @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(baggageService.updateStatus(claimId, request.status()));
    }

    @GetMapping("/{claimId}/location")
    public ResponseEntity getLocation(@PathVariable String claimId) {
        return ResponseEntity.ok(Map.of(
                "claimId", claimId,
                "location", baggageService.getBaggageLocation(claimId)
        ));
    }

    @PatchMapping("/{claimId}/location")
    public ResponseEntity<BaggageResponse> updateLocation(
            @PathVariable String claimId,
            @Valid @RequestBody UpdateLocationRequest request) {
        return ResponseEntity.ok(baggageService.updateLocation(claimId, request.location()));
    }

    @GetMapping("/summary")
    public ResponseEntity getStatusSummary() {
        return ResponseEntity.ok(baggageService.getStatusSummary());
    }

    @DeleteMapping("/{claimId}")
    public ResponseEntity<Void> claimBaggage(@PathVariable String claimId) {
        baggageService.claimBaggage(claimId);
        return ResponseEntity.noContent().build();
    }
}