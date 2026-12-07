-- Feature 010-payments: bounded context `payment`.
-- Liquidação financeira de um pedido. Sem FK cross-context (PAY-INTEG-003): order_id é UUID opaco,
-- resolvido no registro pela ACL. O snapshot imutável (valor líquido + forma), copiado no registro,
-- torna o pagamento imune a mudanças posteriores no pedido/cupom. Tabela única do contexto (sem FK).

CREATE TABLE payment (
    id             UUID          PRIMARY KEY,
    order_id       UUID          NOT NULL,
    amount         NUMERIC(12,2) NOT NULL,
    method         VARCHAR(10)   NOT NULL,
    status         VARCHAR(20)   NOT NULL,
    failure_reason VARCHAR(255),
    refund_reason  VARCHAR(255),
    registered_at  TIMESTAMPTZ   NOT NULL,
    paid_at        TIMESTAMPTZ,
    failed_at      TIMESTAMPTZ,
    refunded_at    TIMESTAMPTZ,
    version        BIGINT        NOT NULL
);

-- Um pagamento por pedido (PAY-REGISTER-001): reforça no banco a unicidade garantida no domínio
-- (PaymentUniquenessService) — rede de segurança contra corrida no registro (PAY-CONC-001).
CREATE UNIQUE INDEX ux_payment_order_id ON payment (order_id);
CREATE INDEX idx_payment_status         ON payment (status);
CREATE INDEX idx_payment_method         ON payment (method);
