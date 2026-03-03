package com.thanisha.openbanking.adapter.out.persistence.adapter;

import com.thanisha.openbanking.adapter.out.persistence.entity.LedgerEntryEntity;
import com.thanisha.openbanking.adapter.out.persistence.repo.SpringDataLedgerRepository;
import com.thanisha.openbanking.application.port.out.LedgerRepositoryPort;
import com.thanisha.openbanking.domain.model.LedgerEntry;
import org.springframework.stereotype.Component;

@Component
public class LedgerPersistenceAdapter implements LedgerRepositoryPort {

    private final SpringDataLedgerRepository repo;

    public LedgerPersistenceAdapter(SpringDataLedgerRepository repo) {
        this.repo = repo;
    }

    @Override
    public void save(LedgerEntry entry) {
        repo.save(new LedgerEntryEntity(
                entry.eventId(),
                entry.accountId(),
                entry.direction().name(),
                entry.original().amount(),
                entry.original().currency(),
                entry.base().amount(),
                entry.base().currency(),
                entry.fxRateUsed(),
                entry.createdAt()
        ));
    }
}
