package com.thanisha.openbanking.adapter.out.persistence.repo;

import com.thanisha.openbanking.adapter.out.persistence.entity.FxRateEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface SpringDataFxRateRepository extends JpaRepository<FxRateEntity, Long> {
    Optional<FxRateEntity> findByBaseCcyAndQuoteCcyAndAsOfDate(String baseCcy, String quoteCcy, LocalDate asOfDate);
}
