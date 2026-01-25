package com.digitalbanking.producer;

import com.digitalbanking.event.ReceiverAddedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

/**
 * NotificationProducer posts the ReceiverAddedEvent to an external mock OTP REST endpoint.
 * This removes Kafka from the local dev flow: addReceiver -> NotificationProducer -> mock OTP endpoint
 */
@Component
@Slf4j
public class NotificationProducer {

    private final RestTemplate restTemplate = new RestTemplate();

    @Value("${otp.service.url:http://localhost:9090}")
    private String otpServiceUrl;

    private static final String DEFAULT_PATH = "/otp/request";

    public NotificationProducer() {
    }

    /**
     * Deliver event to external mock OTP REST endpoint (synchronous HTTP POST)
     */
    public void sendReceiverAddedEvent(ReceiverAddedEvent event) {
        String url = otpServiceUrl + DEFAULT_PATH;
        try {
            log.info("Posting ReceiverOtpRequestedEvent to mock OTP endpoint: {} for eventId: {}",
                    url, event != null ? event.getEventId() : "<null>");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<ReceiverAddedEvent> request = new HttpEntity<>(event, headers);

            ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);

            log.info("Mock OTP endpoint responded with status: {} for eventId: {}",
                    response.getStatusCodeValue(), event != null ? event.getEventId() : "<null>");

        } catch (Exception ex) {
            // Log and continue - notifications are non-critical for the main transaction
            log.error("Failed to call mock OTP endpoint {} for eventId: {}. Error: {}",
                    url, event != null ? event.getEventId() : "<null>", ex.getMessage(), ex);
        }
    }
}
