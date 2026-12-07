-- Feature 009-delivery: bounded context `delivery`.
-- Entregador (courier) + entrega (delivery). Sem FK cross-context (DEL-INTEG-003): order_id é UUID opaco,
-- resolvido no registro pela ACL. O snapshot imutável (endereço + contato), copiado do pedido no registro,
-- torna a entrega imune a mudanças posteriores no cadastro do cliente. A FK delivery.courier_id → courier
-- é intra-contexto e anulável (sem entregador até o despacho).

CREATE TABLE courier (
    id      UUID         PRIMARY KEY,
    name    VARCHAR(120) NOT NULL,
    phone   VARCHAR(20)  NOT NULL,
    active  BOOLEAN      NOT NULL,
    version BIGINT       NOT NULL
);

CREATE TABLE delivery (
    id             UUID         PRIMARY KEY,
    order_id       UUID         NOT NULL,
    courier_id     UUID         REFERENCES courier (id),
    status         VARCHAR(20)  NOT NULL,
    failure_reason VARCHAR(255),
    street         VARCHAR(150) NOT NULL,
    number         VARCHAR(20)  NOT NULL,
    complement     VARCHAR(100),
    district       VARCHAR(100) NOT NULL,
    city           VARCHAR(100) NOT NULL,
    state          VARCHAR(2)   NOT NULL,
    zip_code       VARCHAR(9)   NOT NULL,
    customer_name  VARCHAR(120) NOT NULL,
    customer_phone VARCHAR(20)  NOT NULL,
    opened_at      TIMESTAMPTZ  NOT NULL,
    dispatched_at  TIMESTAMPTZ,
    delivered_at   TIMESTAMPTZ,
    failed_at      TIMESTAMPTZ,
    version        BIGINT       NOT NULL
);

-- Uma entrega por pedido (DEL-REGISTER-001): reforça no banco a unicidade garantida no domínio.
CREATE UNIQUE INDEX ux_delivery_order_id ON delivery (order_id);
CREATE INDEX idx_delivery_status         ON delivery (status);
CREATE INDEX idx_delivery_courier_id     ON delivery (courier_id);
