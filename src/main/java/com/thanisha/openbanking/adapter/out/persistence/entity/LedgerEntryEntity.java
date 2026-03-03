package com.thanisha.openbanking.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "ledger_entries")
public class LedgerEntryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, length = 128)
    private String eventId;

    @Column(name = "account_id", nullable = false, length = 64)
    private String accountId;

    @Column(name = "direction", nullable = false, length = 8)
    private String direction;

    @Column(name = "original_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal originalAmount;

    @Column(name = "original_ccy", nullable = false, length = 3)
    private String originalCcy;

    @Column(name = "base_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal baseAmount;

    @Column(name = "base_ccy", nullable = false, length = 3)
    private String baseCcy;

    @Column(name = "fx_rate_used", precision = 18, scale = 8)
    private BigDecimal fxRateUsed;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    protected LedgerEntryEntity() {}

    public LedgerEntryEntity(
            String eventId,
            String accountId,
            String direction,
            BigDecimal originalAmount,
            String originalCcy,
            BigDecimal baseAmount,
            String baseCcy,
            BigDecimal fxRateUsed,
            OffsetDateTime createdAt
    ) {
        this.eventId = eventId;
        this.accountId = accountId;
        this.direction = direction;
        this.originalAmount = originalAmount;
        this.originalCcy = originalCcy;
        this.baseAmount = baseAmount;
        this.baseCcy = baseCcy;
        this.fxRateUsed = fxRateUsed;
        this.createdAt = createdAt;
    }
}
