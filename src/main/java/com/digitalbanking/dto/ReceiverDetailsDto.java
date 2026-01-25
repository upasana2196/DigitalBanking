package com.digitalbanking.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReceiverDetailsDto {

    @JsonProperty("receiverId")
    private Long receiverId;

    @JsonProperty("customerId")
    private Long customerId;

    @JsonProperty("receiverName")
    private String receiverName;

    @JsonProperty("bankCode")
    private String bankCode;

    @JsonProperty("accountNumber")
    private String accountNumber;

    @JsonProperty("ifsc")
    private String ifsc;

    @JsonProperty("status")
    private String status;
}

