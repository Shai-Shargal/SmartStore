-- sql/queries.sql
-- 10 required analytical queries

-- Q1: All products with their category name
SELECT p.product_id, p.name AS product, c.name AS category, p.price, p.stock_qty
FROM product p
LEFT JOIN category c ON p.category_id = c.category_id
ORDER BY p.product_id;

-- Q2: All orders for a specific customer
SELECT o.order_id, o.order_date, o.status, o.total_amount
FROM "order" o
WHERE o.customer_id = :customer_id
ORDER BY o.order_date DESC;

-- Q3: Top 5 best-selling products by total quantity sold
SELECT p.product_id, p.name, SUM(oi.quantity) AS total_sold
FROM order_item oi
JOIN product p ON oi.product_id = p.product_id
GROUP BY p.product_id, p.name
ORDER BY total_sold DESC
LIMIT 5;

-- Q4: Customers who spent more than a given amount
SELECT c.customer_id, c.first_name, c.last_name, SUM(o.total_amount) AS total_spent
FROM customer c
JOIN "order" o ON c.customer_id = o.customer_id
GROUP BY c.customer_id, c.first_name, c.last_name
HAVING SUM(o.total_amount) > :min_amount
ORDER BY total_spent DESC;

-- Q5: Products with low stock (qty < 10)
SELECT product_id, name, stock_qty
FROM product
WHERE stock_qty < 10
ORDER BY stock_qty;

-- Q6: All orders with status = 'pending'
SELECT o.order_id, c.first_name, c.last_name, o.order_date, o.total_amount
FROM "order" o
JOIN customer c ON o.customer_id = c.customer_id
WHERE o.status = 'pending'
ORDER BY o.order_date;

-- Q7: Total revenue per category
SELECT c.name AS category, SUM(oi.unit_price * oi.quantity) AS revenue
FROM order_item oi
JOIN product p ON oi.product_id = p.product_id
JOIN category c ON p.category_id = c.category_id
GROUP BY c.name
ORDER BY revenue DESC;

-- Q8: Monthly revenue report
SELECT DATE_TRUNC('month', o.order_date) AS month, SUM(o.total_amount) AS revenue
FROM "order" o
GROUP BY DATE_TRUNC('month', o.order_date)
ORDER BY month DESC;

-- Q9: Full order details — customer + items + products
SELECT o.order_id, c.first_name, c.last_name,
       p.name AS product, oi.quantity, oi.unit_price,
       (oi.quantity * oi.unit_price) AS line_total,
       o.status, o.order_date
FROM "order" o
JOIN customer c ON o.customer_id = c.customer_id
JOIN order_item oi ON o.order_id = oi.order_id
JOIN product p ON oi.product_id = p.product_id
WHERE o.order_id = :order_id;

-- Q10: Customers who have never placed an order
SELECT c.customer_id, c.first_name, c.last_name, c.email
FROM customer c
LEFT JOIN "order" o ON c.customer_id = o.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_id;
