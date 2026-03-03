package com.thanisha.openbanking.application.port.in;

import com.thanisha.openbanking.domain.model.WebhookEventEnvelope;

public interface ProcessWebhookEnvelopeUseCase {
    void process(WebhookEventEnvelope envelope);
}
