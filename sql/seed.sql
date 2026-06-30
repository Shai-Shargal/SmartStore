-- SmartStore demo seed data
-- Run: psql -d smartstore -f sql/seed.sql

-- Categories
INSERT INTO category (name, description) VALUES
  ('Electronics',   'Phones, laptops, tablets and gadgets'),
  ('Clothing',      'Men and women fashion'),
  ('Home & Garden', 'Furniture, tools, and outdoor'),
  ('Books',         'Fiction, textbooks, and more')
ON CONFLICT (name) DO NOTHING;

-- Products and everything else via a DO block so we can look up real IDs
DO $$
DECLARE
  cat_elec INT; cat_cloth INT; cat_home INT; cat_books INT;
  c1 INT; c2 INT; c3 INT; c4 INT; c5 INT; c6 INT;
  p_macbook INT; p_iphone INT; p_tv INT; p_airpods INT;
  p_nike INT; p_levis INT; p_ikea INT; p_bosch INT;
  p_clean INT; p_pragma INT; p_ddia INT;
  o1 INT; o2 INT; o3 INT; o4 INT; o5 INT;
BEGIN
  SELECT category_id INTO cat_elec  FROM category WHERE name = 'Electronics';
  SELECT category_id INTO cat_cloth FROM category WHERE name = 'Clothing';
  SELECT category_id INTO cat_home  FROM category WHERE name = 'Home & Garden';
  SELECT category_id INTO cat_books FROM category WHERE name = 'Books';

  -- Products
  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('MacBook Pro 14"',                      'Apple M3 Pro, 18GB RAM',            9999.99,  15, cat_elec)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_macbook;
  IF p_macbook IS NULL THEN SELECT product_id INTO p_macbook FROM product WHERE name = 'MacBook Pro 14"'; END IF;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('iPhone 15 Pro', 'A17 Pro chip, 256GB', 4299.00, 30, cat_elec)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_iphone;
  IF p_iphone IS NULL THEN SELECT product_id INTO p_iphone FROM product WHERE name = 'iPhone 15 Pro'; END IF;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('Samsung 4K TV 55"', 'QLED, 120Hz, Smart TV', 3199.00, 8, cat_elec)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_tv;
  IF p_tv IS NULL THEN SELECT product_id INTO p_tv FROM product WHERE name = 'Samsung 4K TV 55"'; END IF;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('AirPods Pro', 'Active noise cancellation', 999.00, 50, cat_elec)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_airpods;
  IF p_airpods IS NULL THEN SELECT product_id INTO p_airpods FROM product WHERE name = 'AirPods Pro'; END IF;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('Nike Air Max 270', 'Running shoes, sizes 40-46', 549.00, 40, cat_cloth)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_nike;
  IF p_nike IS NULL THEN SELECT product_id INTO p_nike FROM product WHERE name = 'Nike Air Max 270'; END IF;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('Levi''s 501 Jeans', 'Classic straight fit, blue', 299.00, 60, cat_cloth)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_levis;
  IF p_levis IS NULL THEN SELECT product_id INTO p_levis FROM product WHERE name = 'Levi''s 501 Jeans'; END IF;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('Adidas Hoodie', 'Trefoil logo, black, S-XL', 249.00, 35, cat_cloth)
    ON CONFLICT DO NOTHING;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('IKEA KALLAX Shelf', '4-cube storage unit, white', 399.00, 12, cat_home)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_ikea;
  IF p_ikea IS NULL THEN SELECT product_id INTO p_ikea FROM product WHERE name = 'IKEA KALLAX Shelf'; END IF;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('Bosch Drill Set', 'Cordless 18V + 25 bits', 799.00, 9, cat_home)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_bosch;
  IF p_bosch IS NULL THEN SELECT product_id INTO p_bosch FROM product WHERE name = 'Bosch Drill Set'; END IF;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('Clean Code', 'Robert C. Martin, paperback', 89.00, 100, cat_books)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_clean;
  IF p_clean IS NULL THEN SELECT product_id INTO p_clean FROM product WHERE name = 'Clean Code'; END IF;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('The Pragmatic Programmer', 'Hunt & Thomas, 20th edition', 99.00, 80, cat_books)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_pragma;
  IF p_pragma IS NULL THEN SELECT product_id INTO p_pragma FROM product WHERE name = 'The Pragmatic Programmer'; END IF;

  INSERT INTO product (name, description, price, stock_qty, category_id) VALUES
    ('Designing Data-Intensive Applications', 'Martin Kleppmann', 119.00, 45, cat_books)
    ON CONFLICT DO NOTHING RETURNING product_id INTO p_ddia;
  IF p_ddia IS NULL THEN SELECT product_id INTO p_ddia FROM product WHERE name = 'Designing Data-Intensive Applications'; END IF;

  -- Customers
  INSERT INTO customer (first_name, last_name, email, phone, street, city, country)
    VALUES ('Shai', 'Shargal', 'shai@demo.com', '050-1234567', '1 Tech St', 'Tel Aviv', 'Israel')
    ON CONFLICT (email) DO NOTHING RETURNING customer_id INTO c1;
  IF c1 IS NULL THEN SELECT customer_id INTO c1 FROM customer WHERE email = 'shai@demo.com'; END IF;

  INSERT INTO customer (first_name, last_name, email, phone, street, city, country)
    VALUES ('Dana', 'Cohen', 'dana@demo.com', '052-9876543', '5 Herzl Blvd', 'Jerusalem', 'Israel')
    ON CONFLICT (email) DO NOTHING RETURNING customer_id INTO c2;
  IF c2 IS NULL THEN SELECT customer_id INTO c2 FROM customer WHERE email = 'dana@demo.com'; END IF;

  INSERT INTO customer (first_name, last_name, email, phone, street, city, country)
    VALUES ('Yossi', 'Levi', 'yossi@demo.com', '054-1112233', '12 Ben Yehuda', 'Haifa', 'Israel')
    ON CONFLICT (email) DO NOTHING RETURNING customer_id INTO c3;
  IF c3 IS NULL THEN SELECT customer_id INTO c3 FROM customer WHERE email = 'yossi@demo.com'; END IF;

  INSERT INTO customer (first_name, last_name, email, phone, street, city, country)
    VALUES ('Michal', 'Goldberg', 'michal@demo.com', '053-4445566', '3 Dizengoff St', 'Tel Aviv', 'Israel')
    ON CONFLICT (email) DO NOTHING RETURNING customer_id INTO c4;
  IF c4 IS NULL THEN SELECT customer_id INTO c4 FROM customer WHERE email = 'michal@demo.com'; END IF;

  INSERT INTO customer (first_name, last_name, email, phone, street, city, country)
    VALUES ('Avi', 'Mizrahi', 'avi@demo.com', '058-7778899', '8 Allenby St', 'Beer Sheva', 'Israel')
    ON CONFLICT (email) DO NOTHING RETURNING customer_id INTO c5;
  IF c5 IS NULL THEN SELECT customer_id INTO c5 FROM customer WHERE email = 'avi@demo.com'; END IF;

  INSERT INTO customer (first_name, last_name, email, phone, street, city, country)
    VALUES ('Noa', 'Bar', 'noa@demo.com', '050-3334455', '20 Jaffa Rd', 'Jerusalem', 'Israel')
    ON CONFLICT (email) DO NOTHING RETURNING customer_id INTO c6;
  IF c6 IS NULL THEN SELECT customer_id INTO c6 FROM customer WHERE email = 'noa@demo.com'; END IF;

  -- Orders (only insert if customers and products resolved cleanly)
  IF c1 IS NOT NULL AND p_macbook IS NOT NULL AND p_airpods IS NOT NULL THEN
    INSERT INTO "order" (customer_id, order_date, status, total_amount)
      VALUES (c1, NOW() - INTERVAL '5 days', 'delivered', 10998.99) RETURNING order_id INTO o1;
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o1, p_macbook, 1, 9999.99);
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o1, p_airpods, 1,  999.00);
  END IF;

  IF c2 IS NOT NULL AND p_iphone IS NOT NULL AND p_levis IS NOT NULL THEN
    INSERT INTO "order" (customer_id, order_date, status, total_amount)
      VALUES (c2, NOW() - INTERVAL '3 days', 'shipped', 4897.00) RETURNING order_id INTO o2;
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o2, p_iphone, 1, 4299.00);
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o2, p_levis,  2,  299.00);
  END IF;

  IF c3 IS NOT NULL AND p_tv IS NOT NULL AND p_ikea IS NOT NULL THEN
    INSERT INTO "order" (customer_id, order_date, status, total_amount)
      VALUES (c3, NOW() - INTERVAL '1 day', 'processing', 3997.00) RETURNING order_id INTO o3;
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o3, p_tv,   1, 3199.00);
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o3, p_ikea, 2,  399.00);
  END IF;

  IF c4 IS NOT NULL AND p_clean IS NOT NULL AND p_pragma IS NOT NULL AND p_ddia IS NOT NULL THEN
    INSERT INTO "order" (customer_id, order_date, status, total_amount)
      VALUES (c4, NOW() - INTERVAL '2 hours', 'pending', 396.00) RETURNING order_id INTO o4;
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o4, p_clean,  2,  89.00);
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o4, p_pragma, 1,  99.00);
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o4, p_ddia,   1, 119.00);
  END IF;

  IF c5 IS NOT NULL AND p_nike IS NOT NULL AND p_bosch IS NOT NULL THEN
    INSERT INTO "order" (customer_id, order_date, status, total_amount)
      VALUES (c5, NOW() - INTERVAL '1 hour', 'pending', 1348.00) RETURNING order_id INTO o5;
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o5, p_nike,  1, 549.00);
    INSERT INTO order_item (order_id, product_id, quantity, unit_price) VALUES (o5, p_bosch, 1, 799.00);
  END IF;

  RAISE NOTICE 'Seed complete.';
END $$;
