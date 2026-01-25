package com.digitalbanking.client;

import com.digitalbanking.dto.OtpRequest;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * OTP Verification Client for external OTP service
 */
@FeignClient(name = "otp-service", url = "${otp.service.url:http://localhost:9090}")
@Profile("!local")
public interface OtpVerificationClient {

    @PostMapping("/otp/verify")
    Boolean verifyOtp(@RequestBody OtpVerificationRequest request);

    @PostMapping("/api/v1/otp/request")
    void requestOtp(@RequestBody OtpRequest request);

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    class OtpVerificationRequest {
        private Long receiverId;
        private Long otp;
        private Long customerId;

    }

    @Data
    class OtpVerificationResponse {
        private boolean success;
        private String message;
        private Long receiverId;
        private String status;
    }

}

