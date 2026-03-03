package com.thanisha.openbanking.adapter.out.persistence.repo;

import com.thanisha.openbanking.adapter.out.persistence.entity.LedgerEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataLedgerRepository extends JpaRepository<LedgerEntryEntity, Long> {}
