package com.digitalbanking.controller;

import com.digitalbanking.dto.*;
import com.digitalbanking.service.AccountManagementService;
import com.digitalbanking.service.VerificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/receivers")
@Slf4j
@Tag(name = "Receiver Management", description = "APIs for managing bank receivers")
public class ReceiverController {

    private final AccountManagementService accountManagementService;
    private final VerificationService verificationService;

    public ReceiverController(AccountManagementService accountManagementService, VerificationService verificationService) {
        this.accountManagementService = accountManagementService;
        this.verificationService = verificationService;
    }

    /**
     * POST /api/v1/receivers
     * Add a new receiver
     */
    @PostMapping
    @Operation(summary = "Add a new receiver",
               description = "Creates a new receiver for the specified account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Receiver created successfully",
                     content = @Content(schema = @Schema(implementation = ReceiverResponse.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request parameters"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ReceiverResponse> addReceiver(@Valid @RequestBody AddReceiverRequest request) {
        log.info("Received request to add receiver");
        ReceiverResponse response = accountManagementService.addReceiver(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @PostMapping("/{receiverId}/verify-otp")
    public ResponseEntity<VerifyOtpResponse> verifyOtp(
            @PathVariable Long receiverId,
            @Valid @RequestBody VerifyOtpRequest request,
            @RequestParam("Customer-Id") String customerId) {

        VerifyOtpResult result = verificationService.verifyOtp(
                receiverId,
                Long.valueOf(customerId),
                Long.valueOf(request.otp())
        );

        return ResponseEntity.ok(
                new VerifyOtpResponse(
                        receiverId,
                        result.verificationStatus(),
                        result.message()
                )
        );
    }

    /**
     * PATCH /api/v1/receivers/{receiverId}/deactivate
     * Deactivate a receiver
     */
    @PatchMapping("/{receiverId}/deactivate")
    @Operation(summary = "Deactivate a receiver",
               description = "Sets the receiver status to INACTIVE")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Receiver deactivated successfully",
                     content = @Content(schema = @Schema(implementation = ReceiverResponse.class))),
        @ApiResponse(responseCode = "404", description = "Receiver not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ReceiverResponse> deactivateReceiver(
            @Parameter(description = "ID of the receiver to deactivate")
            @PathVariable Long receiverId) {
        log.info("Received request to deactivate receiver with receiverId: {}", receiverId);
        ReceiverResponse response = accountManagementService.deactivateReceiver(receiverId);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * DELETE /api/v1/receivers/{receiverId}
     * Delete a receiver
     */
    @DeleteMapping("/{receiverId}")
    @Operation(summary = "Delete a receiver",
               description = "Permanently removes a receiver from the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Receiver deleted successfully",
                     content = @Content(schema = @Schema(implementation = DeleteReceiverResponse.class))),
        @ApiResponse(responseCode = "404", description = "Receiver not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<DeleteReceiverResponse> deleteReceiver(
            @Parameter(description = "ID of the receiver to delete")
            @PathVariable Long receiverId) {
        log.info("Received request to delete receiver with receiverId: {}", receiverId);
        accountManagementService.deleteReceiver(receiverId);
        DeleteReceiverResponse response = DeleteReceiverResponse.builder()
                .message("Receiver deleted successfully")
                .build();
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    /**
     * GET /api/v1/receivers/account/{customerId}
     * Fetch all receivers for an account
     */
    @GetMapping("/account/{customerId}")
    @Operation(summary = "Fetch all receivers for an account",
               description = "Retrieves a list of all receivers (active and inactive) for the specified account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of receivers retrieved successfully",
                     content = @Content(schema = @Schema(implementation = ReceiverDetailsDto.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<ReceiverDetailsDto>> fetchReceiverList(
            @Parameter(description = "Account ID")
            @PathVariable Long customerId) {
        log.info("Received request to fetch receivers for customerId: {}", customerId);
        List<ReceiverDetailsDto> receivers = accountManagementService.fetchReceiverList(customerId);
        return new ResponseEntity<>(receivers, HttpStatus.OK);
    }

    /**
     * GET /api/v1/receivers/account/{customerId}/active
     * Fetch active receivers for an account
     */
    @GetMapping("/account/{customerId}/active")
    @Operation(summary = "Fetch active receivers for an account",
               description = "Retrieves a list of only active receivers for the specified account")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of active receivers retrieved successfully",
                     content = @Content(schema = @Schema(implementation = ReceiverDetailsDto.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<ReceiverDetailsDto>> fetchActiveReceivers(
            @Parameter(description = "Account ID")
            @PathVariable Long customerId) {
        log.info("Received request to fetch active receivers for customerId: {}", customerId);
        List<ReceiverDetailsDto> receivers = accountManagementService.fetchActiveReceivers(customerId);
        return new ResponseEntity<>(receivers, HttpStatus.OK);
    }

    /**
     * GET /api/v1/receivers/{receiverId}
     * Get receiver details
     */
    @GetMapping("/{receiverId}")
    @Operation(summary = "Get receiver details",
               description = "Retrieves detailed information about a specific receiver")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Receiver details retrieved successfully",
                     content = @Content(schema = @Schema(implementation = ReceiverDetailsDto.class))),
        @ApiResponse(responseCode = "404", description = "Receiver not found"),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<ReceiverDetailsDto> getReceiverById(
            @Parameter(description = "Receiver ID")
            @PathVariable Long receiverId) {
        log.info("Received request to fetch receiver with receiverId: {}", receiverId);
        ReceiverDetailsDto receiver = accountManagementService.getReceiverById(receiverId);
        return new ResponseEntity<>(receiver, HttpStatus.OK);
    }

    /**
     * GET /api/v1/receivers
     * Get all receivers in the system
     */
    @GetMapping
    @Operation(summary = "Get all receivers",
               description = "Retrieves a list of all receivers in the system")
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "List of all receivers retrieved successfully",
                     content = @Content(schema = @Schema(implementation = ReceiverDetailsDto.class))),
        @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    public ResponseEntity<List<ReceiverDetailsDto>> getAllReceivers() {
        log.info("Received request to fetch all receivers");
        List<ReceiverDetailsDto> receivers = accountManagementService.getAllReceivers();
        return new ResponseEntity<>(receivers, HttpStatus.OK);
    }
}

