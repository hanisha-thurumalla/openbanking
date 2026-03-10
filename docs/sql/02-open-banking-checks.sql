USE open_banking;
GO

SELECT TOP 20
    installed_rank,
    version,
    description,
    success,
    installed_on
FROM dbo.flyway_schema_history
ORDER BY installed_rank DESC;
GO

SELECT TOP 50
    id,
    event_id,
    event_type,
    status,
    processed_at,
    error,
    received_at
FROM dbo.inbox_events
ORDER BY id DESC;
GO

SELECT TOP 50
    id,
    status,
    aggregate_id,
    created_at,
    published_at
FROM dbo.outbox_messages
ORDER BY id DESC;
GO

SELECT TOP 50
    id,
    event_id,
    account_id,
    direction,
    base_amount,
    base_ccy,
    created_at
FROM dbo.ledger_entries
ORDER BY id DESC;
GO
