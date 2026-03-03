package com.thanisha.openbanking.adapter.out.persistence.adapter;

import com.thanisha.openbanking.adapter.out.persistence.repo.SpringDataFxRateRepository;
import com.thanisha.openbanking.application.port.out.FxRatePort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

@Component
public class FxRatePersistenceAdapter implements FxRatePort {

    private final SpringDataFxRateRepository repo;

    public FxRatePersistenceAdapter(SpringDataFxRateRepository repo) {
        this.repo = repo;
    }

    @Override
    public Optional<BigDecimal> findRate(String baseCcy, String quoteCcy, LocalDate asOfDate) {
        return repo.findByBaseCcyAndQuoteCcyAndAsOfDate(baseCcy, quoteCcy, asOfDate)
                .map(e -> e.getRate());
    }
}
