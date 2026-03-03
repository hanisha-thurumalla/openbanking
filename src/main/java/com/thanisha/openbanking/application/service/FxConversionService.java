package com.thanisha.openbanking.application.service;

import com.thanisha.openbanking.application.port.out.FxRatePort;
import com.thanisha.openbanking.domain.model.Money;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Service
public class FxConversionService {

    private final FxRatePort fxRatePort;
    private final String baseCurrency;

    public FxConversionService(FxRatePort fxRatePort, @Value("${app.base-currency}") String baseCurrency) {
        this.fxRatePort = fxRatePort;
        this.baseCurrency = baseCurrency;
    }

    public record FxResult(Money baseMoney, BigDecimal fxRateUsed) {}

    public FxResult toBase(Money original) {
        if (original.currency().equalsIgnoreCase(baseCurrency)) {
            return new FxResult(original, null);
        }

        BigDecimal rate = fxRatePort.findRate(baseCurrency, original.currency(), LocalDate.now())
                .orElseThrow(() -> new IllegalArgumentException("Missing FX rate for " + baseCurrency + "/" + original.currency()));

        // original is in quote currency; we need base amount:
        // If rate means: 1 base = rate quote, then base = quote / rate
        BigDecimal baseAmount = original.amount()
                .divide(rate, 2, RoundingMode.HALF_UP);

        return new FxResult(new Money(baseAmount, baseCurrency), rate);
    }
}
