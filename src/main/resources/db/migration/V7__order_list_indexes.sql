-- DB-001: a listagem de pedidos filtra por status e/ou customer_id e ordena sempre por created_at DESC.
-- Índices compostos (filtro + chave de ordenação) permitem ler já ordenado, evitando o passo de sort.
-- Como o prefixo à esquerda de cada composto cobre as buscas por status/customer_id isolados, os índices
-- de coluna única anteriores (V5) tornam-se redundantes e são removidos para não duplicar manutenção.
-- Aditivo/reversível: reavaliar com EXPLAIN (ANALYZE) sob volume real.

DROP INDEX IF EXISTS idx_orders_status;
DROP INDEX IF EXISTS idx_orders_customer_id;

CREATE INDEX idx_orders_status_created   ON orders (status, created_at DESC);
CREATE INDEX idx_orders_customer_created ON orders (customer_id, created_at DESC);
