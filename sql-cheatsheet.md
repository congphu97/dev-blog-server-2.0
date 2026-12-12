# Học SQL cơ bản - Cheat Sheet

> Tất cả ví dụ dùng table `products` trong database `demo_db` của bạn.
> Mở **DBeaver** → **SQL Editor** → **New SQL Script** → gõ SQL → **⌘ + Enter** để chạy.

---

## 1. 🟢 INSERT — Thêm dữ liệu

```sql
-- Thêm 1 sản phẩm
INSERT INTO products (name, price) VALUES ('iPhone 16', 999.99);

-- Thêm nhiều sản phẩm cùng lúc
INSERT INTO products (name, price) VALUES
  ('MacBook Pro', 2499.99),
  ('AirPods Pro', 249.99),
  ('iPad Air', 599.99),
  ('Apple Watch', 399.99);
```

## 2. 🔵 SELECT — Đọc / Truy vấn dữ liệu

```sql
-- Lấy tất cả
SELECT * FROM products;

-- Lấy cột cụ thể
SELECT name, price FROM products;

-- Lấy 3 dòng đầu
SELECT * FROM products LIMIT 3;

-- Đếm số sản phẩm
SELECT COUNT(*) FROM products;
```

## 3. 🔍 WHERE — Lọc dữ liệu

```sql
-- Giá lớn hơn 500
SELECT * FROM products WHERE price > 500;

-- Tên chính xác
SELECT * FROM products WHERE name = 'iPhone 16';

-- Tên chứa từ "Air"
SELECT * FROM products WHERE name LIKE '%Air%';

-- Giá từ 200 đến 1000
SELECT * FROM products WHERE price BETWEEN 200 AND 1000;

-- Nhiều điều kiện (AND / OR)
SELECT * FROM products WHERE price > 300 AND name LIKE '%Apple%';
SELECT * FROM products WHERE price < 300 OR price > 2000;

-- Trong danh sách
SELECT * FROM products WHERE name IN ('iPhone 16', 'iPad Air');
```

## 4. 📊 ORDER BY — Sắp xếp

```sql
-- Giá tăng dần
SELECT * FROM products ORDER BY price ASC;

-- Giá giảm dần
SELECT * FROM products ORDER BY price DESC;

-- Sắp theo tên A-Z
SELECT * FROM products ORDER BY name;

-- Kết hợp: top 3 đắt nhất
SELECT * FROM products ORDER BY price DESC LIMIT 3;
```

## 5. 🟡 UPDATE — Cập nhật dữ liệu

```sql
-- Đổi giá của iPhone 16
UPDATE products SET price = 1099.99 WHERE name = 'iPhone 16';

-- Tăng giá 10% cho tất cả
UPDATE products SET price = price * 1.1;

-- Cập nhật nhiều cột
UPDATE products SET name = 'iPhone 16 Pro', price = 1199.99 WHERE id = 1;
```

> [!CAUTION]
> **Luôn có WHERE khi UPDATE!** Nếu không, tất cả dòng sẽ bị thay đổi.

## 6. 🔴 DELETE — Xoá dữ liệu

```sql
-- Xoá theo id
DELETE FROM products WHERE id = 5;

-- Xoá sản phẩm giá dưới 300
DELETE FROM products WHERE price < 300;

-- ⚠️ Xoá TẤT CẢ (cẩn thận!)
DELETE FROM products;
```

> [!CAUTION]
> **Luôn có WHERE khi DELETE!** Nếu không sẽ xoá sạch toàn bộ dữ liệu.

---

## 7. 📈 Hàm tính toán (Aggregate Functions)

```sql
-- Tổng giá trị
SELECT SUM(price) FROM products;

-- Giá trung bình
SELECT AVG(price) FROM products;

-- Giá cao nhất / thấp nhất
SELECT MAX(price) FROM products;
SELECT MIN(price) FROM products;

-- Đếm số sản phẩm
SELECT COUNT(*) FROM products;

-- Làm tròn giá trung bình 2 chữ số
SELECT ROUND(AVG(price), 2) AS avg_price FROM products;
```

## 8. 📦 GROUP BY — Nhóm dữ liệu

Giả sử bạn thêm cột `category`:

```sql
-- Thêm cột category
ALTER TABLE products ADD COLUMN category VARCHAR(50);

-- Cập nhật category
UPDATE products SET category = 'Phone' WHERE name LIKE '%iPhone%';
UPDATE products SET category = 'Laptop' WHERE name LIKE '%MacBook%';
UPDATE products SET category = 'Accessory' WHERE category IS NULL;

-- Đếm sản phẩm theo danh mục
SELECT category, COUNT(*) AS total
FROM products
GROUP BY category;

-- Tổng giá theo danh mục, chỉ lấy > 500
SELECT category, SUM(price) AS total_price
FROM products
GROUP BY category
HAVING SUM(price) > 500;
```

## 9. 🔗 JOIN — Kết hợp nhiều bảng

```sql
-- Tạo bảng orders
CREATE TABLE orders (
  id SERIAL PRIMARY KEY,
  product_id INTEGER REFERENCES products(id),
  quantity INTEGER,
  order_date DATE DEFAULT CURRENT_DATE
);

-- Thêm đơn hàng
INSERT INTO orders (product_id, quantity) VALUES (1, 2), (2, 1), (3, 5);

-- JOIN: xem đơn hàng kèm tên sản phẩm
SELECT
  o.id AS order_id,
  p.name AS product_name,
  p.price,
  o.quantity,
  (p.price * o.quantity) AS total
FROM orders o
JOIN products p ON o.product_id = p.id;
```

## 10. 🏗️ Quản lý bảng

```sql
-- Xem cấu trúc bảng
SELECT column_name, data_type
FROM information_schema.columns
WHERE table_name = 'products';

-- Thêm cột
ALTER TABLE products ADD COLUMN description TEXT;

-- Xoá cột
ALTER TABLE products DROP COLUMN description;

-- Đổi tên cột
ALTER TABLE products RENAME COLUMN name TO product_name;

-- Xoá bảng (cẩn thận!)
DROP TABLE IF EXISTS orders;
```

---

## 📝 Tóm tắt nhanh

| Lệnh | Chức năng | Ví dụ |
|---|---|---|
| `SELECT` | Đọc | `SELECT * FROM products` |
| `INSERT` | Thêm | `INSERT INTO products (name, price) VALUES (...)` |
| `UPDATE` | Sửa | `UPDATE products SET price = 100 WHERE id = 1` |
| `DELETE` | Xoá | `DELETE FROM products WHERE id = 1` |
| `WHERE` | Lọc | `WHERE price > 500` |
| `ORDER BY` | Sắp xếp | `ORDER BY price DESC` |
| `LIMIT` | Giới hạn | `LIMIT 10` |
| `GROUP BY` | Nhóm | `GROUP BY category` |
| `JOIN` | Kết bảng | `JOIN products ON ...` |
| `COUNT/SUM/AVG` | Tính toán | `SELECT COUNT(*) FROM ...` |

> [!TIP]
> **Thứ tự viết câu SQL:**
> ```
> SELECT → FROM → JOIN → WHERE → GROUP BY → HAVING → ORDER BY → LIMIT
> ```
