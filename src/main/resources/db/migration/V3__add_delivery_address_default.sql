

ALTER TABLE delivery_address ADD COLUMN is_default BOOLEAN NOT NULL DEFAULT false;

UPDATE delivery_address d
SET is_default = true
WHERE d.id = (
    SELECT d2.id
    FROM delivery_address d2
    WHERE d2.customer_id = d.customer_id
    ORDER BY d2.id
    LIMIT 1
);

CREATE INDEX ix_address_default_per_customer
    ON delivery_address (customer_id)
    WHERE is_default;
