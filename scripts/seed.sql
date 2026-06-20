-- ============================================================
-- seed.sql  –  Sample data for analytics app (merchant_db)
-- BCrypt hash for password "password123" (cost 10)
-- ============================================================

-- 1.  Users (BCrypt-hashed passwords so the app can log in)
INSERT IGNORE INTO users (email, password, name)
VALUES
  ('alice@demo.com',  '$2a$10$7EqJtq98hPqEX7fNZaFWoO4CvgM2yv8Jz0DxRkOTLbKpUqMxQtEie', 'Alice Merchant'),
  ('bob@demo.com',    '$2a$10$7EqJtq98hPqEX7fNZaFWoO4CvgM2yv8Jz0DxRkOTLbKpUqMxQtEie', 'Bob Trader'),
  ('carol@demo.com',  '$2a$10$7EqJtq98hPqEX7fNZaFWoO4CvgM2yv8Jz0DxRkOTLbKpUqMxQtEie', 'Carol Analytics');

-- 2.  Events – last 14 days, one row per user per event
INSERT IGNORE INTO events (user_id, event_type, page, metadata, timestamp)
SELECT u.id, 'page_view', '/dashboard',  '{"referrer":"google.com"}',              DATE_SUB(NOW(), INTERVAL 1  DAY) FROM users u WHERE u.email IN ('alice@demo.com','bob@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'page_view', '/products',   '{"referrer":"direct"}',                  DATE_SUB(NOW(), INTERVAL 1  DAY) FROM users u WHERE u.email IN ('alice@demo.com','bob@demo.com') UNION ALL
SELECT u.id, 'click',     '/dashboard',  '{"element":"btn-export"}',               DATE_SUB(NOW(), INTERVAL 1  DAY) FROM users u WHERE u.email = 'alice@demo.com' UNION ALL
SELECT u.id, 'page_view', '/analytics',  '{"referrer":"/dashboard"}',              DATE_SUB(NOW(), INTERVAL 2  DAY) FROM users u WHERE u.email IN ('alice@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'page_view', '/dashboard',  '{"referrer":"twitter.com"}',             DATE_SUB(NOW(), INTERVAL 2  DAY) FROM users u WHERE u.email = 'bob@demo.com' UNION ALL
SELECT u.id, 'click',     '/products',   '{"element":"add-to-cart","product_id":"42"}', DATE_SUB(NOW(), INTERVAL 2 DAY) FROM users u WHERE u.email IN ('bob@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'page_view', '/checkout',   '{"referrer":"/products"}',               DATE_SUB(NOW(), INTERVAL 3  DAY) FROM users u WHERE u.email IN ('alice@demo.com','bob@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'custom',    '/checkout',   '{"name":"purchase_complete","amount":129.99}', DATE_SUB(NOW(), INTERVAL 3 DAY) FROM users u WHERE u.email = 'alice@demo.com' UNION ALL
SELECT u.id, 'page_view', '/dashboard',  '{"referrer":"email"}',                   DATE_SUB(NOW(), INTERVAL 4  DAY) FROM users u WHERE u.email IN ('alice@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'page_view', '/profile',    '{"referrer":"/dashboard"}',              DATE_SUB(NOW(), INTERVAL 4  DAY) FROM users u WHERE u.email = 'bob@demo.com' UNION ALL
SELECT u.id, 'click',     '/profile',    '{"element":"save-profile"}',             DATE_SUB(NOW(), INTERVAL 5  DAY) FROM users u WHERE u.email IN ('alice@demo.com','bob@demo.com') UNION ALL
SELECT u.id, 'page_view', '/analytics',  '{"referrer":"google.com"}',              DATE_SUB(NOW(), INTERVAL 5  DAY) FROM users u WHERE u.email = 'carol@demo.com' UNION ALL
SELECT u.id, 'page_view', '/dashboard',  '{"referrer":"direct"}',                  DATE_SUB(NOW(), INTERVAL 6  DAY) FROM users u WHERE u.email IN ('alice@demo.com','bob@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'click',     '/analytics',  '{"element":"filter-date"}',              DATE_SUB(NOW(), INTERVAL 6  DAY) FROM users u WHERE u.email = 'alice@demo.com' UNION ALL
SELECT u.id, 'page_view', '/products',   '{"referrer":"instagram.com"}',           DATE_SUB(NOW(), INTERVAL 7  DAY) FROM users u WHERE u.email IN ('bob@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'click',     '/products',   '{"element":"add-to-cart","product_id":"17"}', DATE_SUB(NOW(), INTERVAL 7 DAY) FROM users u WHERE u.email = 'alice@demo.com' UNION ALL
SELECT u.id, 'page_view', '/checkout',   '{"referrer":"/products"}',               DATE_SUB(NOW(), INTERVAL 8  DAY) FROM users u WHERE u.email IN ('alice@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'custom',    '/checkout',   '{"name":"purchase_complete","amount":79.99}',  DATE_SUB(NOW(), INTERVAL 8  DAY) FROM users u WHERE u.email = 'bob@demo.com' UNION ALL
SELECT u.id, 'page_view', '/dashboard',  '{"referrer":"google.com"}',              DATE_SUB(NOW(), INTERVAL 9  DAY) FROM users u WHERE u.email IN ('alice@demo.com','bob@demo.com') UNION ALL
SELECT u.id, 'page_view', '/analytics',  '{"referrer":"/dashboard"}',              DATE_SUB(NOW(), INTERVAL 9  DAY) FROM users u WHERE u.email = 'carol@demo.com' UNION ALL
SELECT u.id, 'click',     '/dashboard',  '{"element":"chart-zoom"}',               DATE_SUB(NOW(), INTERVAL 10 DAY) FROM users u WHERE u.email IN ('alice@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'page_view', '/profile',    '{"referrer":"/settings"}',               DATE_SUB(NOW(), INTERVAL 10 DAY) FROM users u WHERE u.email = 'bob@demo.com' UNION ALL
SELECT u.id, 'page_view', '/settings',   '{"referrer":"/profile"}',                DATE_SUB(NOW(), INTERVAL 11 DAY) FROM users u WHERE u.email IN ('alice@demo.com','bob@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'page_view', '/dashboard',  '{"referrer":"direct"}',                  DATE_SUB(NOW(), INTERVAL 12 DAY) FROM users u WHERE u.email IN ('alice@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'page_view', '/products',   '{"referrer":"google.com"}',              DATE_SUB(NOW(), INTERVAL 13 DAY) FROM users u WHERE u.email = 'bob@demo.com' UNION ALL
SELECT u.id, 'click',     '/products',   '{"element":"view-details","product_id":"9"}', DATE_SUB(NOW(), INTERVAL 13 DAY) FROM users u WHERE u.email IN ('alice@demo.com','carol@demo.com') UNION ALL
SELECT u.id, 'page_view', '/checkout',   '{"referrer":"/products"}',               DATE_SUB(NOW(), INTERVAL 14 DAY) FROM users u WHERE u.email IN ('alice@demo.com','bob@demo.com') UNION ALL
SELECT u.id, 'custom',    '/checkout',   '{"name":"purchase_complete","amount":249.00}', DATE_SUB(NOW(), INTERVAL 14 DAY) FROM users u WHERE u.email = 'carol@demo.com';

SELECT CONCAT('Seeded ', COUNT(*), ' events into merchant_db') AS status FROM events;
