-- Feature 013-auth-access: bounded context `identity` (credenciais e acesso).
-- Independente dos demais contextos: sem FK cross-context. A senha é guardada apenas como hash BCrypt.
-- A conta tem um conjunto de papéis (>= 1), normalizado na tabela filha identity_account_role.

CREATE TABLE identity_account (
    id               UUID         PRIMARY KEY,
    login_identifier VARCHAR(320) NOT NULL,
    password_hash    VARCHAR(100) NOT NULL,
    status           VARCHAR(16)  NOT NULL,
    version          BIGINT       NOT NULL DEFAULT 0,
    created_at       TIMESTAMPTZ  NOT NULL,
    updated_at       TIMESTAMPTZ  NOT NULL
);

-- Identificador de login único (reforça no banco a unicidade garantida no domínio
-- LoginIdentifierUniquenessService — rede de segurança contra corrida na criação).
CREATE UNIQUE INDEX ux_identity_account_login ON identity_account (login_identifier);
CREATE INDEX ix_identity_account_status      ON identity_account (status);

CREATE TABLE identity_account_role (
    account_id UUID        NOT NULL REFERENCES identity_account (id) ON DELETE CASCADE,
    role       VARCHAR(16) NOT NULL,
    PRIMARY KEY (account_id, role)
);

-- Filtro de listagem por papel (FR-016).
CREATE INDEX ix_identity_account_role_role ON identity_account_role (role);
