package com.thanisha.openbanking.application.service;

import com.thanisha.openbanking.application.port.out.LedgerRepositoryPort;
import com.thanisha.openbanking.application.port.out.OutboxPort;
import com.thanisha.openbanking.domain.model.LedgerEntry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Service
public class LedgerService {

    private final LedgerRepositoryPort ledgerRepository;
    private final OutboxPort outboxPort;
    private final boolean outboxEnabled;

    public LedgerService(
            LedgerRepositoryPort ledgerRepository,
            OutboxPort outboxPort,
            @Value("${app.outbox.enabled:true}") boolean outboxEnabled
    ) {
        this.ledgerRepository = ledgerRepository;
        this.outboxPort = outboxPort;
        this.outboxEnabled = outboxEnabled;
    }

    public void record(LedgerEntry entry) {
        ledgerRepository.save(entry);

        if (outboxEnabled) {
            // For demo: publish a minimal JSON; in production you'd use a proper event schema & serializer
            String payload = """
          {"eventId":"%s","accountId":"%s","direction":"%s","baseAmount":"%s","baseCcy":"%s","createdAt":"%s"}
          """.formatted(
                    entry.eventId(),
                    entry.accountId(),
                    entry.direction().name(),
                    entry.base().amount().toPlainString(),
                    entry.base().currency(),
                    OffsetDateTime.now().toString()
            );
            outboxPort.enqueue("LEDGER_ENTRY", entry.eventId(), "LedgerEntryRecorded", payload);
        }
    }
}
