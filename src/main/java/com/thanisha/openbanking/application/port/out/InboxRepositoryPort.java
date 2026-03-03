package com.thanisha.openbanking.application.port.out;

import com.thanisha.openbanking.domain.model.WebhookEventEnvelope;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface InboxRepositoryPort {

    Optional<String> findStatusByEventId(String eventId);

    void insertReceived(WebhookEventEnvelope envelope);

    void markProcessed(String eventId, OffsetDateTime processedAt);

    void markFailed(String eventId, String error);
}

