package com.thanisha.openbanking.adapter.out.persistence.adapter;

import com.thanisha.openbanking.adapter.out.persistence.repo.SpringDataOutboxRepository;
import com.thanisha.openbanking.application.port.out.OutboxPort;
import com.thanisha.openbanking.adapter.out.persistence.entity.OutboxMessageEntity;
import org.springframework.stereotype.Component;

@Component
public class OutboxPersistenceAdapter implements OutboxPort {

    private final SpringDataOutboxRepository repo;

    public OutboxPersistenceAdapter(SpringDataOutboxRepository repo) {
        this.repo = repo;
    }

    @Override
    public void enqueue(String aggregateType, String aggregateId, String messageType, String payloadJson) {
        repo.save(new OutboxMessageEntity(aggregateType, aggregateId, messageType, payloadJson));
    }
}
