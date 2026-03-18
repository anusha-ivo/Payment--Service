package com.ordermanagement.payment.service.exceptions;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String SOURCE_APP = "PAYMENT-SERVICE";

    @ExceptionHandler(AppException.class)
    public ResponseEntity<?> handleAppException(AppException ex) {

        return ResponseEntity
                .status(ex.getStatus())
                .body(Map.of(
                        "label", ex.getLabel(),
                        "code", String.valueOf(ex.getStatus().value()),
                        "message", ex.getMessage(),
                        "httpStatus", ex.getStatus().toString(),
                        "sourceApplication", SOURCE_APP
                ));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handleGeneric(Exception ex) {
        ex.printStackTrace();

        return ResponseEntity
                .status(500)
                .body(Map.of(
                        "label", "Internal Server Error",
                        "code", "500",
                        "message", "Something went wrong",
                        "httpStatus", "INTERNAL_SERVER_ERROR",
                        "sourceApplication", SOURCE_APP
                ));
    }
}