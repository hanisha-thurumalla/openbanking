package com.thanisha.openbanking.application.service.Security;

public interface WebhookSignatureVerifier {
    
    VerifiedSignature parseAndVerify(String signatureHeader, String rawPayload);

    record VerifiedSignature(long timestamp, String signature) {}

    class BadRequestException extends RuntimeException {
        public BadRequestException(String message) {
            super(message);
        }
    }
}