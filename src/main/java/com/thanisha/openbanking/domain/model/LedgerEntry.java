package com.thanisha.openbanking.domain.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record LedgerEntry(
        String eventId,
        String accountId,
        Direction direction,
        Money original,
        Money base,
        BigDecimal fxRateUsed,
        OffsetDateTime createdAt
) {
    public enum Direction { CREDIT, DEBIT }
}
