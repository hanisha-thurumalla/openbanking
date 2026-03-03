package com.thanisha.openbanking.adapter.in.web;

import com.thanisha.openbanking.application.port.in.ProcessWebhookEnvelopeUseCase;
import com.thanisha.openbanking.application.service.Security.WebhookSignatureVerifier;
import com.thanisha.openbanking.domain.model.WebhookEventEnvelope;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/webhook-events")
public class WebhookEventController {

    private final ProcessWebhookEnvelopeUseCase useCase;

    public WebhookEventController(ProcessWebhookEnvelopeUseCase useCase) {
        this.useCase = useCase;
    }

    @PostMapping
    public ResponseEntity<Void> receive(@Valid @RequestBody WebhookEventEnvelope envelope) {
        useCase.process(envelope);
        return ResponseEntity.ok().build();
    }

    @ExceptionHandler(WebhookSignatureVerifier.BadRequestException.class)
    public ResponseEntity<Map<String, Object>> handleBadSignature(
            WebhookSignatureVerifier.BadRequestException ex) {
        return ResponseEntity.badRequest().body(Map.of(
                "code", "BAD_SIGNATURE",
                "message", ex.getMessage(),
                "timestamp", OffsetDateTime.now().toString()
        ));
    }
}
