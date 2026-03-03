package com.thanisha.openbanking.domain.model;

import java.time.OffsetDateTime;
import java.util.Map;

public record WebhookEventEnvelope(
        String eventId,
        String eventType,
        OffsetDateTime receivedAt,
        long signatureTimestamp,
        String rawPayload,
        Map<String, String> headers
) {}
