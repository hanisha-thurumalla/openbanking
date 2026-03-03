package com.thanisha.openbanking.adapter.out.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Setter
@Getter
@Table(name = "payment_requests")
public class PaymentRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="payment_reference", nullable=false, length=64, unique = true)
    private String paymentReference;

    @Column(name="account_id", nullable=false, length=64)
    private String accountId;

    @Column(name="direction", nullable=false, length=8)
    private String direction;

    @Column(name="amount", nullable=false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(name="currency", nullable=false, length=3)
    private String currency;

    @Column(name="status", nullable=false, length=32)
    private String status;

    @Column(name="created_at", nullable=false)
    private OffsetDateTime createdAt;

    protected PaymentRequestEntity() {}

    public PaymentRequestEntity(String paymentReference, String accountId, String direction,
                                BigDecimal amount, String currency, String status, OffsetDateTime createdAt) {
        this.paymentReference = paymentReference;
        this.accountId = accountId;
        this.direction = direction;
        this.amount = amount;
        this.currency = currency;
        this.status = status;
        this.createdAt = createdAt;
    }

}

