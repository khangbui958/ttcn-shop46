
USE shop_nhom46;
ALTER TABLE orders
  ADD COLUMN payment_method VARCHAR(20) NOT NULL DEFAULT 'COD' AFTER status,
  ADD COLUMN note VARCHAR(255) NULL AFTER payment_method;
