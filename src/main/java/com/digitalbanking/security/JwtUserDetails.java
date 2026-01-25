package com.digitalbanking.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JwtUserDetails implements Serializable {
    private static final long serialVersionUID = 1L;

    private String customerId;
    private List<String> roles;
    private String status;
}

