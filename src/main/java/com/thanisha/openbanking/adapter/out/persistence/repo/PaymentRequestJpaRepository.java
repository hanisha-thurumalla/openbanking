package com.thanisha.openbanking.adapter.out.persistence.repo;

import com.thanisha.openbanking.adapter.out.persistence.entity.PaymentRequestEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRequestJpaRepository
        extends JpaRepository<PaymentRequestEntity, Long> {
    Optional<PaymentRequestEntity> findByPaymentReference(String paymentReference);
    }