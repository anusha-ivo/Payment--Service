package com.ordermanagement.payment.service.exceptions;

import org.springframework.http.HttpStatus;

public class PaymentAlreadyExistsException extends AppException {

    public PaymentAlreadyExistsException(Long orderId) {
        super(
                "Payment already exists for order id: " + orderId,
                HttpStatus.CONFLICT,
                "Conflict"
        );
    }
}