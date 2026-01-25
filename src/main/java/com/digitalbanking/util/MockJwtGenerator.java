package com.digitalbanking.util;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Utility class to generate mock JWT tokens for local testing
 * This is useful for manual testing with tools like Postman or curl
 */
public class MockJwtGenerator {

    private static final String SECRET = "MySecretKeyForDigitalBankingApplicationWhichIsAtLeast256BitsLong!";
    private static final long EXPIRATION_TIME = 3600000; // 1 hour

    /**
     * Generate a mock JWT token with default customer details
     *
     * @return JWT token string
     */
    public static String generateDefaultToken() {
        return generateToken("123456789", Arrays.asList("RETAIL_CUSTOMER"), "ACTIVE");
    }

    /**
     * Generate a mock JWT token with custom customer details
     *
     * @param customerId The customer ID (sub claim)
     * @param roles List of roles
     * @param status Customer status
     * @return JWT token string
     */
    public static String generateToken(String customerId, java.util.List<String> roles, String status) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);
        claims.put("status", status);

        SecretKey key = Keys.hmacShaKeyFor(SECRET.getBytes(StandardCharsets.UTF_8));
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + EXPIRATION_TIME);

        return Jwts.builder()
                .claims(claims)
                .subject(customerId)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Main method to print token for manual testing
     */
    public static void main(String[] args) {
        System.out.println("=== Mock JWT Token Generator ===\n");

        // Generate default token
        String defaultToken = generateDefaultToken();
        System.out.println("Default Token (customerId: 123456789):");
        System.out.println(defaultToken);
        System.out.println("\n");

        // Generate custom tokens
        String customToken1 = generateToken("456789123", Arrays.asList("RETAIL_CUSTOMER", "PREMIUM"), "ACTIVE");
        System.out.println("Custom Token (customerId: 456789123, Premium):");
        System.out.println(customToken1);
        System.out.println("\n");

        String customToken2 = generateToken("789123456", Arrays.asList("CORPORATE_CUSTOMER"), "ACTIVE");
        System.out.println("Custom Token (customerId: 789123456, Corporate):");
        System.out.println(customToken2);
        System.out.println("\n");

        System.out.println("=== Usage ===");
        System.out.println("Add to Authorization header:");
        System.out.println("Authorization: Bearer " + defaultToken);
    }
}

