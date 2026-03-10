# Local E2E Runbook (Podman): payment-service + openbanking + Kafka

This is a strict, step-by-step sequence for local execution on Windows with `podman`.

## 1) Prerequisites

- Java 21
- Podman Desktop (or Podman machine) running
- SQL Server running on `localhost:1433`
- SQL user `app_user` / password `AppUser@12345`

Paths:
- `C:\backend-projects\payment-service`
- `C:\backend-projects\openbanking`

## 2) One-time DB setup

Run this in SQL Server:

```sql
IF DB_ID('payment_service') IS NULL CREATE DATABASE payment_service;
IF DB_ID('open_banking') IS NULL CREATE DATABASE open_banking;
```

## 3) Optional: free required ports before startup

Ports used:
- `8081` payment-service
- `8082` openbanking
- `8085` kafka-ui
- `9092` kafka broker (host)

PowerShell command to kill existing listeners on these ports:

```powershell
8081,8082,8085,9092 | % {
  $p=(Get-NetTCPConnection -LocalPort $_ -ErrorAction SilentlyContinue).OwningProcess
  if($p){ taskkill /PID $p /F }
}
```

## 4) Start services in this order

Use 3 terminals.

### Terminal A: Kafka stack first

```powershell
cd C:\backend-projects\openbanking
podman compose -f docker-compose.kafka.yml down
podman compose -f docker-compose.kafka.yml up -d
podman ps
```

Expected containers:
- `openbanking-kafka`
- `openbanking-kafka-ui`

Kafka UI:
- `http://localhost:8085`

Note:
- `podman compose` may show a message about external provider `docker-compose.exe`; that is fine.

### Terminal B: payment-service second

```powershell
cd C:\backend-projects\payment-service
.\mvnw.cmd spring-boot:run
```

Health check:

```powershell
Invoke-RestMethod http://localhost:8081/actuator/health
```

Important:
- `http://localhost:8081/` is not a valid API endpoint and may return `INTERNAL_ERROR`.

### Terminal C: openbanking third (Kafka profile)

```powershell
cd C:\backend-projects\openbanking
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=kafka"
```

Health check:

```powershell
Invoke-RestMethod http://localhost:8082/actuator/health
```

## 5) Verify Flyway migrations

### payment_service DB

```sql
USE payment_service;

SELECT installed_rank, version, description, success
FROM dbo.flyway_schema_history
ORDER BY installed_rank;
```

Ensure `retry_count` exists:

```sql
USE payment_service;

SELECT COLUMN_NAME, DATA_TYPE, IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA='dbo' AND TABLE_NAME='forwarded_events'
ORDER BY ORDINAL_POSITION;
```

### open_banking DB

```sql
USE open_banking;

SELECT installed_rank, version, description, success
FROM dbo.flyway_schema_history
ORDER BY installed_rank;
```

## 6) Run end-to-end flow

### 6.1 Create payment in openbanking

```powershell
$create = Invoke-RestMethod -Method POST -Uri "http://localhost:8082/api/v1/payments" `
  -ContentType "application/json" `
  -Body '{"accountId":"acc_001","direction":"DEBIT","amount":100.00,"currency":"EUR"}'

$paymentReference = $create.paymentReference
$paymentReference
```

### 6.2 Send signed webhook to payment-service

```powershell
$rawPayload = "{""accountId"":""acc_001"",""paymentReference"":""$paymentReference"",""direction"":""DEBIT"",""amount"":""100.00"",""currency"":""EUR""}"
$ts = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$secret = "whsec_demo_please_change"
$payloadToSign = "$ts.$rawPayload"

$hmac = New-Object System.Security.Cryptography.HMACSHA256
$hmac.Key = [Text.Encoding]::UTF8.GetBytes($secret)
$sig = ($hmac.ComputeHash([Text.Encoding]::UTF8.GetBytes($payloadToSign)) | ForEach-Object { $_.ToString("x2") }) -join ""
$stripeSignature = "t=$ts,v1=$sig"
$eventId = "evt_" + [guid]::NewGuid().ToString("N").Substring(0, 16)

Invoke-RestMethod -Method POST -Uri "http://localhost:8081/api/v1/webhooks/gateway" `
  -Headers @{
    "Stripe-Signature" = $stripeSignature
    "X-Event-Id" = $eventId
    "X-Event-Type" = "payment.succeeded"
  } `
  -ContentType "application/json" `
  -Body $rawPayload
```

Expected:
- payment-service receives and forwards event
- openbanking processes event
- outbox row is published to Kafka

## 7) Verify DB results

### payment_service

```sql
USE payment_service;

SELECT TOP 20 id, event_id, status, retry_count, last_error, received_at, forwarded_at
FROM dbo.forwarded_events
ORDER BY id DESC;
```

Expected latest status:
- `FORWARDED`

### open_banking

```sql
USE open_banking;

SELECT TOP 20 id, event_id, status, processed_at, error
FROM dbo.inbox_events
ORDER BY id DESC;

SELECT TOP 20 id, status, aggregate_id, created_at, published_at
FROM dbo.outbox_messages
ORDER BY id DESC;

SELECT TOP 20 id, event_id, account_id, direction, base_amount, base_ccy, created_at
FROM dbo.ledger_entries
ORDER BY id DESC;
```

Expected:
- `inbox_events.status = PROCESSED`
- `outbox_messages.status = PUBLISHED` (after relay)
- new ledger row in `ledger_entries`

## 8) Verify Kafka UI

Open:
- `http://localhost:8085`

Check:
- cluster `openbanking-local` should be online
- topic `ledger.entries.v1` should contain message(s)

## 9) Shutdown

1. Stop `payment-service` terminal with `Ctrl+C`.
2. Stop `openbanking` terminal with `Ctrl+C`.
3. Stop Kafka stack:

```powershell
cd C:\backend-projects\openbanking
podman compose -f docker-compose.kafka.yml down
```
