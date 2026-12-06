-- Feature 007-coupon-discounts: bounded context `promotion`.
-- Cupom (coupon) + registro de aplicação a um pedido (coupon_application). Sem FK cross-context
-- (PROMO-CONC-001/PROMO-INTEG-001): coupon_application.order_id é UUID opaco, referência ao pedido
-- do contexto `order` (005), validado na aplicação pela ACL. A única FK é coupon_application.coupon_id
-- → coupon.id (dentro do próprio contexto).

CREATE TABLE coupon (
    id                  UUID            PRIMARY KEY,
    code                VARCHAR(40)     NOT NULL,
    description         VARCHAR(255),
    discount_type       VARCHAR(20)     NOT NULL,
    discount_value      NUMERIC(12, 2)  NOT NULL,
    valid_from          TIMESTAMPTZ     NOT NULL,
    valid_until         TIMESTAMPTZ     NOT NULL,
    minimum_order_total NUMERIC(12, 2),
    usage_limit         INTEGER,
    usage_count         INTEGER         NOT NULL DEFAULT 0,
    active              BOOLEAN         NOT NULL DEFAULT TRUE,
    version             BIGINT          NOT NULL DEFAULT 0,
    created_at          TIMESTAMPTZ     NOT NULL,
    updated_at          TIMESTAMPTZ     NOT NULL,
    CONSTRAINT ck_coupon_validity_window CHECK (valid_until > valid_from),
    CONSTRAINT ck_coupon_minimum_order_positive CHECK (minimum_order_total IS NULL OR minimum_order_total > 0),
    CONSTRAINT ck_coupon_usage_limit_min CHECK (usage_limit IS NULL OR usage_limit >= 1),
    CONSTRAINT ck_coupon_usage_count_non_negative CHECK (usage_count >= 0)
);

CREATE UNIQUE INDEX ux_coupon_code     ON coupon (code);
CREATE INDEX        idx_coupon_active   ON coupon (active);
CREATE INDEX        idx_coupon_validity ON coupon (valid_from, valid_until);

CREATE TABLE coupon_application (
    id              UUID            PRIMARY KEY,
    coupon_id       UUID            NOT NULL REFERENCES coupon (id),
    order_id        UUID            NOT NULL,
    order_total     NUMERIC(12, 2)  NOT NULL,
    discount_amount NUMERIC(12, 2)  NOT NULL,
    final_total     NUMERIC(12, 2)  NOT NULL,
    applied_at      TIMESTAMPTZ     NOT NULL,
    CONSTRAINT ck_coupon_application_final_total_non_negative CHECK (final_total >= 0)
);

CREATE UNIQUE INDEX ux_coupon_application_order_id   ON coupon_application (order_id);
CREATE INDEX        idx_coupon_application_coupon_id ON coupon_application (coupon_id);
