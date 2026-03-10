param(
    [string]$OpenBankingBaseUrl = "http://localhost:8082",
    [string]$PaymentServiceBaseUrl = "http://localhost:8081",
    [string]$AccountId = "acc_001",
    [string]$Direction = "DEBIT",
    [decimal]$Amount = 100.00,
    [string]$Currency = "EUR",
    [string]$Secret = "whsec_demo_please_change"
)

$ErrorActionPreference = "Stop"

Write-Host "Creating payment in openbanking..."
$createBody = @{
    accountId = $AccountId
    direction = $Direction
    amount    = $Amount
    currency  = $Currency
} | ConvertTo-Json -Compress

$createResponse = Invoke-RestMethod `
    -Method POST `
    -Uri "$OpenBankingBaseUrl/api/v1/payments" `
    -ContentType "application/json" `
    -Body $createBody

$paymentReference = $createResponse.paymentReference
if ([string]::IsNullOrWhiteSpace($paymentReference)) {
    throw "paymentReference missing in create payment response"
}

Write-Host "Created paymentReference: $paymentReference"

$rawPayload = @{
    accountId        = $AccountId
    paymentReference = $paymentReference
    direction        = $Direction
    amount           = ("{0:0.00}" -f $Amount)
    currency         = $Currency
} | ConvertTo-Json -Compress

$ts = [DateTimeOffset]::UtcNow.ToUnixTimeSeconds()
$payloadToSign = "$ts.$rawPayload"

$hmac = New-Object System.Security.Cryptography.HMACSHA256
$hmac.Key = [Text.Encoding]::UTF8.GetBytes($Secret)
$sig = ($hmac.ComputeHash([Text.Encoding]::UTF8.GetBytes($payloadToSign)) | ForEach-Object { $_.ToString("x2") }) -join ""
$stripeSignature = "t=$ts,v1=$sig"
$eventId = "evt_" + [Guid]::NewGuid().ToString("N").Substring(0, 16)

Write-Host "Sending payment.succeeded webhook to payment-service..."
$webhookResponse = Invoke-RestMethod `
    -Method POST `
    -Uri "$PaymentServiceBaseUrl/api/v1/webhooks/gateway" `
    -Headers @{
        "Stripe-Signature" = $stripeSignature
        "X-Event-Id" = $eventId
        "X-Event-Type" = "payment.succeeded"
    } `
    -ContentType "application/json" `
    -Body $rawPayload

Write-Host ""
Write-Host "Done."
Write-Host "eventId: $eventId"
Write-Host "paymentReference: $paymentReference"
Write-Host "Webhook response: $($webhookResponse | ConvertTo-Json -Compress)"
Write-Host ""
Write-Host "Now run SQL checks from:"
Write-Host "  docs/sql/01-payment-service-checks.sql"
Write-Host "  docs/sql/02-open-banking-checks.sql"
