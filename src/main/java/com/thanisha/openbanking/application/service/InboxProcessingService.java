package com.thanisha.openbanking.application.service;

import com.thanisha.openbanking.application.port.in.ProcessWebhookEnvelopeUseCase;
import com.thanisha.openbanking.application.port.out.InboxRepositoryPort;
import com.thanisha.openbanking.application.port.out.PaymentRequestRepositoryPort;
import com.thanisha.openbanking.application.service.Security.WebhookSignatureVerifier;
import com.thanisha.openbanking.domain.model.LedgerEntry;
import com.thanisha.openbanking.domain.model.Money;
import com.thanisha.openbanking.domain.model.PaymentRequest;
import com.thanisha.openbanking.domain.model.WebhookEventEnvelope;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Service
public class InboxProcessingService implements ProcessWebhookEnvelopeUseCase {

    private final WebhookSignatureVerifier verifier;
    private final InboxRepositoryPort inboxRepository;
    private final FxConversionService fxConversionService;
    private final LedgerService ledgerService;
    private final ObjectMapper objectMapper;
    private final PaymentRequestRepositoryPort paymentRequestRepo; // ← ADD

    public InboxProcessingService(
            InboxRepositoryPort inboxRepository,
            WebhookSignatureVerifier verifier,
            FxConversionService fxConversionService,
            LedgerService ledgerService,
            ObjectMapper objectMapper,
            PaymentRequestRepositoryPort paymentRequestRepo // ← ADD
    ) {
        this.verifier = verifier;
        this.inboxRepository = inboxRepository;
        this.fxConversionService = fxConversionService;
        this.ledgerService = ledgerService;
        this.objectMapper = objectMapper;
        this.paymentRequestRepo = paymentRequestRepo; // ← ADD
    }

    @Override
    @Transactional
    public void process(WebhookEventEnvelope envelope) {

        // ✅ Step 1 - signature verification outside try-catch
        String stripeSignature = envelope.headers().get("Stripe-Signature");
        verifier.parseAndVerify(stripeSignature, envelope.rawPayload());

        var status = inboxRepository.findStatusByEventId(envelope.eventId());
        if (status.isPresent() && "PROCESSED".equals(status.get())) {
            return;
        }

        if (status.isEmpty()) {
            inboxRepository.insertReceived(envelope);
        }

        String paymentReference = null;

        try {
            JsonNode root = objectMapper.readTree(envelope.rawPayload());
            String accountId = requiredText(root, "accountId");
            paymentReference = requiredText(root, "paymentReference");
            String direction = requiredText(root, "direction");
            BigDecimal amount = new BigDecimal(requiredText(root, "amount"));
            String currency = requiredText(root, "currency");

            // ✅ Step 2 - fetch original payment from DB
            String finalPaymentReference = paymentReference;
            PaymentRequest original = paymentRequestRepo
                    .findByPaymentReference(paymentReference)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Unknown paymentReference: " + finalPaymentReference
                    ));

            // ✅ Step 3 - validate all fields against original
            if (!original.getAccountId().equals(accountId)) {
                throw new IllegalArgumentException(
                        "accountId mismatch! Expected: " + original.getAccountId()
                                + " got: " + accountId
                );
            }

            if (original.getAmount().compareTo(amount) != 0) {
                throw new IllegalArgumentException(
                        "Amount mismatch! Expected: " + original.getAmount()
                                + " got: " + amount
                );
            }

            if (!original.getDirection().equalsIgnoreCase(direction)) {
                throw new IllegalArgumentException(
                        "Direction mismatch! Expected: " + original.getDirection()
                                + " got: " + direction
                );
            }

            if (!original.getCurrency().equalsIgnoreCase(currency)) {
                throw new IllegalArgumentException(
                        "Currency mismatch! Expected: " + original.getCurrency()
                                + " got: " + currency
                );
            }

            // ✅ Step 4 - handle by event type
            String eventType = envelope.eventType();

            if ("payment.created".equals(eventType)) {
                paymentRequestRepo.updateStatus(paymentReference, "PROCESSING");
                inboxRepository.markProcessed(envelope.eventId(), OffsetDateTime.now());
                return; // no ledger for created event
            }

            if ("payment.succeeded".equals(eventType)) {
                paymentRequestRepo.updateStatus(paymentReference, "PROCESSING");

                Money original2 = new Money(amount, currency);
                var fx = fxConversionService.toBase(original2);

                LedgerEntry entry = new LedgerEntry(
                        envelope.eventId(),
                        accountId,
                        LedgerEntry.Direction.valueOf(direction),
                        original2,
                        fx.baseMoney(),
                        fx.fxRateUsed(),
                        OffsetDateTime.now()
                );

                ledgerService.record(entry);
                paymentRequestRepo.updateStatus(paymentReference, "COMPLETED");
                inboxRepository.markProcessed(envelope.eventId(), OffsetDateTime.now());
            }

            if ("payment.failed".equals(eventType)) {
                paymentRequestRepo.updateStatus(paymentReference, "FAILED");
                inboxRepository.markProcessed(envelope.eventId(), OffsetDateTime.now());
            }

        } catch (IllegalArgumentException e) {
            if (paymentReference != null) {
                paymentRequestRepo.updateStatus(paymentReference, "FAILED");
            }
            inboxRepository.markFailed(envelope.eventId(), e.getMessage());
            throw e;

        } catch (Exception e) {
            if (paymentReference != null) {
                paymentRequestRepo.updateStatus(paymentReference, "FAILED");
            }
            inboxRepository.markFailed(envelope.eventId(), e.getMessage());
            throw new IllegalArgumentException("Failed to process event: " + e.getMessage());
        }
    }

    private static String requiredText(JsonNode root, String field) {
        JsonNode v = root.get(field);
        if (v == null || v.asText().isBlank()) throw new IllegalArgumentException("Missing field: " + field);
        return v.asText();
    }
}
