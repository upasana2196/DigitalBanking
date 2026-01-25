package com.digitalbanking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record VerifyOtpRequest(
        @NotBlank
        @Size(min = 6, max = 6)
        String otp
) {}
