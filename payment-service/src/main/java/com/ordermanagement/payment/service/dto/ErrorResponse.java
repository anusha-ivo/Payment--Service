package com.ordermanagement.payment.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class ErrorResponse {

    @Schema(description = "Timestamp when the error occurred", example = "2026-03-18T10:30:00Z")
    private Instant timestamp;

    @Schema(description = "HTTP status code of the error", example = "404")
    private int status;

    @Schema(description = "HTTP error reason", example = "Not Found")
    private String error;

    @Schema(description = "Detailed error message", example = "Payment not found with id 1001")
    private String message;

    @Schema(description = "API endpoint path that caused the error", example = "/payments/1001")
    private String path;
}