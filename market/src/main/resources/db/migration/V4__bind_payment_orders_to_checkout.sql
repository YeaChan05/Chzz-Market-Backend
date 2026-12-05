ALTER TABLE payment_approval_attempt
    DROP INDEX uq_payment_approval_attempt_auction,
    MODIFY payment_key VARCHAR(200) NULL,
    MODIFY next_check_at DATETIME(6) NULL,
    MODIFY road_address VARCHAR(255) NULL,
    MODIFY jibun VARCHAR(255) NULL,
    MODIFY zipcode VARCHAR(255) NULL,
    MODIFY detail_address VARCHAR(255) NULL,
    MODIFY recipient_name VARCHAR(255) NULL,
    MODIFY phone_number VARCHAR(255) NULL,
    ADD checkout_state VARCHAR(16) NOT NULL DEFAULT 'PROCESSING',
    ADD delivery_id BIGINT NULL,
    ADD response_status VARCHAR(30) NULL,
    ADD response_type VARCHAR(30) NULL,
    ADD response_order_name VARCHAR(255) NULL,
    ADD response_approved_at VARCHAR(100) NULL,
    ADD active_auction_id BIGINT GENERATED ALWAYS AS (
        CASE WHEN checkout_state IN ('PROCESSING', 'DONE') THEN auction_id ELSE NULL END
    ) STORED,
    ADD CONSTRAINT uq_payment_active_auction UNIQUE (active_auction_id);

CREATE INDEX ix_payment_attempt_auction_state ON payment_approval_attempt (auction_id, checkout_state);
