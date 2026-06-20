-- Demo users for analytics app (password: password123)
-- Run: mysql -u merchant -p merchant_db < scripts/seed_users.sql

-- BCrypt hash for "password123" (cost 10)
SET @pwd = '$2a$10$GBiEs1Xgz02vSyis4uFJKe71m5rSbZygYC9Gsnp50vIsP15VrmmbK';

INSERT INTO users (email, password, name)
VALUES
  ('alice@demo.com',  @pwd, 'Alice Merchant'),
  ('bob@demo.com',    @pwd, 'Bob Trader'),
  ('carol@demo.com',  @pwd, 'Carol Analytics'),
  ('dev@analytics.io', @pwd, 'Dev Analyst'),
  ('ops@analytics.io', @pwd, 'Ops Manager')
ON DUPLICATE KEY UPDATE
  password = VALUES(password),
  name = VALUES(name);

SELECT id, email, name FROM users ORDER BY id;
