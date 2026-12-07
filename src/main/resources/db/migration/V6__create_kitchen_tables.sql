-- Feature 006-kitchen-production: bounded context `kitchen`.
-- Comanda de produção (kitchen_ticket) + item da comanda (kitchen_ticket_item). Sem FK cross-context
-- (KIT-INTEG-002): order_id e product_id são UUIDs opacos, resolvidos na abertura pela ACL. O snapshot
-- de nome/quantidade torna a comanda imune a mudanças posteriores no pedido/catálogo.

CREATE TABLE kitchen_ticket (
    id           UUID         PRIMARY KEY,
    order_id     UUID         NOT NULL,
    status       VARCHAR(20)  NOT NULL,
    opened_at    TIMESTAMPTZ  NOT NULL,
    started_at   TIMESTAMPTZ,
    ready_at     TIMESTAMPTZ,
    cancelled_at TIMESTAMPTZ,
    version      BIGINT       NOT NULL
);

-- Uma comanda por pedido (KIT-OPEN-001): reforça no banco a unicidade garantida no domínio.
CREATE UNIQUE INDEX ux_kitchen_ticket_order_id ON kitchen_ticket (order_id);
CREATE INDEX idx_kitchen_ticket_status         ON kitchen_ticket (status);
-- Ordem da fila por chegada (KIT-QUEUE-001).
CREATE INDEX idx_kitchen_ticket_opened_at      ON kitchen_ticket (opened_at);

CREATE TABLE kitchen_ticket_item (
    id           UUID         PRIMARY KEY,
    ticket_id    UUID         NOT NULL REFERENCES kitchen_ticket (id) ON DELETE CASCADE,
    product_id   UUID         NOT NULL,
    product_name VARCHAR(120) NOT NULL,
    quantity     INT          NOT NULL,
    CONSTRAINT ck_kitchen_ticket_item_quantity_min CHECK (quantity >= 1)
);

CREATE INDEX idx_kitchen_ticket_item_ticket_id ON kitchen_ticket_item (ticket_id);
