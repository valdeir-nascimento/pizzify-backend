-- Feature 005-order-management: bounded context `order`.
-- Pedido (orders) + item do pedido (order_item). Sem FK cross-context (INTEG-002): customer_id e
-- product_id são UUIDs opacos, validados no registro pela ACL. Snapshots de contato/endereço/produto
-- tornam o pedido imutável a mudanças posteriores no cliente/catálogo.

CREATE TABLE orders (
    id              UUID            PRIMARY KEY,
    customer_id     UUID            NOT NULL,
    customer_name   VARCHAR(160)    NOT NULL,
    customer_phone  VARCHAR(20)     NOT NULL,
    delivery_type   VARCHAR(10)     NOT NULL,
    status          VARCHAR(20)     NOT NULL,
    total           NUMERIC(12, 2)  NOT NULL,
    addr_street     VARCHAR(180),
    addr_number     VARCHAR(20),
    addr_complement VARCHAR(120),
    addr_district   VARCHAR(120),
    addr_city       VARCHAR(120),
    addr_state      VARCHAR(2),
    addr_zip_code   VARCHAR(9),
    created_at      TIMESTAMPTZ     NOT NULL,
    updated_at      TIMESTAMPTZ     NOT NULL,
    version         BIGINT          NOT NULL,
    CONSTRAINT ck_orders_total_non_negative CHECK (total >= 0),
    CONSTRAINT ck_orders_type_address CHECK (
        (delivery_type = 'DELIVERY' AND addr_street IS NOT NULL)
        OR (delivery_type = 'PICKUP' AND addr_street IS NULL)
    )
);

CREATE INDEX idx_orders_customer_id ON orders (customer_id);
CREATE INDEX idx_orders_status      ON orders (status);

CREATE TABLE order_item (
    id           UUID            PRIMARY KEY,
    order_id     UUID            NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    product_id   UUID            NOT NULL,
    product_name VARCHAR(120)    NOT NULL,
    unit_price   NUMERIC(12, 2)  NOT NULL,
    quantity     INT             NOT NULL,
    subtotal     NUMERIC(12, 2)  NOT NULL,
    CONSTRAINT ck_order_item_unit_price_positive CHECK (unit_price > 0),
    CONSTRAINT ck_order_item_quantity_min CHECK (quantity >= 1),
    CONSTRAINT ck_order_item_subtotal_positive CHECK (subtotal > 0)
);

CREATE INDEX idx_order_item_order_id ON order_item (order_id);
CREATE UNIQUE INDEX ux_order_item_product_per_order ON order_item (order_id, product_id);
