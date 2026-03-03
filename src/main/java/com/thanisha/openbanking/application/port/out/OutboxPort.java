package com.thanisha.openbanking.application.port.out;

public interface OutboxPort {
    void enqueue(String aggregateType, String aggregateId, String messageType, String payloadJson);
}

