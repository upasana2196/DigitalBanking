package com.digitalbanking.exception;

import com.digitalbanking.entity.Receiver;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class InvalidReceiverStateException extends RuntimeException {

    public InvalidReceiverStateException(String message) {
        super(message);
    }

    public InvalidReceiverStateException(
            String receiverId,
            String status,
            Receiver.VerificationStatus verificationStatus) {

        super(String.format(
                "Receiver [%s] is in invalid state. status=%s, verificationStatus=%s",
                receiverId, status, verificationStatus));
    }
}

