package com.thanisha.openbanking.application.port.out;

import com.thanisha.openbanking.domain.model.LedgerEntry;

public interface LedgerRepositoryPort {
    void save(LedgerEntry entry);
}
