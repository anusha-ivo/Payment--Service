package com.ordermanagement.payment.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Payment {

    @Schema(description = "Unique identifier of the payment", example = "1001")
    private Long paymentId;

    @NotNull
    @Schema(description = "Order ID associated with the payment", example = "5001", required = true)
    private Long orderId;

    @NotNull
    @Positive
    @Schema(description = "Payment amount", example = "250.75", required = true)
    private BigDecimal amount;

    @NotBlank
    @Size(min = 3, max = 3)
    @Schema(description = "Currency code in ISO 4217 format", example = "USD", required = true)
    private String currency;

    @NotBlank
    @Schema(description = "Payment method used", example = "UPI", required = true)
    private String method;

    @NotNull
    @Schema(description = "Status of the payment", example = "CAPTURED", required = true)
    private PaymentStatus status;

    @NotBlank
    @Schema(description = "Unique idempotency key to avoid duplicate payments", example = "ORDER_5001_20260318", required = true)
    private String idempotencyKey;

    @Schema(description = "Timestamp when the payment was created", example = "2026-03-18T10:15:30Z")
    private Instant createdAt;

    @Schema(description = "Timestamp when the payment was last updated", example = "2026-03-18T10:20:45Z")
    private Instant updatedAt;
}