CREATE TABLE wallet_transaction (
    id BIGSERIAL PRIMARY KEY,
    wallet_id UUID NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    operation_type VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT fk_walle
    FOREIGN KEY (wallet_id)
    REFERENCES wallet (id)
    ON DELETE CASCADE
);