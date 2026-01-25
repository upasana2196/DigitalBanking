package com.digitalbanking.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddReceiverRequest {

    @NotBlank(message = "Receiver name is required")
    @JsonProperty("receiverName")
    private String receiverName;

    @NotBlank(message = "Bank code is required")
    @JsonProperty("bankCode")
    private String bankCode;

    @NotBlank(message = "Account number is required")
    @JsonProperty("accountNumber")
    private String accountNumber;

    @NotBlank(message = "IFSC code is required")
    @JsonProperty("ifsc")
    private String ifsc;
}

