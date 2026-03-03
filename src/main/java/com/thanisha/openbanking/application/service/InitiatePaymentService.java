package com.thanisha.openbanking.application.service;

import com.thanisha.openbanking.application.port.out.PaymentGatewayPort;
import com.thanisha.openbanking.application.port.out.PaymentRequestRepositoryPort;
import com.thanisha.openbanking.domain.model.PaymentRequest;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.UUID;

public class InitiatePaymentService {

    private final PaymentGatewayPort paymentGatewayPort;
    private final PaymentRequestRepositoryPort paymentRequestRepositoryPort;

    public InitiatePaymentService(PaymentGatewayPort paymentGatewayPort,
                                  PaymentRequestRepositoryPort paymentRequestRepositoryPort) {
        this.paymentGatewayPort = paymentGatewayPort;
        this.paymentRequestRepositoryPort = paymentRequestRepositoryPort;
    }

    public Result initiate(String accountId, String direction, BigDecimal amount, String currency) {
        String paymentReference = "pay_" + UUID.randomUUID().toString().replace("-", "").substring(0, 16);

        // record initiation
        paymentRequestRepositoryPort.save(new PaymentRequest(
                paymentReference,
                accountId,
                direction,
                amount,
                currency,
                "INITIATED",
                OffsetDateTime.now()
        ));

        // call payment-service (gateway stub)
        var gw = paymentGatewayPort.createPayment(paymentReference, accountId, direction, amount, currency);

        return new Result(paymentReference, gw.gatewayPaymentId(), gw.status());
    }

    public record Result(String paymentReference, String gatewayPaymentId, String gatewayStatus) {}
}
