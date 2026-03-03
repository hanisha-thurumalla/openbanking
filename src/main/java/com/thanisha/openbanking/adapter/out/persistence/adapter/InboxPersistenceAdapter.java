package com.thanisha.openbanking.adapter.out.persistence.adapter;

import com.thanisha.openbanking.adapter.out.persistence.entity.InboxEventEntity;
import com.thanisha.openbanking.adapter.out.persistence.repo.SpringDataInboxRepository;
import com.thanisha.openbanking.application.port.out.InboxRepositoryPort;
import com.thanisha.openbanking.domain.model.WebhookEventEnvelope;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;

@Component
public class InboxPersistenceAdapter implements InboxRepositoryPort {

    private final SpringDataInboxRepository repo;

    public InboxPersistenceAdapter(SpringDataInboxRepository repo) {
        this.repo = repo;
    }

    @Override
    public Optional<String> findStatusByEventId(String eventId) {
        return repo.findByEventId(eventId).map(InboxEventEntity::getStatus);
    }

    @Override
    @Transactional
    public void insertReceived(WebhookEventEnvelope envelope) {
        // relies on unique constraint for idempotency
        repo.save(new InboxEventEntity(
                envelope.eventId(),
                envelope.eventType(),
                envelope.receivedAt(),
                envelope.rawPayload(),
                envelope.signatureTimestamp()
        ));
    }

    @Override
    @Transactional
    public void markProcessed(String eventId, OffsetDateTime processedAt) {
        InboxEventEntity e = repo.findByEventId(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown eventId: " + eventId));
        e.markProcessed(processedAt);
        repo.save(e);
    }

    @Override
    @Transactional
    public void markFailed(String eventId, String error) {
        InboxEventEntity e = repo.findByEventId(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown eventId: " + eventId));
        e.markFailed(error);
        repo.save(e);
    }
}
