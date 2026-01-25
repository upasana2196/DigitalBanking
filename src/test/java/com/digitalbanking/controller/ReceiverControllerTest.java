package com.digitalbanking.controller;

import com.digitalbanking.dto.*;
import com.digitalbanking.security.JwtAuthenticationFilter;
import com.digitalbanking.service.AccountManagementService;
import com.digitalbanking.service.VerificationService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(
        controllers = ReceiverController.class,
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = JwtAuthenticationFilter.class
        )
)
@AutoConfigureMockMvc(addFilters = false)
class ReceiverControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private AccountManagementService accountManagementService;

    @MockBean
    private VerificationService verificationService;

    @Test
    void addReceiver_success() throws Exception {
        AddReceiverRequest request = new AddReceiverRequest(
                "John",
                "HDFC",
                "1234567890",
                "HDFC0001234"
        );

        ReceiverResponse response = new ReceiverResponse(
                1L,
                "INACTIVE",
                "Receiver added successfully. OTP verification required.",
                "VERIFY_OTP"
        );

        Mockito.when(accountManagementService.addReceiver(Mockito.any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/v1/receivers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.receiverId").value(1))
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    void verifyOtp_success() throws Exception {
        VerifyOtpRequest request = new VerifyOtpRequest("123456");

        VerifyOtpResult result = new VerifyOtpResult(
                "VERIFIED",
                "OTP verified successfully"
        );

        Mockito.when(verificationService.verifyOtp(
                Mockito.eq(1L),
                Mockito.eq(100L),
                Mockito.eq(123456L)
        )).thenReturn(result);

        mockMvc.perform(post("/api/v1/receivers/1/verify-otp")
                        .param("Customer-Id", "100")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verificationStatus").value("VERIFIED"));
    }

    @Test
    void deactivateReceiver_success() throws Exception {
        ReceiverResponse response = new ReceiverResponse(
                1L,
                "INACTIVE",
                "Receiver deactivated",
                null
        );

        Mockito.when(accountManagementService.deactivateReceiver(1L))
                .thenReturn(response);

        mockMvc.perform(patch("/api/v1/receivers/1/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("INACTIVE"));
    }

    @Test
    void deleteReceiver_success() throws Exception {
        Mockito.doNothing().when(accountManagementService).deleteReceiver(1L);

        mockMvc.perform(delete("/api/v1/receivers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message")
                        .value("Receiver deleted successfully"));
    }

    @Test
    void fetchReceiverList_success() throws Exception {
        ReceiverDetailsDto dto = ReceiverDetailsDto.builder()
                .receiverId(1L)
                .receiverName("John")
                .status("ACTIVE")
                .build();

        Mockito.when(accountManagementService.fetchReceiverList(100L))
                .thenReturn(List.of(dto));

        mockMvc.perform(get("/api/v1/receivers/account/100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].receiverId").value(1));
    }

    @Test
    void fetchActiveReceivers_success() throws Exception {
        Mockito.when(accountManagementService.fetchActiveReceivers(100L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/receivers/account/100/active"))
                .andExpect(status().isOk());
    }

    @Test
    void getReceiverById_success() throws Exception {
        ReceiverDetailsDto dto = ReceiverDetailsDto.builder()
                .receiverId(1L)
                .receiverName("John")
                .status("ACTIVE")
                .build();

        Mockito.when(accountManagementService.getReceiverById(1L))
                .thenReturn(dto);

        mockMvc.perform(get("/api/v1/receivers/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.receiverId").value(1));
    }

    @Test
    void getAllReceivers_success() throws Exception {
        Mockito.when(accountManagementService.getAllReceivers())
                .thenReturn(List.of());

        mockMvc.perform(get("/api/v1/receivers"))
                .andExpect(status().isOk());
    }
}

