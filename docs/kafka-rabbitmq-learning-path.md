# Kafka/RabbitMQ Learning Path (Using This Project)

This project is already built around `inbox + outbox + ledger`, which is exactly how production event-driven systems are usually made reliable.

## 1) Which one to learn first here?

- Start with Kafka in this repo.
- Reason: your code already stores outbox events (`outbox_messages`) and Kafka maps well to replayable event streams and consumer groups.
- Learn RabbitMQ next for task queues, per-message routing, and strict queue semantics.

## 2) What we implemented in this codebase

- `LedgerService` already writes `PENDING` events to the outbox table.
- `KafkaOutboxRelay` polls pending rows and publishes them to Kafka topic `ledger.entries.v1`.
- On successful publish, outbox row is marked `PUBLISHED`.
- `LedgerEventsDemoConsumer` (optional) consumes the same topic so you can observe end-to-end flow quickly.

## 3) Local setup (Kafka)

1. Start Kafka + Kafka UI:

```bash
docker compose -f docker-compose.kafka.yml up -d
```

2. Run this app with Kafka profile enabled:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=kafka
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=kafka"
```

3. Trigger a payment/webhook flow that records a ledger entry.
4. Check Kafka UI at `http://localhost:8085` and inspect topic `ledger.entries.v1`.
5. Check `outbox_messages` rows moved from `PENDING` to `PUBLISHED`.

### Quick end-to-end exercise (PowerShell)

1. Create a payment and copy `paymentReference` from response:

```powershell
Invoke-RestMethod -Method POST -Uri "http://localhost:8082/api/v1/payments" `
  -ContentType "application/json" `
  -Body '{"accountId":"acc_001","direction":"DEBIT","amount":100.00,"currency":"EUR"}'
```

2. Build a valid Stripe-style signature and send `payment.succeeded` webhook:

```powershell
$paymentReference = "pay_replace_me"
$rawPayload = "{""accountId"":""acc_001"",""paymentReference"":""$paymentReference"",""direction"":""DEBIT"",""amount"":""100.00"",""currency"":""EUR""}"
$ts = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$secret = "whsec_demo_please_change"
$payloadToSign = "$ts.$rawPayload"

$hmac = New-Object System.Security.Cryptography.HMACSHA256
$hmac.Key = [Text.Encoding]::UTF8.GetBytes($secret)
$sig = ($hmac.ComputeHash([Text.Encoding]::UTF8.GetBytes($payloadToSign)) | ForEach-Object { $_.ToString("x2") }) -join ""
$stripeSignature = "t=$ts,v1=$sig"

$eventBody = @{
  eventId = "evt_" + [guid]::NewGuid().ToString("N").Substring(0, 16)
  eventType = "payment.succeeded"
  receivedAt = [DateTimeOffset]::UtcNow.ToString("o")
  signatureTimestamp = $ts
  rawPayload = $rawPayload
  headers = @{ "Stripe-Signature" = $stripeSignature }
} | ConvertTo-Json -Depth 5 -Compress

Invoke-RestMethod -Method POST -Uri "http://localhost:8082/api/v1/webhook-events" `
  -ContentType "application/json" -Body $eventBody
```

3. Observe:
- App logs show `Demo consumer received ledger event...`
- Kafka UI shows message in `ledger.entries.v1`
- `outbox_messages.status` becomes `PUBLISHED`

## 4) Kafka internals you should understand

- Topic and partition:
  Topic is a logical stream; partitions are ordered append-only logs.
- Offset:
  A consumer position in a partition. Commits track processed progress.
- Consumer group:
  Consumers in same group share partitions. Different groups each receive full stream.
- Delivery:
  Usually at-least-once. Your app must handle duplicates (idempotency).
- Ordering:
  Guaranteed only within one partition, not across partitions.
- Retention:
  Kafka keeps data by time/size; consumers can replay old events.

## 5) RabbitMQ internals to learn after Kafka

- Producer sends to exchange, not queue directly.
- Exchange routes to one or more queues using binding keys.
- Consumer acks messages; unacked messages can be redelivered.
- Great for work queues, RPC-style tasks, and flexible routing.
- Does not behave like a durable replay log the same way Kafka does.

## 6) Beginner mistakes that cause production incidents

- No idempotency:
  Duplicate delivery creates duplicate side effects.
- Publishing inside business transaction without outbox:
  DB commit and broker publish can go out of sync.
- Blind auto-commit:
  Offset committed before processing finishes causes message loss on crash.
- No dead-letter strategy:
  Poison messages keep failing forever.
- No backpressure limits:
  Consumers fall behind and memory/latency explode.
- Large message payloads:
  Broker performance degrades. Keep payload small, fetch details from DB if needed.
- Missing observability:
  No lag metrics, no retry metrics, no DLQ visibility.

## 7) Production hardening checklist

1. Idempotency key on every event (`eventId` uniqueness in downstream DB).
2. Outbox relay with retries and exponential backoff.
3. Dead-letter topic/queue for non-retryable failures.
4. Consumer concurrency tuned to partition count and DB capacity.
5. Metrics:
   publish failure rate, relay backlog size, consumer lag, processing latency.
6. Alerting thresholds for lag/backlog spikes.
7. Schema governance (Avro/JSON schema + compatibility policy).

## 8) Suggested next coding exercises

1. Add retry counters and `last_error` columns to `outbox_messages`.
2. Add a dead-letter topic (`ledger.entries.dlq`) for repeated failures.
3. Add a true downstream consumer service that writes to another read model DB.
4. Add integration tests using Testcontainers Kafka.
