package com.digitalbanking.config;

import org.springframework.context.annotation.Configuration;

/**
 * Kafka is disabled for local/mock development. This placeholder keeps the configuration class present
 * to avoid startup errors when Kafka is intentionally removed.
 */
@Configuration
public class KafkaConfig {
    // Intentionally left blank for mock-only local development
}
