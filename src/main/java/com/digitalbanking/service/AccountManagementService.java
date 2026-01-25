package com.digitalbanking.service;

import com.digitalbanking.client.OtpVerificationClient;
import com.digitalbanking.dto.AddReceiverRequest;
import com.digitalbanking.dto.OtpRequest;
import com.digitalbanking.dto.ReceiverDetailsDto;
import com.digitalbanking.dto.ReceiverResponse;
import com.digitalbanking.entity.Receiver;
import com.digitalbanking.event.ReceiverAddedEvent;
import com.digitalbanking.exception.ResourceNotFoundException;
import com.digitalbanking.producer.NotificationProducer;
import com.digitalbanking.repository.ReceiverRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@Transactional
public class AccountManagementService {

    private final ReceiverRepository receiverRepository;
    private final OtpVerificationClient otpVerificationClient;

    public AccountManagementService(ReceiverRepository receiverRepository,
                                   OtpVerificationClient otpVerificationClient) {
        this.receiverRepository = receiverRepository;
        this.otpVerificationClient = otpVerificationClient;
    }

    /**
     * Add a new receiver for an account
     * 1. Save receiver to database
     * 2. Call OTP verification service
     * 3. Publish event to Kafka for async processing
     * 4. Return response with UUID receiverId and PENDING_VERIFICATION status
     */
    @Transactional
    public ReceiverResponse addReceiver(AddReceiverRequest request) {

        // 1. Extract customerId from Security Context
        String customerId = SecurityContextHolder.getContext()
                .getAuthentication()
                .getName();

        log.info("Adding new receiver for customerId={}", customerId);

        // 2. Build Receiver entity
        Receiver receiver = Receiver.builder()
                .customerId(Long.parseLong(customerId))
                .receiverName(request.getReceiverName())
                .bankCode(request.getBankCode())
                .accountNumber(request.getAccountNumber())
                .ifsc(request.getIfsc())
                .status(String.valueOf(Receiver.Status.INACTIVE))
                .verificationStatus(String.valueOf(Receiver.VerificationStatus.PENDING))
                .build();

        // 3. Persist receiver
        Receiver savedReceiver = receiverRepository.save(receiver);
        log.info("Receiver saved with receiverId={}", savedReceiver.getReceiverId());

        // 4. Call Mock Notification/OTP Service (BEST-EFFORT)
        try {
            OtpRequest requestOtp = OtpRequest.builder()
                    .customerId(customerId)
                    .referenceId(savedReceiver.getReceiverId().toString())
                    .purpose("ADD_RECEIVER")
                    .channel("MOBILE")
                    .expirySeconds(300)
                    .build();

            otpVerificationClient.requestOtp(requestOtp);

            log.info("OTP request sent for receiverId={}", savedReceiver.getReceiverId());

        } catch (Exception ex) {
            // Do NOT rollback receiver creation
            log.warn(
                    "Failed to request OTP for receiverId={}. Receiver remains in PENDING state.",
                    savedReceiver.getReceiverId(),
                    ex
            );
        }

        // 5. Return response
        return ReceiverResponse.builder()
                .receiverId(savedReceiver.getReceiverId())
                .status(savedReceiver.getStatus())
                .message("Receiver added successfully. OTP verification required.")
                .nextAction("VERIFY_OTP")
                .build();
    }


    /**
     * Deactivate a receiver
     */
    public ReceiverResponse deactivateReceiver(Long receiverId) {
        log.info("Deactivating receiver with receiverId: {}", receiverId);

        Receiver receiver = receiverRepository.findById(receiverId)
                .orElseThrow(() -> {
                    log.error("Receiver not found with receiverId: {}", receiverId);
                    return new ResourceNotFoundException("Receiver not found with ID: " + receiverId);
                });

        receiver.setStatus("INACTIVE");
        Receiver updatedReceiver = receiverRepository.save(receiver);
        log.info("Receiver deactivated successfully with receiverId: {}", receiverId);

        return ReceiverResponse.builder()
                .receiverId(updatedReceiver.getReceiverId())
                .status(updatedReceiver.getStatus())
                .message("Receiver deactivated successfully.")
                .build();
    }

    /**
     * Delete a receiver permanently
     */
    public void deleteReceiver(Long receiverId) {
        log.info("Deleting receiver with receiverId: {}", receiverId);

        Receiver receiver = receiverRepository.findById(receiverId)
                .orElseThrow(() -> {
                    log.error("Receiver not found with receiverId: {}", receiverId);
                    return new ResourceNotFoundException("Receiver not found with ID: " + receiverId);
                });

        receiverRepository.delete(receiver);
        log.info("Receiver deleted successfully with receiverId: {}", receiverId);
    }

    /**
     * Fetch receiver list for an account
     */
    @Transactional(readOnly = true)
    public List<ReceiverDetailsDto> fetchReceiverList(Long customerId) {
        log.info("Fetching receivers for customerId: {}", customerId);

        List<Receiver> receivers = receiverRepository.findByCustomerId(customerId);
        log.info("Found {} receivers for customerId: {}", receivers.size(), customerId);

        return receivers.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Fetch active receivers for an account
     */
    @Transactional(readOnly = true)
    public List<ReceiverDetailsDto> fetchActiveReceivers(Long customerId) {
        log.info("Fetching active receivers for customerId: {}", customerId);

        List<Receiver> receivers = receiverRepository.findActiveReceiversByCustomerId(customerId);
        log.info("Found {} active receivers for customerId: {}", receivers.size(), customerId);

        return receivers.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Fetch receiver by ID
     */
    @Transactional(readOnly = true)
    public ReceiverDetailsDto getReceiverById(Long receiverId) {
        log.info("Fetching receiver with receiverId: {}", receiverId);

        Receiver receiver = receiverRepository.findById(receiverId)
                .orElseThrow(() -> {
                    log.error("Receiver not found with receiverId: {}", receiverId);
                    return new ResourceNotFoundException("Receiver not found with ID: " + receiverId);
                });

        return convertToDto(receiver);
    }

    /**
     * Fetch all receivers in the system
     */
    @Transactional(readOnly = true)
    public List<ReceiverDetailsDto> getAllReceivers() {
        log.info("Fetching all receivers");

        List<Receiver> receivers = receiverRepository.findAll();
        log.info("Found {} receivers in total", receivers.size());

        return receivers.stream()
                .map(this::convertToDto)
                .collect(Collectors.toList());
    }

    /**
     * Convert Receiver entity to ReceiverDetailsDto
     */
    private ReceiverDetailsDto convertToDto(Receiver receiver) {
        return ReceiverDetailsDto.builder()
                .receiverId(receiver.getReceiverId())
                .customerId(receiver.getCustomerId())
                .receiverName(receiver.getReceiverName())
                .bankCode(receiver.getBankCode())
                .accountNumber(receiver.getAccountNumber())
                .ifsc(receiver.getIfsc())
                .status(receiver.getStatus())
                .build();
    }
}
