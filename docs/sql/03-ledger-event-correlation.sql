USE open_banking;
GO

SELECT TOP 50
    le.id AS ledger_id,
    le.event_id,
    ie.event_type,
    ie.status AS inbox_status,
    om.status AS outbox_status,
    le.created_at AS ledger_created_at,
    om.published_at AS outbox_published_at
FROM dbo.ledger_entries le
LEFT JOIN dbo.inbox_events ie
    ON ie.event_id = le.event_id
LEFT JOIN dbo.outbox_messages om
    ON om.aggregate_id = le.event_id
ORDER BY le.id DESC;
GO
