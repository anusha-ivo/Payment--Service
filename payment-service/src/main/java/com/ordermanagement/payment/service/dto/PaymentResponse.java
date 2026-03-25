package com.ordermanagement.payment.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@Builder
public class PaymentResponse {

    @Schema(description = "Unique identifier of the payment", example = "1001")
    private Long paymentId;

    @Schema(description = "Order ID associated with the payment", example = "5001")
    private Long orderId;

    @Schema(description = "Payment amount", example = "250.75")
    private BigDecimal amount;

    @Schema(description = "Currency code in ISO 4217 format", example = "USD")
    private String currency;

    @Schema(description = "Payment method used", example = "UPI")
    private String method;

    @Schema(description = "Current status of the payment", example = "CAPTURED")
    private String status;

    @Schema(description = "Timestamp when the payment was created", example = "2026-03-18T10:30:00Z")
    private Instant createdAt;

    @Schema(description = "Timestamp when the payment was last updated", example = "2026-03-18T10:35:00Z")
    private Instant updatedAt;
}