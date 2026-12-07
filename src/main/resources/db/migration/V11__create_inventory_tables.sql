-- Feature 011-inventory: bounded context `inventory`.
-- Controle de estoque de insumos + ficha técnica + baixa de consumo por pedido. FKs apenas intra-contexto
-- (movimentação→insumo; item de ficha→ficha e →insumo; item de consumo→consumo). Sem FK cross-context
-- (INV-INTEG-003): order_id e product_id são UUID opacos, resolvidos pela ACL. O saldo (current_quantity)
-- PODE ser negativo (ruptura por baixa de pedido) — por isso a coluna não tem CHECK de não-negatividade; a
-- regra de não-negativo é do domínio e vale só para movimentação manual.

CREATE TABLE stock_item (
    id               UUID          PRIMARY KEY,
    name             VARCHAR(120)  NOT NULL,
    unit_of_measure  VARCHAR(20)   NOT NULL,
    current_quantity NUMERIC(15,3) NOT NULL,
    minimum_quantity NUMERIC(15,3) NOT NULL,
    status           VARCHAR(20)   NOT NULL,
    created_at       TIMESTAMPTZ   NOT NULL,
    updated_at       TIMESTAMPTZ   NOT NULL,
    version          BIGINT        NOT NULL
);

-- Nome único (INV-ITEM-001): reforça no banco a unicidade garantida no domínio (StockItemUniquenessService).
CREATE UNIQUE INDEX ux_stock_item_name ON stock_item (name);
CREATE INDEX idx_stock_item_status     ON stock_item (status);

CREATE TABLE stock_movement (
    id            UUID          PRIMARY KEY,
    stock_item_id UUID          NOT NULL REFERENCES stock_item (id),
    type          VARCHAR(20)   NOT NULL,
    quantity      NUMERIC(15,3) NOT NULL,
    reason        VARCHAR(255),
    order_id      UUID,
    product_id    UUID,
    occurred_at   TIMESTAMPTZ   NOT NULL
);

CREATE INDEX idx_movement_item_time ON stock_movement (stock_item_id, occurred_at);
CREATE INDEX idx_movement_item_type ON stock_movement (stock_item_id, type);

CREATE TABLE recipe (
    id         UUID PRIMARY KEY,
    product_id UUID NOT NULL
);

-- Uma ficha técnica por produto.
CREATE UNIQUE INDEX ux_recipe_product_id ON recipe (product_id);

CREATE TABLE recipe_item (
    id                UUID          PRIMARY KEY,
    recipe_id         UUID          NOT NULL REFERENCES recipe (id) ON DELETE CASCADE,
    stock_item_id     UUID          NOT NULL REFERENCES stock_item (id),
    quantity_per_unit NUMERIC(15,3) NOT NULL
);

-- Um insumo não se repete na mesma ficha.
CREATE UNIQUE INDEX ux_recipe_item_recipe_stock ON recipe_item (recipe_id, stock_item_id);

CREATE TABLE order_consumption (
    id          UUID        PRIMARY KEY,
    order_id    UUID        NOT NULL,
    consumed_at TIMESTAMPTZ NOT NULL
);

-- Uma baixa por pedido (dedup).
CREATE UNIQUE INDEX ux_order_consumption_order_id ON order_consumption (order_id);

CREATE TABLE order_consumption_item (
    id                   UUID          PRIMARY KEY,
    order_consumption_id UUID          NOT NULL REFERENCES order_consumption (id) ON DELETE CASCADE,
    product_id           UUID          NOT NULL,
    stock_item_id        UUID,
    quantity             NUMERIC(15,3),
    ignored              BOOLEAN       NOT NULL
);

CREATE INDEX idx_consumption_item_parent ON order_consumption_item (order_consumption_id);
