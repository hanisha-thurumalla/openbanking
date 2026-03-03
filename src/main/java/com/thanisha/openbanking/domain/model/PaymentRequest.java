package com.thanisha.openbanking.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class PaymentRequest {
    private final String paymentReference;
    private final String accountId;
    private final String direction;
    private final BigDecimal amount;
    private final String currency;
    private final String status;
    private final OffsetDateTime createdAt;

    public PaymentRequest(String paymentReference,
                          String accountId,
                          String direction,
                          BigDecimal amount,
                          String currency,
                          String status,
                          OffsetDateTime createdAt) {
        this.paymentReference = paymentReference;
        this.accountId = accountId;
        this.direction = direction;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getPaymentReference() { return paymentReference; }
    public String getAccountId() { return accountId; }
    public String getDirection() { return direction; }
    public BigDecimal getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getStatus() { return status; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
