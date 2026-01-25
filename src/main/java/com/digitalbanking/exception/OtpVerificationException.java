package com.digitalbanking.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class OtpVerificationException extends RuntimeException {

    public OtpVerificationException(String message) {
        super(message);
    }

    public OtpVerificationException(
            String receiverId,
            String reason) {

        super(String.format(
                "OTP verification failed for receiver [%s]: %s",
                receiverId, reason));
    }
}

