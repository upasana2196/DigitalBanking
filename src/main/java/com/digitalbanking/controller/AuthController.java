package com.digitalbanking.controller;

import com.digitalbanking.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final JwtUtil jwtUtil;

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/generate-token")
    public ResponseEntity<Map<String, String>> generateToken(@RequestBody Map<String, Object> req) {
        String customerId = (String) req.getOrDefault("sub", "123456789");
        @SuppressWarnings("unchecked")
        List<String> roles = (List<String>) req.getOrDefault("roles", Collections.singletonList("RETAIL_CUSTOMER"));
        String status = (String) req.getOrDefault("status", "ACTIVE");

        String token = jwtUtil.generateToken(customerId, roles, status);

        return ResponseEntity.ok(Collections.singletonMap("token", token));
    }
}

