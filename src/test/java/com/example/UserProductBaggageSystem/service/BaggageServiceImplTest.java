package com.example.UserProductBaggageSystem.service;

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
import com.example.UserProductBaggageSystem.service.impl.BaggageServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BaggageServiceImplTest {

    @Mock
    private BaggageRepository baggageRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private BaggageMapper baggageMapper;

    @InjectMocks
    private BaggageServiceImpl baggageService;

    private User sampleUser;
    private Baggage sampleBaggage;
    private BaggageResponse sampleResponse;

    @BeforeEach
    void setUp() {
        sampleUser = new User();
        sampleUser.setUserId("USR-12345678");
        sampleUser.setFirstName("Nirmalendu");
        sampleUser.setLastName("Sarma");
        sampleUser.setEmail("nirmalendu.sarma@gmail.com");

        sampleBaggage = new Baggage();
        sampleBaggage.setClaimId("BAG-AAA11111");
        sampleBaggage.setLocation("Check-in Area");
        sampleBaggage.setStatus(BaggageStatus.CHECKED_IN);
        sampleBaggage.setUser(sampleUser);

        sampleResponse = new BaggageResponse(
                "BAG-AAA11111", "Check-in Area", BaggageStatus.CHECKED_IN, "USR-12345678"
        );
    }

    @Test
    void checkInBaggage_shouldDefaultLocationWhenBlank() {
        CheckInBaggageRequest request = new CheckInBaggageRequest("USR-12345678", "   ");

        when(userRepository.findById("USR-12345678")).thenReturn(Optional.of(sampleUser));
        when(baggageRepository.save(any(Baggage.class))).thenAnswer(inv -> inv.getArgument(0));
        when(baggageMapper.toResponse(any(Baggage.class))).thenReturn(sampleResponse);

        baggageService.checkInBaggage(request);

        ArgumentCaptor<Baggage> captor = ArgumentCaptor.forClass(Baggage.class);
        verify(baggageRepository).save(captor.capture());

        Baggage saved = captor.getValue();
        assertEquals("Check-in Area", saved.getLocation());
        assertEquals(BaggageStatus.CHECKED_IN, saved.getStatus());
        assertTrue(saved.getClaimId().startsWith("BAG-"));
        assertEquals("USR-12345678", saved.getUser().getUserId());
        assertEquals("Nirmalendu", saved.getUser().getFirstName());
    }

    @Test
    void checkInBaggage_shouldThrowWhenUserMissing() {
        CheckInBaggageRequest request = new CheckInBaggageRequest("USR-MISSING", "Gate 4");
        when(userRepository.findById("USR-MISSING")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> baggageService.checkInBaggage(request));
        verify(baggageRepository, never()).save(any());
    }

    @Test
    void getBaggageByClaimId_shouldReturnBaggageWhenFound() {
        when(baggageRepository.findById("BAG-AAA11111")).thenReturn(Optional.of(sampleBaggage));
        when(baggageMapper.toResponse(sampleBaggage)).thenReturn(sampleResponse);

        BaggageResponse result = baggageService.getBaggageByClaimId("BAG-AAA11111");

        assertEquals("BAG-AAA11111", result.claimId());
        assertEquals(BaggageStatus.CHECKED_IN, result.status());
    }

    @Test
    void getBaggageByClaimId_shouldThrowWhenNotFound() {
        when(baggageRepository.findById("BAG-INVALID")).thenReturn(Optional.empty());

        assertThrows(BaggageNotFoundException.class, () -> baggageService.getBaggageByClaimId("BAG-INVALID"));
    }

    @Test
    void getBaggageByUserId_shouldReturnListWhenUserExists() {
        when(userRepository.existsById("USR-12345678")).thenReturn(true);
        when(baggageRepository.findByUser_UserId("USR-12345678")).thenReturn(List.of(sampleBaggage));
        when(baggageMapper.toResponse(sampleBaggage)).thenReturn(sampleResponse);

        List<BaggageResponse> results = baggageService.getBaggageByUserId("USR-12345678");

        assertEquals(1, results.size());
        assertEquals("USR-12345678", results.get(0).userId());
    }

    @Test
    void updateStatus_shouldChangeStatusAndSave() {
        when(baggageRepository.findById("BAG-AAA11111")).thenReturn(Optional.of(sampleBaggage));
        when(baggageRepository.save(sampleBaggage)).thenReturn(sampleBaggage);
        when(baggageMapper.toResponse(sampleBaggage)).thenReturn(
                new BaggageResponse("BAG-AAA11111", "Check-in Area", BaggageStatus.IN_TRANSIT, "USR-12345678")
        );

        BaggageResponse result = baggageService.updateStatus("BAG-AAA11111", BaggageStatus.IN_TRANSIT);

        assertEquals(BaggageStatus.IN_TRANSIT, result.status());
        assertEquals(BaggageStatus.IN_TRANSIT, sampleBaggage.getStatus());
        verify(baggageRepository).save(sampleBaggage);
    }

    @Test
    void updateLocation_shouldChangeLocationAndSave() {
        when(baggageRepository.findById("BAG-AAA11111")).thenReturn(Optional.of(sampleBaggage));
        when(baggageRepository.save(sampleBaggage)).thenReturn(sampleBaggage);
        when(baggageMapper.toResponse(sampleBaggage)).thenReturn(
                new BaggageResponse("BAG-AAA11111", "Terminal 2", BaggageStatus.CHECKED_IN, "USR-12345678")
        );

        BaggageResponse result = baggageService.updateLocation("BAG-AAA11111", "  Terminal 2  ");

        assertEquals("Terminal 2", sampleBaggage.getLocation());
        assertEquals("Terminal 2", result.location());
        verify(baggageRepository).save(sampleBaggage);
    }

    @Test
    void getStatusSummary_shouldGroupCountsByStatus() {
        Baggage inTransit = new Baggage();
        inTransit.setClaimId("BAG-BBB22222");
        inTransit.setStatus(BaggageStatus.IN_TRANSIT);

        Baggage checkedIn2 = new Baggage();
        checkedIn2.setClaimId("BAG-CCC33333");
        checkedIn2.setStatus(BaggageStatus.CHECKED_IN);

        when(baggageRepository.findAll()).thenReturn(List.of(sampleBaggage, checkedIn2, inTransit));

        Map<BaggageStatus, Long> summary = baggageService.getStatusSummary();

        assertEquals(2L, summary.get(BaggageStatus.CHECKED_IN));
        assertEquals(1L, summary.get(BaggageStatus.IN_TRANSIT));
    }

    @Test
    void claimBaggage_shouldDeleteWhenFound() {
        when(baggageRepository.findById("BAG-AAA11111")).thenReturn(Optional.of(sampleBaggage));

        baggageService.claimBaggage("BAG-AAA11111");

        verify(baggageRepository).delete(sampleBaggage);
    }

    @Test
    void claimBaggage_shouldThrowWhenNotFound() {
        when(baggageRepository.findById("BAG-INVALID")).thenReturn(Optional.empty());

        assertThrows(BaggageNotFoundException.class, () -> baggageService.claimBaggage("BAG-INVALID"));
        verify(baggageRepository, never()).delete(any(Baggage.class));
    }
}