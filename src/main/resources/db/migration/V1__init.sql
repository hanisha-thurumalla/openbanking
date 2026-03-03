-- inbox_events
IF OBJECT_ID('dbo.inbox_events', 'U') IS NULL
BEGIN
CREATE TABLE dbo.inbox_events (
                                  id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
                                  event_id VARCHAR(128) NOT NULL,
                                  event_type VARCHAR(128) NOT NULL,
                                  received_at DATETIMEOFFSET NOT NULL,
                                  status VARCHAR(32) NOT NULL,
                                  error NVARCHAR(MAX) NULL,
                                  raw_payload NVARCHAR(MAX) NOT NULL,
                                  signature_timestamp BIGINT NOT NULL,
                                  processed_at DATETIMEOFFSET NULL
);
END
GO

IF NOT EXISTS (
  SELECT 1 FROM sys.indexes
  WHERE name = 'ux_inbox_events_event_id' AND object_id = OBJECT_ID('dbo.inbox_events')
)
BEGIN
CREATE UNIQUE INDEX ux_inbox_events_event_id ON dbo.inbox_events(event_id);
END
GO

IF NOT EXISTS (
  SELECT 1 FROM sys.indexes
  WHERE name = 'ix_inbox_events_status' AND object_id = OBJECT_ID('dbo.inbox_events')
)
BEGIN
CREATE INDEX ix_inbox_events_status ON dbo.inbox_events(status);
END
GO

-- fx_rates
IF OBJECT_ID('dbo.fx_rates', 'U') IS NULL
BEGIN
CREATE TABLE dbo.fx_rates (
                              id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
                              base_ccy VARCHAR(3) NOT NULL,
                              quote_ccy VARCHAR(3) NOT NULL,
                              rate DECIMAL(18, 8) NOT NULL,
                              as_of_date DATE NOT NULL
);
END
GO

IF NOT EXISTS (
  SELECT 1 FROM sys.indexes
  WHERE name = 'ux_fx_rates_pair_date' AND object_id = OBJECT_ID('dbo.fx_rates')
)
BEGIN
CREATE UNIQUE INDEX ux_fx_rates_pair_date ON dbo.fx_rates(base_ccy, quote_ccy, as_of_date);
END
GO

-- ledger_entries
IF OBJECT_ID('dbo.ledger_entries', 'U') IS NULL
BEGIN
CREATE TABLE dbo.ledger_entries (
                                    id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
                                    event_id VARCHAR(128) NOT NULL,
                                    account_id VARCHAR(64) NOT NULL,
                                    direction VARCHAR(8) NOT NULL,
                                    original_amount DECIMAL(18, 2) NOT NULL,
                                    original_ccy VARCHAR(3) NOT NULL,
                                    base_amount DECIMAL(18, 2) NOT NULL,
                                    base_ccy VARCHAR(3) NOT NULL,
                                    fx_rate_used DECIMAL(18, 8) NULL,
                                    created_at DATETIMEOFFSET NOT NULL
);
END
GO

IF NOT EXISTS (
  SELECT 1 FROM sys.indexes
  WHERE name = 'ix_ledger_entries_event_id' AND object_id = OBJECT_ID('dbo.ledger_entries')
)
BEGIN
CREATE INDEX ix_ledger_entries_event_id ON dbo.ledger_entries(event_id);
END
GO

IF NOT EXISTS (
  SELECT 1 FROM sys.indexes
  WHERE name = 'ix_ledger_entries_account_id' AND object_id = OBJECT_ID('dbo.ledger_entries')
)
BEGIN
CREATE INDEX ix_ledger_entries_account_id ON dbo.ledger_entries(account_id);
END
GO

-- outbox_messages (optional outbox)
IF OBJECT_ID('dbo.outbox_messages', 'U') IS NULL
BEGIN
CREATE TABLE dbo.outbox_messages (
                                     id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
                                     aggregate_type VARCHAR(64) NOT NULL,
                                     aggregate_id VARCHAR(128) NOT NULL,
                                     message_type VARCHAR(128) NOT NULL,
                                     payload_json NVARCHAR(MAX) NOT NULL,
                                     status VARCHAR(32) NOT NULL,
                                     created_at DATETIMEOFFSET NOT NULL,
                                     published_at DATETIMEOFFSET NULL
);
END
GO

IF NOT EXISTS (
  SELECT 1 FROM sys.indexes
  WHERE name = 'ix_outbox_messages_status' AND object_id = OBJECT_ID('dbo.outbox_messages')
)
BEGIN
CREATE INDEX ix_outbox_messages_status ON dbo.outbox_messages(status);
END
GO
