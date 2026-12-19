CREATE TABLE idempotency_keys (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    idem_key VARCHAR(100) NOT NULL,
    request_hash VARCHAR(64) NOT NULL,
    response_body TEXT,
    response_status INT,
    created_at TIMESTAMP
);
CREATE UNIQUE INDEX uq_user_id_idem_key ON idempotency_keys (user_id, idem_key);