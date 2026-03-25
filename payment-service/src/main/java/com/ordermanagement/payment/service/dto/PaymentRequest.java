package com.ordermanagement.payment.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class PaymentRequest {

    @NotNull
    @Schema(description = "ID of the order associated with this payment", example = "5001", required = true)
    private Long orderId;

    @NotNull
    @Schema(description = "Payment amount to be captured", example = "250.75", required = true)
    private BigDecimal amount;

    @NotBlank
    @Schema(description = "Currency code in ISO 4217 format", example = "USD", required = true)
    private String currency;

    @NotBlank
    @Schema(description = "Payment method (e.g., UPI, CARD, PAYPAL)", example = "UPI", required = true)
    private String method;

    @NotBlank
    @Schema(description = "Unique idempotency key to avoid duplicate payment requests", example = "ORDER_5001_20260318", required = true)
    private String idempotencyKey;
}