package com.digitalbanking.dto;

public record NotificationRequest(
        String customerId,
        String eventType,
        String referenceId,
        String channel
) {}

