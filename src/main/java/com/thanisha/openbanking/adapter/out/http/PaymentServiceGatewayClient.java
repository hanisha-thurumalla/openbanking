package com.thanisha.openbanking.adapter.out.http;

import com.thanisha.openbanking.application.port.out.PaymentGatewayPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.math.BigDecimal;

@Component
public class PaymentServiceGatewayClient implements PaymentGatewayPort {

    private final WebClient webClient;

    public PaymentServiceGatewayClient(@Value("${app.payment-service.base-url}") String baseUrl) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
    }

    @Override
    public GatewayCreatePaymentResult createPayment(String paymentReference,
                                                    String accountId,
                                                    String direction,
                                                    BigDecimal amount,
                                                    String currency) {
        var req = new GatewayCreatePaymentRequest(paymentReference, accountId, direction, amount, currency);

        var resp = webClient.post()
                .uri("/api/v1/gateway/payments")
                .bodyValue(req)
                .retrieve()
                .bodyToMono(GatewayCreatePaymentResponse.class)
                .block();

        if (resp == null) throw new IllegalStateException("payment-service returned empty response");
        return new GatewayCreatePaymentResult(resp.gatewayPaymentId(), resp.status());
    }

    public record GatewayCreatePaymentRequest(
            String paymentReference,
            String accountId,
            String direction,
            BigDecimal amount,
            String currency
    ) {}

    public record GatewayCreatePaymentResponse(
            String gatewayPaymentId,
            String status
    ) {}
}
