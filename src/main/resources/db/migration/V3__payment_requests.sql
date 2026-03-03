IF OBJECT_ID('dbo.payment_requests', 'U') IS NULL
BEGIN
CREATE TABLE dbo.payment_requests (
                                      id BIGINT IDENTITY(1,1) NOT NULL PRIMARY KEY,
                                      payment_reference VARCHAR(64) NOT NULL,
                                      account_id VARCHAR(64) NOT NULL,
                                      direction VARCHAR(8) NOT NULL,
                                      amount DECIMAL(18,2) NOT NULL,
                                      currency VARCHAR(3) NOT NULL,
                                      status VARCHAR(32) NOT NULL,
                                      created_at DATETIMEOFFSET NOT NULL
);
END
GO

IF NOT EXISTS (
  SELECT 1 FROM sys.indexes
  WHERE name='ux_payment_requests_payment_reference'
    AND object_id = OBJECT_ID('dbo.payment_requests')
)
BEGIN
CREATE UNIQUE INDEX ux_payment_requests_payment_reference
    ON dbo.payment_requests(payment_reference);
END
GO
