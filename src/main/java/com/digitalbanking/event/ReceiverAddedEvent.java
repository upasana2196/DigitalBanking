package com.digitalbanking.event;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Event published when receiver OTP is requested (RECEIVER_OTP_REQUESTED)
 * Structure:
 * {
 *   "eventId": "...",
 *   "eventType": "RECEIVER_OTP_REQUESTED",
 *   "timestamp": "...",
 *   "customer": { "customerId": "...", "channel": "..." },
 *   "receiver": { "receiverId": "..." },
 *   "otpContext": { "purpose": "...", "referenceId": "...", "expirySeconds": 300, "maxAttempts": 3 }
 * }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReceiverAddedEvent {

    @JsonProperty("eventId")
    private String eventId;

    @JsonProperty("eventType")
    private String eventType;

    @JsonProperty("timestamp")
    private LocalDateTime timestamp;

    @JsonProperty("customer")
    private CustomerContext customer;

    @JsonProperty("receiver")
    private ReceiverContext receiver;

    @JsonProperty("otpContext")
    private OtpContext otpContext;

    /**
     * Customer context information
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class CustomerContext {
        @JsonProperty("customerId")
        private String customerId;

        @JsonProperty("channel")
        private String channel;
    }

    /**
     * Receiver context information
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReceiverContext {
        @JsonProperty("receiverId")
        private String receiverId;
    }

    /**
     * OTP context information for verification
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class OtpContext {
        @JsonProperty("purpose")
        private String purpose;

        @JsonProperty("referenceId")
        private String referenceId;

        @JsonProperty("expirySeconds")
        private Integer expirySeconds;

        @JsonProperty("maxAttempts")
        private Integer maxAttempts;
    }
}

