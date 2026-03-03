package com.thanisha.openbanking.application.port.out;

import com.thanisha.openbanking.domain.model.PaymentRequest;

import java.util.Optional;

public interface PaymentRequestRepositoryPort {
    void save(PaymentRequest request);
    void updateStatus(String paymentReference, String status);
    Optional<PaymentRequest> findByPaymentReference(String paymentReference);
}
