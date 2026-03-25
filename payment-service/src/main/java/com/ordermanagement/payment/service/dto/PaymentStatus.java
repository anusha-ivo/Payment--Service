package com.ordermanagement.payment.service.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Status of a payment")
public enum PaymentStatus {
    @Schema(description = "Payment successfully captured")
    CAPTURED,

    @Schema(description = "Payment failed")
    FAILED,

    @Schema(description = "Payment refunded")
    REFUNDED
}