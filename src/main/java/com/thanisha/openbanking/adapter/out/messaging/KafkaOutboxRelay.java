package com.thanisha.openbanking.adapter.out.messaging;

import com.thanisha.openbanking.adapter.out.persistence.entity.OutboxMessageEntity;
import com.thanisha.openbanking.adapter.out.persistence.repo.SpringDataOutboxRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Component
public class KafkaOutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(KafkaOutboxRelay.class);

    private final SpringDataOutboxRepository outboxRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final boolean relayEnabled;
    private final String ledgerTopic;
    private final int batchSize;

    public KafkaOutboxRelay(
            SpringDataOutboxRepository outboxRepository,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${app.outbox.relay.enabled:false}") boolean relayEnabled,
            @Value("${app.kafka.topic-ledger:ledger.entries.v1}") String ledgerTopic,
            @Value("${app.outbox.relay.batch-size:50}") int batchSize
    ) {
        this.outboxRepository = outboxRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.relayEnabled = relayEnabled;
        this.ledgerTopic = ledgerTopic;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${app.outbox.relay.fixed-delay-ms:3000}")
    @Transactional
    public void relayPendingMessages() {
        if (!relayEnabled) {
            return;
        }

        List<OutboxMessageEntity> batch =
                outboxRepository.findBatchByStatus("PENDING", PageRequest.of(0, batchSize));

        for (OutboxMessageEntity message : batch) {
            try {
                kafkaTemplate
                        .send(ledgerTopic, message.getAggregateId(), message.getPayloadJson())
                        .get(5, TimeUnit.SECONDS);
                message.markPublished(OffsetDateTime.now());
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                log.warn("Interrupted while publishing outbox message id={}", message.getId());
                break;
            } catch (Exception ex) {
                log.error(
                        "Failed publishing outbox message id={} to topic={} (will retry)",
                        message.getId(),
                        ledgerTopic,
                        ex
                );
            }
        }
    }
}
