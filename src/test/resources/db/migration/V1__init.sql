CREATE TABLE subscriptions (
    id              BIGSERIAL PRIMARY KEY,
    external_id     VARCHAR(64) NOT NULL UNIQUE,
    user_id         VARCHAR(64) NOT NULL,
    merchant_id     VARCHAR(64) NOT NULL,
    amount          NUMERIC(12, 2) NOT NULL CHECK (amount >= 0),
    currency        VARCHAR(3) NOT NULL,
    status          VARCHAR(32) NOT NULL DEFAULT 'ACTIVE',
    schedule_every  VARCHAR(16) NOT NULL,
    schedule_day    INT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE audit_log (
    id              BIGSERIAL PRIMARY KEY,
    subscription_id BIGINT REFERENCES subscriptions(id),
    action          VARCHAR(64) NOT NULL,
    payload         JSONB,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_subscriptions_user ON subscriptions(user_id);
