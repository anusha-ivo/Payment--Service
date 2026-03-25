package com.ordermanagement.payment.service.service;

import com.ordermanagement.payment.service.dto.PaymentRequest;
import com.ordermanagement.payment.service.dto.PaymentResponse;
import com.ordermanagement.payment.service.dto.PaymentStatus;
import com.ordermanagement.payment.service.entity.PaymentEntity;
import com.ordermanagement.payment.service.exceptions.PaymentException;
import com.ordermanagement.payment.service.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;


    public PaymentResponse capturePayment(PaymentRequest request) {


        PaymentEntity exist =
                repository.findByIdempotencyKey(request.getIdempotencyKey())
                        .orElse(null);//prevents duplicates

        if (exist != null) {
            return buildResponse(exist);
        }


        PaymentEntity orderPayment =
                repository.findByOrderId(request.getOrderId())
                        .orElse(null);

        if (orderPayment != null) {
            throw new PaymentException(
                    "Payment already exists for order " + request.getOrderId(),
                    HttpStatus.CONFLICT,
                    "DUPLICATE_PAYMENT"
            );
        }

        PaymentEntity payment = buildEntity(request);//request to entity


        Long generatedId = repository.save(payment);
        payment.setPaymentId(generatedId);

        return buildResponse(payment);//entity->dto
    }


    public PaymentResponse refund(Long id) {

        PaymentEntity payment =
                repository.findById(id)
                        .orElseThrow(() -> new PaymentException(
                                "Payment not found with id " + id,
                                HttpStatus.NOT_FOUND,
                                "PAYMENT_NOT_FOUND"
                        ));


        if (!PaymentStatus.CAPTURED.name().equals(payment.getStatus())) {
            throw new PaymentException(
                    "Only captured payments can be refunded",
                    HttpStatus.BAD_REQUEST,
                    "INVALID_PAYMENT_STATE"
            );
        }

        repository.updateStatus(id, PaymentStatus.REFUNDED);

        payment.setStatus(PaymentStatus.REFUNDED.name());
        payment.setUpdatedAt(Instant.now());

        return buildResponse(payment);
    }


    public PaymentResponse getPayment(Long id) {

        PaymentEntity payment =
                repository.findById(id)
                        .orElseThrow(() -> new PaymentException(
                                "Payment not found with id " + id,
                                HttpStatus.NOT_FOUND,
                                "PAYMENT_NOT_FOUND"
                        ));

        return buildResponse(payment);
    }


    private PaymentEntity buildEntity(PaymentRequest request) {

        PaymentEntity entity = new PaymentEntity();

        entity.setOrderId(request.getOrderId());
        entity.setAmount(request.getAmount());
        entity.setCurrency(request.getCurrency());
        entity.setMethod(request.getMethod());
        entity.setStatus(PaymentStatus.CAPTURED.name());
        entity.setIdempotencyKey(request.getIdempotencyKey());
        entity.setCreatedAt(Instant.now());
        entity.setUpdatedAt(Instant.now());

        return entity;
    }


    private PaymentResponse buildResponse(PaymentEntity entity) {

        return PaymentResponse.builder()
                .paymentId(entity.getPaymentId())
                .orderId(entity.getOrderId())
                .amount(entity.getAmount())
                .currency(entity.getCurrency())
                .method(entity.getMethod())
                .status(entity.getStatus())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}