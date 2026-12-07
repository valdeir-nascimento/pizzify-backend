-- Feature 012-notifications: bounded context `notification`.
-- Avisos ao cliente sobre eventos do pedido (e-mail/SMS). Tabela autocontida (um agregado, sem filhos).
-- Sem FK cross-context (NOT-INTEG-001): order_id e customer_id são UUID opacos, resolvidos pela ACL de
-- entrada. O destinatário (recipient_name/recipient_address) e o conteúdo são SNAPSHOT imutável.

CREATE TABLE notification (
    id                  UUID         PRIMARY KEY,
    order_id            UUID         NOT NULL,
    customer_id         UUID         NOT NULL,
    recipient_name      VARCHAR(160) NOT NULL,
    recipient_address   VARCHAR(255) NOT NULL,
    channel             VARCHAR(20)  NOT NULL,
    event               VARCHAR(40)  NOT NULL,
    content             TEXT         NOT NULL,
    status              VARCHAR(20)  NOT NULL,
    attempt_count       INTEGER      NOT NULL,
    last_failure_reason VARCHAR(255),
    version             BIGINT       NOT NULL,
    created_at          TIMESTAMPTZ  NOT NULL,
    updated_at          TIMESTAMPTZ  NOT NULL,
    last_attempt_at     TIMESTAMPTZ
);

-- Idempotência (NOT-IDEMP-001): no máximo um aviso por (pedido, evento, canal). Reforça no banco a
-- unicidade garantida no domínio (NotificationUniquenessService).
CREATE UNIQUE INDEX ux_notification_order_event_channel ON notification (order_id, event, channel);

-- Listagem por pedido (histórico) e auditoria por filtro.
CREATE INDEX idx_notification_order      ON notification (order_id);
CREATE INDEX idx_notification_status     ON notification (status);
CREATE INDEX idx_notification_channel    ON notification (channel);
CREATE INDEX idx_notification_event      ON notification (event);
CREATE INDEX idx_notification_created_at ON notification (created_at);
