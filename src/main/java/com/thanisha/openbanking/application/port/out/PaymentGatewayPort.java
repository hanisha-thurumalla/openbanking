package com.thanisha.openbanking.application.port.out;

import java.math.BigDecimal;

public interface PaymentGatewayPort {
    GatewayCreatePaymentResult createPayment(String paymentReference,
                                             String accountId,
                                             String direction,
                                             BigDecimal amount,
                                             String currency);

    record GatewayCreatePaymentResult(String gatewayPaymentId, String status) {}
}
