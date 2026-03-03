package com.thanisha.openbanking.config;

import com.thanisha.openbanking.application.port.out.PaymentGatewayPort;
import com.thanisha.openbanking.application.port.out.PaymentRequestRepositoryPort;
import com.thanisha.openbanking.application.service.InitiatePaymentService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class PaymentsConfig {

    @Bean
    public InitiatePaymentService initiatePaymentService(PaymentGatewayPort gatewayPort,
                                                         PaymentRequestRepositoryPort paymentRequestRepositoryPort) {
        return new InitiatePaymentService(gatewayPort, paymentRequestRepositoryPort);
    }
}
