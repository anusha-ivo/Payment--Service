package com.ordermanagement.payment.service.controller;

import com.ordermanagement.payment.service.dto.PaymentRequest;
import com.ordermanagement.payment.service.dto.PaymentResponse;
import com.ordermanagement.payment.service.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@Tag(name = "Payment Controller", description = "Handles payment operations")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService service;
    @Operation(summary = "Capture Payment", description = "Creates a new payment for an order")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Payment captured successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "409", description = "Payment already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping
    public ResponseEntity<PaymentResponse> capturePayment(
            @Valid @RequestBody PaymentRequest request, @RequestHeader(value = "x-conversation-id", required = false)
            String conversationId) {

        PaymentResponse response = service.capturePayment(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }
    @Operation(summary = "Capture Payment", description = "Fetch payment details by payment id")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Payment captured successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request"),
            @ApiResponse(responseCode = "409", description = "Payment already exists"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @GetMapping("/{id}")
    public ResponseEntity<PaymentResponse> getPayment(@PathVariable Long id,@RequestHeader(value = "x-conversation-id", required = false)
    String conversationId){
      PaymentResponse response =service.getPayment(id);
      return ResponseEntity.ok(response);
    }
    @Operation(summary = "Refund Payment", description = "Refunds an existing payment")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Payment refunded successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid refund request"),
            @ApiResponse(responseCode = "404", description = "Payment not found"),
            @ApiResponse(responseCode = "409", description = "Invalid payment state for refund"),
            @ApiResponse(responseCode = "500", description = "Internal server error")
    })
    @PostMapping("/{id}/refund")
    public ResponseEntity<PaymentResponse> refundPayment(
            @PathVariable Long id,@RequestHeader(value = "x-conversation-id", required = false)
            String conversationId) {

        PaymentResponse response = service.refund(id);

        return ResponseEntity.ok(response);
    }
}
