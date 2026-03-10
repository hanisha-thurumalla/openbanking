package com.thanisha.openbanking.application.service.Security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Component
public class StripeStyleWebhookVerifier implements WebhookSignatureVerifier {

    private final String secret;
    private final long toleranceSeconds;

    public StripeStyleWebhookVerifier(
            @Value("${app.webhook.secret}") String secret,
            @Value("${app.webhook.tolerance-seconds:3600}") long toleranceSeconds
    ) {
        this.secret = secret;
        this.toleranceSeconds = toleranceSeconds;
    }

    @Override
    public VerifiedSignature parseAndVerify(String signatureHeader, String rawPayload) {

        if (signatureHeader == null || signatureHeader.isBlank()) {
            throw new BadRequestException("Missing Stripe-Signature header");
        }
        if (signatureHeader.length() < 20) {
            throw new BadRequestException("Stripe-Signature header too short");
        }

        long timestamp = -1;
        String receivedSig = null;

        for (String part : signatureHeader.split(",")) {
            if (part.startsWith("t=")) {
                try {
                    timestamp = Long.parseLong(part.substring(2));
                } catch (NumberFormatException e) {
                    throw new BadRequestException("Invalid timestamp format in signature");
                }
            } else if (part.startsWith("v1=")) {
                receivedSig = part.substring(3);
            }
        }

        if (timestamp == -1) {
            throw new BadRequestException("Missing timestamp in Stripe-Signature");
        }

        if (timestamp <= 0) {
            throw new BadRequestException("Invalid timestamp value in Stripe-Signature");
        }

        if (receivedSig == null) {
            throw new BadRequestException("Missing v1 signature in Stripe-Signature");
        }

        if (receivedSig.length() != 64) {
            throw new BadRequestException(
                    "Invalid signature length. Expected 64 chars got: " + receivedSig.length()
            );
        }

        long now = Instant.now().getEpochSecond();
        if (Math.abs(now - timestamp) > toleranceSeconds) {
            throw new BadRequestException(
                    "Webhook timestamp too old - possible replay attack. " +
                            "Max allowed: " + toleranceSeconds + " seconds"
            );
        }

        String payload = timestamp + "." + rawPayload;
        String expectedSig = computeHmac(payload);

        if (!expectedSig.equals(receivedSig)) {
            throw new BadRequestException("Webhook signature verification failed");
        }

        return new VerifiedSignature(timestamp, receivedSig);
    }

    private String computeHmac(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            SecretKeySpec keySpec = new SecretKeySpec(
                    secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"
            );
            mac.init(keySpec);
            byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));

            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();

        } catch (Exception e) {
            throw new IllegalStateException("Failed to compute HMAC", e);
        }
    }
}
