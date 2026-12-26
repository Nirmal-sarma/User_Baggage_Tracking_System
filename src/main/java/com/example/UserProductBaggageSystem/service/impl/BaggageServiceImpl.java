package com.example.UserProductBaggageSystem.service.impl;

import com.example.UserProductBaggageSystem.dto.request.CheckInBaggageRequest;
import com.example.UserProductBaggageSystem.dto.response.BaggageResponse;
import com.example.UserProductBaggageSystem.entity.Baggage;
import com.example.UserProductBaggageSystem.entity.BaggageStatus;
import com.example.UserProductBaggageSystem.entity.User;
import com.example.UserProductBaggageSystem.exception.BaggageNotFoundException;
import com.example.UserProductBaggageSystem.exception.UserNotFoundException;
import com.example.UserProductBaggageSystem.mapper.BaggageMapper;
import com.example.UserProductBaggageSystem.repository.BaggageRepository;
import com.example.UserProductBaggageSystem.repository.UserRepository;
import com.example.UserProductBaggageSystem.repository.specification.BaggageSpecification;
import com.example.UserProductBaggageSystem.service.BaggageService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class BaggageServiceImpl implements BaggageService {

    private static final String DEFAULT_CHECK_IN_LOCATION = "Check-in Area";

    private final BaggageRepository baggageRepository;
    private final UserRepository userRepository;
    private final BaggageMapper baggageMapper;

    public BaggageServiceImpl(BaggageRepository baggageRepository, UserRepository userRepository, BaggageMapper baggageMapper) {
        this.baggageRepository = baggageRepository;
        this.userRepository = userRepository;
        this.baggageMapper = baggageMapper;
    }

    @Override
    @Transactional
    public BaggageResponse checkInBaggage(CheckInBaggageRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new UserNotFoundException("User not found: " + request.userId()));

        Baggage baggage = new Baggage();
        baggage.setClaimId("BAG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        baggage.setStatus(BaggageStatus.CHECKED_IN);
        baggage.setLocation((request.location() == null || request.location().isBlank())
                ? DEFAULT_CHECK_IN_LOCATION
                : request.location().trim());
        baggage.setUser(user);

        return baggageMapper.toResponse(baggageRepository.save(baggage));
    }

    @Override
    @Transactional(readOnly = true)
    public BaggageResponse getBaggageByClaimId(String claimId) {
        return baggageMapper.toResponse(findOrThrow(claimId));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BaggageResponse> getBaggageByUserId(String userId) {
        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException("User not found: " + userId);
        }
        return baggageRepository.findByUser_UserId(userId).stream()
                .map(baggageMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<BaggageResponse> searchBaggage(BaggageStatus status, String location, String userId, Pageable pageable) {
        return baggageRepository.findAll(BaggageSpecification.filter(status, location, userId), pageable)
                .map(baggageMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public BaggageStatus getBaggageStatus(String claimId) {
        return findOrThrow(claimId).getStatus();
    }

    @Override
    @Transactional
    public BaggageResponse updateStatus(String claimId, BaggageStatus newStatus) {
        Baggage baggage = findOrThrow(claimId);
        baggage.setStatus(newStatus);
        return baggageMapper.toResponse(baggageRepository.save(baggage));
    }

    @Override
    @Transactional(readOnly = true)
    public String getBaggageLocation(String claimId) {
        return findOrThrow(claimId).getLocation();
    }

    @Override
    @Transactional
    public BaggageResponse updateLocation(String claimId, String newLocation) {
        Baggage baggage = findOrThrow(claimId);
        baggage.setLocation(newLocation.trim());
        return baggageMapper.toResponse(baggageRepository.save(baggage));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<BaggageStatus, Long> getStatusSummary() {
        return baggageRepository.findAll().stream()
                .collect(Collectors.groupingBy(Baggage::getStatus, Collectors.counting()));
    }

    @Override
    @Transactional
    public void claimBaggage(String claimId) {
        Baggage baggage = findOrThrow(claimId);
        baggageRepository.delete(baggage);
    }

    private Baggage findOrThrow(String claimId) {
        return baggageRepository.findById(claimId)
                .orElseThrow(() -> new BaggageNotFoundException("Baggage not found: " + claimId));
    }
}