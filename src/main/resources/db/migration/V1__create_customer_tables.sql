-- Tabelas do domínio Clientes (feature 001-customer-management).

CREATE TABLE customer (
    id          UUID         PRIMARY KEY,
    name        VARCHAR(150) NOT NULL,
    email       VARCHAR(254) NOT NULL,
    phone       VARCHAR(20)  NOT NULL,
    status      VARCHAR(10)  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL
);

CREATE TABLE delivery_address (
    id          UUID         PRIMARY KEY,
    customer_id UUID         NOT NULL REFERENCES customer (id) ON DELETE CASCADE,
    street      VARCHAR(180) NOT NULL,
    number      VARCHAR(20)  NOT NULL,
    complement  VARCHAR(120),
    district    VARCHAR(120) NOT NULL,
    city        VARCHAR(120) NOT NULL,
    state       VARCHAR(2)   NOT NULL,
    zip_code    VARCHAR(9)   NOT NULL
);

CREATE INDEX idx_delivery_address_customer_id ON delivery_address (customer_id);

-- Unicidade de e-mail apenas entre clientes ativos (case-insensitive).
CREATE UNIQUE INDEX ux_customer_email_active
    ON customer (lower(email))
    WHERE status = 'ACTIVE';
