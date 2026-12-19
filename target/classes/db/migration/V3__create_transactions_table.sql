CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    reference_id UUID,
    wallet_id BIGINT NOT NULL REFERENCES wallets(id),
    counterparty_wallet_id BIGINT REFERENCES wallets(id),
    type VARCHAR(30) NOT NULL,
    amount NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    balance_after NUMERIC(19,2),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP
);
CREATE INDEX idx_transactions_wallet_created ON transactions (wallet_id, created_at DESC);
CREATE INDEX idx_transactions_reference ON transactions (reference_id);