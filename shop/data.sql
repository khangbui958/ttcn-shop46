USE shop_nhom46;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE order_items;
TRUNCATE TABLE orders;
TRUNCATE TABLE cart_items;
TRUNCATE TABLE products;
TRUNCATE TABLE categories;
SET FOREIGN_KEY_CHECKS = 1;

-- Thứ tự dòng = Class ID + 1 (id 1 = pants = class 0 ... id 15 = scarf = class 14)
INSERT INTO categories (category_code, category_name) VALUES
  ('pants', 'Quần dài'),
  ('t_shirt', 'Áo thun'),
  ('top', 'Áo kiểu khác'),
  ('jacket', 'Áo khoác'),
  ('shirt', 'Áo sơ mi'),
  ('dress', 'Váy liền/đầm'),
  ('hoodie', 'Áo hoodie'),
  ('shorts', 'Quần short'),
  ('sweater', 'Áo len'),
  ('skirt', 'Chân váy'),
  ('bag', 'Túi'),
  ('cardigan', 'Áo cardigan'),
  ('hat', 'Mũ'),
  ('vest', 'Áo vest/ghi-lê'),
  ('scarf', 'Khăn');

-- 16 san pham mau tu file San_pham_mau_Nhom46.xlsx
INSERT INTO products (category_id, name, description, price, stock, dominant_color, image_url, active) VALUES
((SELECT id FROM categories WHERE category_code='jacket'), 'Áo khoác gió', 'Áo khoác màu xám nhạt, tay dài', 450000, 50, 'gray', '/images/products/jacket_01.jpg', 1),
((SELECT id FROM categories WHERE category_code='pants'), 'Quần thể thao', 'Quần dài màu xanh lá, ống đứng.', 230000, 46, 'green', '/images/products/pants_01.jpg', 1),
((SELECT id FROM categories WHERE category_code='shirt'), 'Áo sơ mi dài tay', 'Áo sơ mi màu đen, tay dài', 350000, 20, 'black', '/images/products/shirt_01.jpg', 1),
((SELECT id FROM categories WHERE category_code='t_shirt'), 'Áo phông trơn', 'Áo thun màu đen, cổ tròn', 200000, 60, 'black', '/images/products/t_shirt_01.jpg', 1),
((SELECT id FROM categories WHERE category_code='jacket'), 'Áo khoác', 'Áo khoác màu trắng, kiểu dáng hiện đại', 470000, 23, 'white', '/images/products/jacket_02.jpg', 1),
((SELECT id FROM categories WHERE category_code='pants'), 'Quần jean', 'Quần dài màu trắng, dáng ôm', 400000, 19, 'white', '/images/products/pants_02.jpg', 1),
((SELECT id FROM categories WHERE category_code='shirt'), 'Áo sơ mi dài tay', 'Áo sơ mi màu trắng, tay dài.', 370000, 45, 'white', '/images/products/shirt_02.jpg', 1),
((SELECT id FROM categories WHERE category_code='t_shirt'), 'Áo phông', 'Áo thun màu xanh da trời, tay ngắn', 300000, 72, 'blue', '/images/products/t_shirt_02.jpg', 1),
((SELECT id FROM categories WHERE category_code='jacket'), 'Áo khoác phao', 'Áo khoác màu vàng, cổ cao', 600000, 36, 'yellow', '/images/products/jacket_03.jpg', 1),
((SELECT id FROM categories WHERE category_code='pants'), 'Quần da', 'Quần dài da màu nâu, dáng ôm', 450000, 20, 'brown', '/images/products/pants_03.jpg', 1),
((SELECT id FROM categories WHERE category_code='shirt'), 'Áo sơ mi cộc tay', 'Áo sơ mi màu xanh dương, tay ngắn.', 360000, 0, 'blue', '/images/products/shirt_03.jpg', 1),
((SELECT id FROM categories WHERE category_code='t_shirt'), 'Áo phông trơn', 'Áo thun màu hồng, có logo nhỏ trước ngực', 240000, 15, 'pink', '/images/products/t_shirt_03.jpg', 1),
((SELECT id FROM categories WHERE category_code='jacket'), 'Áo khoác', 'Áo khoác màu đen, phong cách trẻ trung', 550000, 55, 'black', '/images/products/jacket_04.jpg', 1),
((SELECT id FROM categories WHERE category_code='pants'), 'Quần jean', 'Quần jean màu xanh đậm, dáng ôm', 470000, 60, 'black', '/images/products/pants_04.jpg', 1),
((SELECT id FROM categories WHERE category_code='shirt'), 'Áo sơ mi dài tay', 'Áo sơ mi màu xanh lá, tay dài.', 400000, 38, 'green', '/images/products/shirt_04.jpg', 1),
((SELECT id FROM categories WHERE category_code='t_shirt'), 'Áo phông trơn', 'Áo thun màu trắng, cổ tròn', 200000, 10, 'white', '/images/products/t_shirt_04.jpg', 1);

SELECT c.category_code, COUNT(p.id) AS so_san_pham FROM categories c LEFT JOIN products p ON p.category_id = c.id GROUP BY c.id, c.category_code ORDER BY c.id;
