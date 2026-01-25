package com.digitalbanking.dto;

public record VerifyOtpResponse(
        Long receiverId,
        String verificationStatus,
        String message
) {}
