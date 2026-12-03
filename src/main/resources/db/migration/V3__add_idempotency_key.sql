alter table transactions add column idempotency_key varchar(50);
CREATE INDEX idx_transactions_idempotency_key ON transactions(idempotency_key);