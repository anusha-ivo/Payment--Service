package com.ordermanagement.payment.service.exceptions;

import com.ordermanagement.payment.service.dto.ErrorResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final String SOURCE_APP = "PAYMENT-SERVICE";

    @ExceptionHandler(PaymentException.class)
    public ResponseEntity<?> handleAppException(PaymentException ex) {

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
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException ex,
                                                                   HttpServletRequest request) {


        String fieldErrors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));

        ErrorResponse response = ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(fieldErrors)
                .path(request.getRequestURI())
                .build();

        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleInvalidType(HttpMessageNotReadableException ex, HttpServletRequest request) {
        String message = "Invalid input type. Please check your request body.";

        if (ex.getCause() instanceof com.fasterxml.jackson.databind.exc.MismatchedInputException mismatchedInput) {
            message = "Invalid type for field '" + mismatchedInput.getPath().get(0).getFieldName() + "'";
        }

        ErrorResponse error = ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .message(message)
                .path(request.getRequestURI())
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(error);
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleDBError(Exception ex, HttpServletRequest request) {

        ErrorResponse error = ErrorResponse.builder()
                .timestamp(Instant.now())
                .status(HttpStatus.CONFLICT.value())
                .error(HttpStatus.CONFLICT.getReasonPhrase())
                .message("Duplicate or invalid data")
                .path(request.getRequestURI())
                .build();

        return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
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