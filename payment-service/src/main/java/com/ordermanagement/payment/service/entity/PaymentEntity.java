package com.ordermanagement.payment.service.entity;


import lombok.Data;

import java.math.BigDecimal;
import java.time.Instant;
@Data
public class PaymentEntity {

    private Long paymentId;
    private Long orderId;
    private BigDecimal amount;
    private String currency;
    private String method;
    private String status;
    private String idempotencyKey;
    private Instant createdAt;
    private Instant updatedAt;


}
