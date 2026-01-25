package com.digitalbanking.client;

import com.digitalbanking.dto.OtpRequest;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("local")
public class MockOtpVerificationClient implements OtpVerificationClient {

    @Override
    public Boolean verifyOtp(OtpVerificationRequest request) {
        // Simple mock logic
        return "123456".equals(request.getOtp())
                || request.getOtp() != null;
    }

    @Override
    public void requestOtp(OtpRequest request) {

    }
}

