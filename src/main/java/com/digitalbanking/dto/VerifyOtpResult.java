package com.digitalbanking.dto;

public record VerifyOtpResult(
        String verificationStatus,
        String message
) {}
