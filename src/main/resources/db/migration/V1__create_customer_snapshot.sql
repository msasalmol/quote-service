CREATE TABLE customer_snapshot
(
    party_id      UUID         NOT NULL,
    given_name    VARCHAR(100) NOT NULL,
    family_name   VARCHAR(100) NOT NULL,
    birth_date    DATE,
    status        VARCHAR(20)  NOT NULL,
    party_version BIGINT       NOT NULL,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),

    CONSTRAINT pk_customer_snapshot PRIMARY KEY (party_id)
);