package com.thanisha.openbanking.application.port.out;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

public interface FxRatePort {
    Optional<BigDecimal> findRate(String baseCcy, String quoteCcy, LocalDate asOfDate);
}
