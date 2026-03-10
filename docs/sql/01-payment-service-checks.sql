USE payment_service;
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

SELECT
    COLUMN_NAME,
    DATA_TYPE,
    IS_NULLABLE
FROM INFORMATION_SCHEMA.COLUMNS
WHERE TABLE_SCHEMA = 'dbo'
  AND TABLE_NAME = 'forwarded_events'
ORDER BY ORDINAL_POSITION;
GO

SELECT TOP 50
    id,
    event_id,
    status,
    retry_count,
    last_error,
    received_at,
    forwarded_at
FROM dbo.forwarded_events
ORDER BY id DESC;
GO
