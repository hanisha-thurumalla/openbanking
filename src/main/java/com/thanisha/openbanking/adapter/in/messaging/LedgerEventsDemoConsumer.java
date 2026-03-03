package com.thanisha.openbanking.adapter.in.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class LedgerEventsDemoConsumer {

    private static final Logger log = LoggerFactory.getLogger(LedgerEventsDemoConsumer.class);

    @KafkaListener(
            topics = "${app.kafka.topic-ledger:ledger.entries.v1}",
            groupId = "${app.kafka.demo-consumer-group:openbanking-demo}",
            autoStartup = "${app.kafka.demo-consumer-enabled:false}"
    )
    public void onLedgerEvent(
            String payload,
            @Header(name = KafkaHeaders.RECEIVED_KEY, required = false) String key
    ) {
        log.info("Demo consumer received ledger event key={} payload={}", key, payload);
    }
}
