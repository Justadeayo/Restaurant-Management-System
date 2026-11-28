USE restaurant_management;

-- Unpaid orders can be cancelled by staff, with a reason kept for the record
ALTER TABLE orders
    ADD COLUMN cancel_reason VARCHAR(255) NULL,
    ADD COLUMN cancelled_at TIMESTAMP NULL;
