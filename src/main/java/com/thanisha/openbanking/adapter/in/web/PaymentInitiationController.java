package com.thanisha.openbanking.adapter.in.web;

import com.thanisha.openbanking.application.service.InitiatePaymentService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/payments")
@Validated
public class PaymentInitiationController {

    private final InitiatePaymentService service;

    public PaymentInitiationController(InitiatePaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<CreatePaymentResponse> create(@Valid @RequestBody CreatePaymentRequest req) {
        var result = service.initiate(req.accountId(), req.direction(), req.amount(), req.currency());
        return ResponseEntity.accepted().body(new CreatePaymentResponse(
                result.paymentReference(),
                result.gatewayPaymentId(),
                result.gatewayStatus()
        ));
    }

    public record CreatePaymentRequest(
            @NotBlank String accountId,
            @NotBlank String direction,
            @NotNull @DecimalMin("0.01") BigDecimal amount,
            @NotBlank String currency
    ) {}

    public record CreatePaymentResponse(
            String paymentReference,
            String gatewayPaymentId,
            String gatewayStatus
    ) {}
}
