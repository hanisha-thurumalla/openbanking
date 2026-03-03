package com.thanisha.openbanking.adapter.out.persistence.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "inbox_events")
public class InboxEventEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 128)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 128)
    private String eventType;

    @Column(name = "received_at", nullable = false)
    private OffsetDateTime receivedAt;

    @Column(name = "status", nullable = false, length = 32)
    private String status;

    @Column(name = "error")
    private String error;

    @Column(name = "raw_payload", nullable = false, columnDefinition = "text")
    private String rawPayload;

    @Column(name = "signature_timestamp", nullable = false)
    private long signatureTimestamp;

    @Column(name = "processed_at")
    private OffsetDateTime processedAt;

    protected InboxEventEntity() {}

    public InboxEventEntity(String eventId, String eventType, OffsetDateTime receivedAt, String rawPayload, long signatureTimestamp) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.receivedAt = receivedAt;
        this.rawPayload = rawPayload;
        this.signatureTimestamp = signatureTimestamp;
        this.status = "RECEIVED";
    }

    public Long getId() { return id; }
    public String getEventId() { return eventId; }
    public String getStatus() { return status; }

    public void markProcessed(OffsetDateTime when) {
        this.status = "PROCESSED";
        this.processedAt = when;
        this.error = null;
    }

    public void markFailed(String error) {
        this.status = "FAILED";
        this.error = error;
    }
}
