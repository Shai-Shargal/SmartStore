-- SmartStore views
-- Run: psql -d smartstore -f sql/views.sql

-- Product catalog enriched with category name and stock status
CREATE OR REPLACE VIEW vw_product_catalog AS
SELECT
    p.product_id,
    p.name                                              AS product_name,
    p.description,
    p.price,
    p.stock_qty,
    c.name                                              AS category_name,
    CASE WHEN p.stock_qty < 10 THEN 'LOW' ELSE 'OK' END AS stock_status
FROM product p
JOIN category c USING (category_id);

-- Order summary with customer name and item count
CREATE OR REPLACE VIEW vw_order_summary AS
SELECT
    o.order_id,
    c.customer_id,
    c.first_name || ' ' || c.last_name                 AS customer_name,
    c.email,
    o.order_date,
    o.status,
    o.total_amount,
    COUNT(oi.order_item_id)                             AS item_count
FROM "order" o
JOIN customer c USING (customer_id)
JOIN order_item oi USING (order_id)
GROUP BY o.order_id, c.customer_id, c.first_name, c.last_name, c.email,
         o.order_date, o.status, o.total_amount;

-- Customer stats: total orders and total spent
CREATE OR REPLACE VIEW vw_customer_stats AS
SELECT
    c.customer_id,
    c.first_name || ' ' || c.last_name                 AS customer_name,
    c.email,
    c.city,
    COUNT(DISTINCT o.order_id)                          AS total_orders,
    COALESCE(SUM(o.total_amount), 0)                    AS total_spent
FROM customer c
LEFT JOIN "order" o USING (customer_id)
GROUP BY c.customer_id, c.first_name, c.last_name, c.email, c.city;

-- Best-selling products with category and revenue
CREATE OR REPLACE VIEW vw_best_sellers AS
SELECT
    p.product_id,
    p.name                                              AS product_name,
    cat.name                                            AS category_name,
    SUM(oi.quantity)                                    AS total_sold,
    SUM(oi.quantity * oi.unit_price)                    AS total_revenue
FROM product p
JOIN order_item oi USING (product_id)
JOIN "order" o USING (order_id)
JOIN category cat USING (category_id)
WHERE o.status != 'cancelled'
GROUP BY p.product_id, p.name, cat.name
ORDER BY total_sold DESC;

-- Revenue breakdown per category
CREATE OR REPLACE VIEW vw_revenue_by_category AS
SELECT
    cat.name                                            AS category_name,
    COUNT(DISTINCT o.order_id)                          AS total_orders,
    SUM(oi.quantity)                                    AS units_sold,
    SUM(oi.quantity * oi.unit_price)                    AS total_revenue
FROM category cat
JOIN product p USING (category_id)
JOIN order_item oi USING (product_id)
JOIN "order" o USING (order_id)
WHERE o.status != 'cancelled'
GROUP BY cat.name
ORDER BY total_revenue DESC;
