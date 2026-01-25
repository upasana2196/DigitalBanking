package com.digitalbanking.service;

import com.digitalbanking.client.OtpVerificationClient;
import com.digitalbanking.dto.VerifyOtpResult;
import com.digitalbanking.entity.Receiver;
import com.digitalbanking.exception.InvalidReceiverStateException;
import com.digitalbanking.exception.OtpVerificationException;
import com.digitalbanking.exception.ResourceNotFoundException;
import com.digitalbanking.repository.ReceiverRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class VerificationService {

    private final ReceiverRepository receiverRepository;
    private final OtpVerificationClient otpVerificationClient;

    @Transactional
    public VerifyOtpResult verifyOtp(
            Long receiverId,
            Long customerId,
            Long otp) {

        // 1. Fetch receiver
        Receiver receiver = receiverRepository
                .findByReceiverIdAndCustomerId(receiverId, customerId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Receiver not found for customer"));

        // 2. Idempotency check
        if (receiver.getVerificationStatus().equals(Receiver.VerificationStatus.VERIFIED)){
            return new VerifyOtpResult(
                    Receiver.VerificationStatus.VERIFIED.name(),
                    "Receiver already verified");
        }

        // 3. Business validations
        if (receiver.getStatus().equals("DEACTIVATED")) {
            throw new InvalidReceiverStateException(
                    "Receiver is deactivated");
        }

        // 4. Call OTP service
        boolean otpValid = otpVerificationClient.verifyOtp(
                new OtpVerificationClient.OtpVerificationRequest(
                        customerId,
                        receiverId,
                        otp
                )
        );

        if (!otpValid) {
            receiver.setVerificationStatus(String.valueOf(Receiver.VerificationStatus.FAILED));
            receiverRepository.save(receiver);
            throw new OtpVerificationException("Invalid or expired OTP");
        }

        // 5. Update receiver state
        receiver.setVerificationStatus(String.valueOf(Receiver.VerificationStatus.VERIFIED));
        receiver.setVerifiedAt(LocalDateTime.now());
        receiver.setStatus(String.valueOf(Receiver.Status.ACTIVE));

        receiverRepository.save(receiver);

        return new VerifyOtpResult(
                Receiver.VerificationStatus.VERIFIED.name(),
                "Receiver verified successfully");
    }
}

