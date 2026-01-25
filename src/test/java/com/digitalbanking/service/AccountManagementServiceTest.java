package com.digitalbanking.service;

import com.digitalbanking.client.OtpVerificationClient;
import com.digitalbanking.dto.*;
import com.digitalbanking.entity.Receiver;
import com.digitalbanking.exception.ResourceNotFoundException;
import com.digitalbanking.repository.ReceiverRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountManagementServiceTest {

    @Mock
    private ReceiverRepository receiverRepository;

    @Mock
    private OtpVerificationClient otpVerificationClient;

    @InjectMocks
    private AccountManagementService accountManagementService;

    @BeforeEach
    void setupSecurityContext() {
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken("100", null);

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    // -------------------- addReceiver --------------------

    @Test
    void addReceiver_success() {
        AddReceiverRequest request = new AddReceiverRequest(
                "John",
                "HDFC",
                "1234567890",
                "HDFC0001234"
        );

        Receiver savedReceiver = Receiver.builder()
                .receiverId(1L)
                .customerId(100L)
                .receiverName("John")
                .bankCode("HDFC")
                .accountNumber("1234567890")
                .ifsc("HDFC0001234")
                .status("INACTIVE")
                .verificationStatus("PENDING")
                .build();

        when(receiverRepository.save(any(Receiver.class)))
                .thenReturn(savedReceiver);

        doNothing().when(otpVerificationClient).requestOtp(any(OtpRequest.class));

        ReceiverResponse response = accountManagementService.addReceiver(request);

        assertNotNull(response);
        assertEquals(1L, response.getReceiverId());
        assertEquals("INACTIVE", response.getStatus());
        assertEquals("VERIFY_OTP", response.getNextAction());

        verify(receiverRepository).save(any(Receiver.class));
        verify(otpVerificationClient).requestOtp(any(OtpRequest.class));
    }

    @Test
    void addReceiver_otpFailure_shouldNotRollback() {
        AddReceiverRequest request = new AddReceiverRequest(
                "John",
                "HDFC",
                "1234567890",
                "HDFC0001234"
        );

        Receiver savedReceiver = Receiver.builder()
                .receiverId(1L)
                .customerId(100L)
                .status("INACTIVE")
                .verificationStatus("PENDING")
                .build();

        when(receiverRepository.save(any()))
                .thenReturn(savedReceiver);

        doThrow(new RuntimeException("OTP service down"))
                .when(otpVerificationClient).requestOtp(any());

        ReceiverResponse response = accountManagementService.addReceiver(request);

        assertNotNull(response);
        assertEquals(1L, response.getReceiverId());

        verify(receiverRepository).save(any());
        verify(otpVerificationClient).requestOtp(any());
    }

    // -------------------- deactivateReceiver --------------------

    @Test
    void deactivateReceiver_success() {
        Receiver receiver = Receiver.builder()
                .receiverId(1L)
                .status("ACTIVE")
                .build();

        when(receiverRepository.findById(1L))
                .thenReturn(Optional.of(receiver));
        when(receiverRepository.save(any()))
                .thenReturn(receiver);

        ReceiverResponse response = accountManagementService.deactivateReceiver(1L);

        assertEquals("INACTIVE", response.getStatus());
        verify(receiverRepository).save(receiver);
    }

    @Test
    void deactivateReceiver_notFound() {
        when(receiverRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> accountManagementService.deactivateReceiver(1L));
    }

    // -------------------- deleteReceiver --------------------

    @Test
    void deleteReceiver_success() {
        Receiver receiver = Receiver.builder().receiverId(1L).build();

        when(receiverRepository.findById(1L))
                .thenReturn(Optional.of(receiver));

        doNothing().when(receiverRepository).delete(receiver);

        accountManagementService.deleteReceiver(1L);

        verify(receiverRepository).delete(receiver);
    }

    @Test
    void deleteReceiver_notFound() {
        when(receiverRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> accountManagementService.deleteReceiver(1L));
    }

    // -------------------- fetchReceiverList --------------------

    @Test
    void fetchReceiverList_success() {
        Receiver receiver = Receiver.builder()
                .receiverId(1L)
                .customerId(100L)
                .receiverName("John")
                .build();

        when(receiverRepository.findByCustomerId(100L))
                .thenReturn(List.of(receiver));

        List<ReceiverDetailsDto> result =
                accountManagementService.fetchReceiverList(100L);

        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getReceiverId());
    }

    // -------------------- fetchActiveReceivers --------------------

    @Test
    void fetchActiveReceivers_success() {
        when(receiverRepository.findActiveReceiversByCustomerId(100L))
                .thenReturn(List.of());

        List<ReceiverDetailsDto> result =
                accountManagementService.fetchActiveReceivers(100L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    // -------------------- getReceiverById --------------------

    @Test
    void getReceiverById_success() {
        Receiver receiver = Receiver.builder()
                .receiverId(1L)
                .customerId(100L)
                .receiverName("John")
                .build();

        when(receiverRepository.findById(1L))
                .thenReturn(Optional.of(receiver));

        ReceiverDetailsDto dto =
                accountManagementService.getReceiverById(1L);

        assertEquals(1L, dto.getReceiverId());
    }

    @Test
    void getReceiverById_notFound() {
        when(receiverRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> accountManagementService.getReceiverById(1L));
    }

    // -------------------- getAllReceivers --------------------

    @Test
    void getAllReceivers_success() {
        when(receiverRepository.findAll())
                .thenReturn(List.of());

        List<ReceiverDetailsDto> result =
                accountManagementService.getAllReceivers();

        assertNotNull(result);
        verify(receiverRepository).findAll();
    }
}

