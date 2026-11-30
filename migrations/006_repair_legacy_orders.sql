USE restaurant_management;

-- Repairs an `orders` table created by an older version of the project.
-- That table had a free-text `customer_name` column and none of the cashier,
-- order-type or cancellation columns the application now uses.
-- Run this ONCE against an existing legacy database. A fresh database should
-- be created from database_schema.sql instead (do not run migrations there).

ALTER TABLE orders
    ADD COLUMN cashier_id INT NULL AFTER id,
    ADD COLUMN customer_id INT NULL AFTER cashier_id,
    ADD COLUMN order_type ENUM('TABLE', 'REMOTE') NOT NULL DEFAULT 'TABLE' AFTER total_amount,
    ADD COLUMN table_number VARCHAR(20) NULL AFTER order_type,
    ADD COLUMN delivery_address VARCHAR(255) NULL AFTER table_number,
    ADD COLUMN completed_at TIMESTAMP NULL AFTER created_at,
    ADD COLUMN cancel_reason VARCHAR(255) NULL,
    ADD COLUMN cancelled_at TIMESTAMP NULL;

-- Keep the old value for reference, but make it clear the app no longer reads it.
ALTER TABLE orders
    CHANGE COLUMN customer_name legacy_customer_name VARCHAR(100) NULL;

-- Convert old statuses to the current status flow.
ALTER TABLE orders
    MODIFY status ENUM('PENDING', 'COMPLETED', 'CANCELLED', 'PLACED',
                       'SENT_TO_KITCHEN', 'READY', 'OUT_FOR_DELIVERY', 'PAID')
    NOT NULL DEFAULT 'PENDING';

UPDATE orders SET status = 'PLACED' WHERE status = 'PENDING';

ALTER TABLE orders
    MODIFY status ENUM('PLACED', 'SENT_TO_KITCHEN', 'READY', 'OUT_FOR_DELIVERY',
                       'PAID', 'COMPLETED', 'CANCELLED')
    NOT NULL DEFAULT 'PLACED';

ALTER TABLE orders
    ADD CONSTRAINT fk_orders_cashier FOREIGN KEY (cashier_id) REFERENCES users(id),
    ADD CONSTRAINT fk_orders_customer FOREIGN KEY (customer_id) REFERENCES users(id);
