-- Seed demo rates (base EUR) for today if not already present

DECLARE @today DATE = CONVERT(date, GETDATE());

IF NOT EXISTS (SELECT 1 FROM dbo.fx_rates WHERE base_ccy='EUR' AND quote_ccy='EUR' AND as_of_date=@today)
  INSERT INTO dbo.fx_rates(base_ccy, quote_ccy, rate, as_of_date) VALUES ('EUR','EUR',1.00000000,@today);

IF NOT EXISTS (SELECT 1 FROM dbo.fx_rates WHERE base_ccy='EUR' AND quote_ccy='USD' AND as_of_date=@today)
  INSERT INTO dbo.fx_rates(base_ccy, quote_ccy, rate, as_of_date) VALUES ('EUR','USD',1.09000000,@today);

IF NOT EXISTS (SELECT 1 FROM dbo.fx_rates WHERE base_ccy='EUR' AND quote_ccy='INR' AND as_of_date=@today)
  INSERT INTO dbo.fx_rates(base_ccy, quote_ccy, rate, as_of_date) VALUES ('EUR','INR',90.00000000,@today);
