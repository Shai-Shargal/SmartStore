-- sql/schema.sql
-- Shared DDL applied to both smartstore and smartstore_test

CREATE TABLE IF NOT EXISTS customer (
    customer_id  SERIAL PRIMARY KEY,
    first_name   VARCHAR(50)  NOT NULL,
    last_name    VARCHAR(50)  NOT NULL,
    email        VARCHAR(100) UNIQUE NOT NULL,
    phone        VARCHAR(20),
    street       VARCHAR(100),
    city         VARCHAR(50),
    country      VARCHAR(50)
);

CREATE TABLE IF NOT EXISTS category (
    category_id  SERIAL PRIMARY KEY,
    name         VARCHAR(50) UNIQUE NOT NULL,
    description  TEXT
);

CREATE TABLE IF NOT EXISTS product (
    product_id   SERIAL PRIMARY KEY,
    name         VARCHAR(100) NOT NULL,
    description  TEXT,
    price        NUMERIC(10,2) NOT NULL CHECK (price >= 0),
    stock_qty    INT NOT NULL DEFAULT 0 CHECK (stock_qty >= 0),
    category_id  INT REFERENCES category(category_id)
);

CREATE TABLE IF NOT EXISTS "order" (
    order_id      SERIAL PRIMARY KEY,
    customer_id   INT REFERENCES customer(customer_id),
    order_date    TIMESTAMP DEFAULT NOW(),
    status        VARCHAR(20) DEFAULT 'pending',
    total_amount  NUMERIC(10,2) DEFAULT 0
);

CREATE TABLE IF NOT EXISTS order_item (
    order_item_id SERIAL PRIMARY KEY,
    order_id      INT REFERENCES "order"(order_id),
    product_id    INT REFERENCES product(product_id),
    quantity      INT NOT NULL CHECK (quantity > 0),
    unit_price    NUMERIC(10,2) NOT NULL
);

-- Trigger: decrement stock when an order_item is inserted
CREATE OR REPLACE FUNCTION decrease_stock()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE product
    SET stock_qty = stock_qty - NEW.quantity
    WHERE product_id = NEW.product_id;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

DROP TRIGGER IF EXISTS trg_decrease_stock ON order_item;
CREATE TRIGGER trg_decrease_stock
AFTER INSERT ON order_item
FOR EACH ROW EXECUTE FUNCTION decrease_stock();
