package com.thanisha.openbanking.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "fx_rates")
public class FxRateEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "base_ccy", nullable = false, length = 3)
    private String baseCcy;

    @Column(name = "quote_ccy", nullable = false, length = 3)
    private String quoteCcy;

    @Column(name = "rate", nullable = false, precision = 18, scale = 8)
    private BigDecimal rate;

    @Column(name = "as_of_date", nullable = false)
    private LocalDate asOfDate;

    protected FxRateEntity() {}

    public Long getId() { return id; }
    public String getBaseCcy() { return baseCcy; }
    public String getQuoteCcy() { return quoteCcy; }
    public BigDecimal getRate() { return rate; }
    public LocalDate getAsOfDate() { return asOfDate; }
}

