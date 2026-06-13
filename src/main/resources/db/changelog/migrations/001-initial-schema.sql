--liquibase formatted sql

--changeset dev:001-create-orders-table
CREATE TABLE orders (
    id          UUID            PRIMARY KEY,
    customer_id UUID            NOT NULL,
    status      VARCHAR(50)     NOT NULL,
    total_amount NUMERIC(19, 2) NOT NULL,
    created_at  TIMESTAMP       NOT NULL,
    updated_at  TIMESTAMP       NOT NULL
);

--changeset dev:002-create-order-items-table
CREATE TABLE order_items (
    id          UUID            PRIMARY KEY,
    order_id    UUID            NOT NULL REFERENCES orders(id),
    product_id  UUID            NOT NULL,
    quantity    INTEGER         NOT NULL,
    unit_price  NUMERIC(19, 2)  NOT NULL,
    total_price NUMERIC(19, 2)  NOT NULL
);

--changeset dev:003-add-order-status-index
CREATE INDEX idx_orders_status ON orders(status);

--changeset dev:004-add-order-customer-index
CREATE INDEX idx_orders_customer_id ON orders(customer_id);
