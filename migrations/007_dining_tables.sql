USE restaurant_management;

-- The list of dining tables. Each table shows as free, occupied or waiting for payment
-- on the Tables screen, based on its open table orders (FR-58).
CREATE TABLE IF NOT EXISTS dining_tables (
    id INT AUTO_INCREMENT PRIMARY KEY,
    table_number VARCHAR(20) NOT NULL UNIQUE
);
