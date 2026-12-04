-- Tabelas do contexto Catálogo de Produtos (feature 004-product-catalog).

CREATE TABLE category (
    id          UUID         PRIMARY KEY,
    name        VARCHAR(60)  NOT NULL,
    status      VARCHAR(10)  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL,
    updated_at  TIMESTAMPTZ  NOT NULL,
    version     BIGINT       NOT NULL
);

-- Unicidade de nome de categoria (case-insensitive) entre TODAS as categorias.
CREATE UNIQUE INDEX ux_category_name ON category (lower(name));

CREATE TABLE product (
    id            UUID          PRIMARY KEY,
    name          VARCHAR(120)  NOT NULL,
    description   VARCHAR(500),
    price         NUMERIC(12,2) NOT NULL CHECK (price > 0),
    category_id   UUID          NOT NULL REFERENCES category (id),
    availability  VARCHAR(12)   NOT NULL,
    created_at    TIMESTAMPTZ   NOT NULL,
    updated_at    TIMESTAMPTZ   NOT NULL,
    version       BIGINT        NOT NULL
);

CREATE INDEX idx_product_category_id ON product (category_id);

-- Unicidade (nome, categoria) case-insensitive entre todos os produtos.
CREATE UNIQUE INDEX ux_product_name_per_category ON product (category_id, lower(name));

CREATE INDEX idx_product_availability ON product (availability);
