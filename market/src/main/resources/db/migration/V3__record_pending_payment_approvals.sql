CREATE TABLE payment_approval_attempt
(
    order_no        VARCHAR(64)  NOT NULL,
    auction_id      BIGINT       NOT NULL,
    buyer_id        BIGINT       NOT NULL,
    payment_key     VARCHAR(200) NOT NULL,
    amount          BIGINT       NOT NULL,
    created_at      DATETIME(6)  NOT NULL,
    next_check_at   DATETIME(6)  NOT NULL,
    delivery_memo   VARCHAR(255),
    road_address    VARCHAR(255) NOT NULL,
    jibun           VARCHAR(255) NOT NULL,
    zipcode         VARCHAR(255) NOT NULL,
    detail_address  VARCHAR(255) NOT NULL,
    recipient_name  VARCHAR(255) NOT NULL,
    phone_number    VARCHAR(255) NOT NULL,
    CONSTRAINT pk_payment_approval_attempt PRIMARY KEY (order_no),
    CONSTRAINT uq_payment_approval_attempt_auction UNIQUE (auction_id)
);

CREATE INDEX ix_payment_approval_attempt_next_check ON payment_approval_attempt (next_check_at);
