package com.digitalbanking.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class OtpRequest {

    private String customerId;
    private String referenceId; // receiverId
    private String purpose;     // ADD_RECEIVER
    private String channel;     // MOBILE / EMAIL
    private int expirySeconds;
}
