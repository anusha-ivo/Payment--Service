package com.ordermanagement.payment.service.exceptions;

import org.springframework.http.HttpStatus;

public class InvalidPaymentStateException extends AppException {

    public InvalidPaymentStateException(String message) {
        super(
                message,
                HttpStatus.BAD_REQUEST,
                "Bad Request"
        );
    }
}