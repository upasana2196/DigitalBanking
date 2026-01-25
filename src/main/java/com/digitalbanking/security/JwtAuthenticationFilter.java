package com.digitalbanking.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Component
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    @Autowired
    private JwtUtil jwtUtil;

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            String token = extractTokenFromRequest(request);

            log.debug("Processing request to: {} {}", request.getMethod(), request.getRequestURI());
            log.debug("Token extracted: {}", token != null ? "Yes (length: " + token.length() + ")" : "No");

            if (token != null) {
                log.debug("Validating token...");
                if (jwtUtil.validateToken(token)) {
                    String customerId = jwtUtil.extractCustomerId(token);
                    List<String> roles = jwtUtil.extractRoles(token);
                    String status = jwtUtil.extractStatus(token);

                    log.info("JWT validated for customerId: {}, roles: {}, status: {}", customerId, roles, status);

                    // Create authorities from roles
                    List<SimpleGrantedAuthority> authorities = roles.stream()
                            .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                            .collect(Collectors.toList());

                    // Set authentication in security context
                    UsernamePasswordAuthenticationToken authentication =
                            new UsernamePasswordAuthenticationToken(customerId, null, authorities);
                    authentication.setDetails(new JwtUserDetails(customerId, roles, status));

                    SecurityContextHolder.getContext().setAuthentication(authentication);
                    log.debug("SecurityContext set with customerId: {} and authorities: {}", customerId, authorities);
                } else {
                    log.warn("Token validation failed for token: {}", token.substring(0, Math.min(20, token.length())) + "...");
                }
            } else {
                log.debug("No token found in Authorization header");
            }
        } catch (Exception e) {
            log.error("Error processing JWT token", e);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Extract JWT token from Authorization header
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String authorizationHeader = request.getHeader(AUTHORIZATION_HEADER);

        if (authorizationHeader != null && authorizationHeader.startsWith(BEARER_PREFIX)) {
            return authorizationHeader.substring(BEARER_PREFIX.length());
        }

        return null;
    }
}

