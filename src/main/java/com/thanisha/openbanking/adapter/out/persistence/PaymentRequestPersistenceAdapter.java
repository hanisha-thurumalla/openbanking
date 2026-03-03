package com.thanisha.openbanking.adapter.out.persistence;

import com.thanisha.openbanking.adapter.out.persistence.entity.PaymentRequestEntity;
import com.thanisha.openbanking.adapter.out.persistence.repo.PaymentRequestJpaRepository;
import com.thanisha.openbanking.application.port.out.PaymentRequestRepositoryPort;
import com.thanisha.openbanking.domain.model.PaymentRequest;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Component
public class PaymentRequestPersistenceAdapter implements PaymentRequestRepositoryPort {

    private final PaymentRequestJpaRepository repo;

    public PaymentRequestPersistenceAdapter(PaymentRequestJpaRepository repo) {
        this.repo = repo;
    }

    @Override
    public void save(PaymentRequest request) {
        repo.save(new PaymentRequestEntity(
                request.getPaymentReference(),
                request.getAccountId(),
                request.getDirection(),
                request.getAmount(),
                request.getCurrency(),
                request.getStatus(),
                request.getCreatedAt()
        ));
    }

    @Override
    @Transactional
    public void updateStatus(String paymentReference, String status) {
        repo.findByPaymentReference(paymentReference)
                .ifPresent(entity -> {
                    entity.setStatus(status);
                    repo.save(entity);
                });
    }

    @Override
    public Optional<PaymentRequest> findByPaymentReference(String paymentReference) {
        return repo.findByPaymentReference(paymentReference)
                .map(entity -> new PaymentRequest(
                        entity.getPaymentReference(),
                        entity.getAccountId(),
                        entity.getDirection(),
                        entity.getAmount(),
                        entity.getCurrency(),
                        entity.getStatus(),
                        entity.getCreatedAt()
                ));
    }
}