package com.ordermanagement.payment.service.exceptions;

import org.springframework.http.HttpStatus;

public class PaymentNotFoundException extends AppException {

    public PaymentNotFoundException(Long id) {
        super(
                "Payment not found with id: " + id,
                HttpStatus.NOT_FOUND,
                "Not Found"
        );
    }
}