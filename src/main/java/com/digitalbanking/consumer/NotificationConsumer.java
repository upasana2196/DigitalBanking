/*
package com.digitalbanking.consumer;

import com.digitalbanking.event.ReceiverAddedEvent;
import com.digitalbanking.entity.Receiver;
import com.digitalbanking.repository.ReceiverRepository;
import com.digitalbanking.service.MockNotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

*/
/**
 * Mock Consumer to process receiver events (mock flow)
 * Simulates OTP verification and updates receiver status
 *//*

@Component
@Slf4j
public class NotificationConsumer {

    private final ReceiverRepository receiverRepository;
    private final MockNotificationService mockNotificationService;

    public NotificationConsumer(ReceiverRepository receiverRepository, MockNotificationService mockNotificationService) {
        this.receiverRepository = receiverRepository;
        this.mockNotificationService = mockNotificationService;
    }

    */
/**
     * Handle receiver OTP requested events (callable directly in mock flow)
     *//*

    public void handleReceiverOtpRequestedEvent(ReceiverAddedEvent event) {
        log.info("========================================");
        log.info("Mock Notification Consumer - Processing Event");
        log.info("EventId: {}", event.getEventId());
        log.info("EventType: {}", event.getEventType());
        log.info("CustomerId: {}", event.getCustomer().getCustomerId());
        log.info("Channel: {}", event.getCustomer().getChannel());
        log.info("ReceiverId: {}", event.getReceiver().getReceiverId());
        log.info("Purpose: {}", event.getOtpContext().getPurpose());
        log.info("========================================");

        try {
            // Step 1: Mock OTP sending via notification service
            mockNotificationService.sendOtpNotification(event);

            // Step 2: Simulate async processing delay
            Thread.sleep(1000);

            // Step 3: Mock OTP verification
            boolean otpVerified = mockOtpVerification(event);

            // Step 4: Update receiver status based on verification result
            if (otpVerified) {
                updateReceiverStatus(event);
            } else {
                log.warn("Mock OTP verification failed for receiverId: {}", event.getReceiver().getReceiverId());
            }

        } catch (Exception e) {
            log.error("Error processing RECEIVER_OTP_REQUESTED event: {}", e.getMessage(), e);
        }
    }

    */
/**
     * Mock OTP verification - simulates the OTP verification process
     *//*

    private boolean mockOtpVerification(ReceiverAddedEvent event) {
        log.info("--- Mock OTP Verification ---");
        log.info("ReceiverId: {}", event.getReceiver().getReceiverId());

        try {
            // Simulate verification delay
            Thread.sleep(500);

            // Mock: Verify OTP 123456 (hardcoded for testing)
            boolean isValid = mockNotificationService.mockVerifyOtp(
                    event.getCustomer().getCustomerId(),
                    "123456"
            );

            if (isValid) {
                log.info("✓ Mock OTP verified successfully for receiverId: {}",
                        event.getReceiver().getReceiverId());
            }

            return isValid;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.error("Mock OTP verification interrupted: {}", e.getMessage());
            return false;
        }
    }

    */
/**
     * Update receiver status to ACTIVE and VERIFIED
     *//*

    private void updateReceiverStatus(ReceiverAddedEvent event) {
        try {
            String receiverIdStr = event.getReceiver().getReceiverId();

            receiverRepository.findAll().stream()
                    .filter(r -> r.getReceiverId().toString().equals(receiverIdStr))
                    .findFirst()
                    .ifPresentOrElse(
                            receiver -> {
                                log.info("--- Updating Receiver Status ---");
                                log.info("ReceiverId: {}", receiver.getReceiverId());
                                log.info("Previous Status: {} | {}", receiver.getStatus(), receiver.getVerificationStatus());

                                receiver.setStatus("ACTIVE");
                                receiver.setVerificationStatus(String.valueOf(Receiver.VerificationStatus.VERIFIED));
                                receiver.setVerifiedAt(LocalDateTime.now());

                                receiverRepository.save(receiver);

                                log.info("✓ Receiver Status Updated");
                                log.info("New Status: {} | {}", receiver.getStatus(), receiver.getVerificationStatus());
                                log.info("Verified At: {}", receiver.getVerifiedAt());
                            },
                            () -> log.warn("✗ Receiver not found with UUID: {}", receiverIdStr)
                    );
        } catch (Exception e) {
            log.error("Error updating receiver status: {}", e.getMessage(), e);
        }
    }
}
*/
