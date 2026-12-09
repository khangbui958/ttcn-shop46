# Shop Nhóm 46 – Backend (Thành viên 1)

## Chạy
1. Chạy `schema.sql` rồi `data.sql` trong MySQL Workbench.
2. Nếu MySQL root có mật khẩu: tạo `src/main/resources/application-local.properties` với dòng `spring.datasource.password=...` (file này đã được git bỏ qua, không commit mật khẩu thật). Root không mật khẩu thì không cần làm gì.
3. `mvn spring-boot:run`
4. http://localhost:8080 (cửa hàng) và http://localhost:8080/api-test.html (thử API thô). Admin: `admin@shop.com` / `admin123` rồi vào http://localhost:8080/admin/products.

Tài khoản ADMIN mặc định (tự tạo khi chạy lần đầu): `admin@shop.com` / `admin123`.

## Phân quyền
| Ai | Được làm gì |
|---|---|
| Khách (chưa đăng nhập) | Xem danh mục, sản phẩm, đăng ký, đăng nhập |
| USER | + giỏ hàng, đặt hàng, xem đơn của mình |
| ADMIN | + thêm/sửa/xóa sản phẩm, xem mọi đơn, đổi trạng thái đơn, vào `/admin/**` |

Đăng nhập bằng session (cookie `JSESSIONID`). Frontend gọi `fetch` cùng domain thì cookie tự gửi.
Chưa đăng nhập: API trả 401 `{"message":"..."}`; trang `/admin/**` chuyển về `/login?redirect=admin`. Không đủ quyền: 403.

## API
| Method | URL | Quyền | Mô tả |
|---|---|---|---|
| POST | /api/auth/register | công khai | `{fullName,email,password,phone,address}` |
| POST | /api/auth/login | công khai | `{email,password}` |
| POST | /api/auth/logout | – | Đăng xuất |
| GET | /api/auth/me | đăng nhập | Thông tin người dùng + role |
| GET | /api/categories, /api/categories/{code} | công khai | Danh mục |
| GET | /api/products?categoryCode=&q= , /api/products/{id} | công khai | Sản phẩm |
| POST/PUT/DELETE | /api/products[/{id}] | ADMIN | Quản lý sản phẩm |
| GET | /api/cart | đăng nhập | Giỏ hàng + tổng tiền |
| POST | /api/cart/items | đăng nhập | `{productId,quantity}` (cộng dồn nếu đã có) |
| PUT | /api/cart/items/{itemId} | đăng nhập | `{quantity}` |
| DELETE | /api/cart/items/{itemId} , /api/cart | đăng nhập | Xóa 1 mục / cả giỏ |
| POST | /api/orders | đăng nhập | `{receiverName,phone,shippingAddress}` – tạo đơn từ giỏ, trừ kho |
| GET | /api/orders , /api/orders/{id} | đăng nhập | Đơn của tôi / chi tiết |
| GET | /api/admin/orders | ADMIN | Tất cả đơn |
| PUT | /api/admin/orders/{id}/status | ADMIN | `{status}`: NEW, CONFIRMED, SHIPPING, DONE, CANCELLED (hủy sẽ hoàn kho) |

Mọi lỗi trả về dạng `{"message":"..."}`.

## Giao diện (đã nối với API)
Giao diện của TV2 nằm trong `src/main/resources/static/`:
- `pages/*.html` (người mua) và `admin/*.html` (quản trị); đường dẫn đẹp khai báo trong `config/WebConfig.java`
  (`/`, `/search`, `/search/image`, `/product-detail?id=`, `/login`, `/register`, `/cart`, `/checkout`, `/user/profile`, `/user/order-detail?orderId=`, `/admin/products`, `/admin/orders`).
- `js/site.js`: lớp gọi API dùng chung (đăng nhập bằng session cookie, cache sản phẩm/giỏ hàng, đổi tên trường backend -> giao diện).
- Tìm kiếm bằng ảnh (`/search/image`) vẫn **chưa nối AI**: đang đoán loại từ tên file.

## API thêm mới
| Method | URL | Ghi chú |
|---|---|---|
| PUT | `/api/auth/me` | Sửa họ tên, SĐT, địa chỉ |
| PUT | `/api/orders/{id}/cancel` | Khách hủy đơn của mình (chỉ khi `NEW`, hoàn lại tồn kho) |
| GET | `/api/admin/products` | ADMIN xem cả sản phẩm đang ẩn |
| POST | `/api/admin/uploads` | ADMIN tải ảnh (JPG/PNG/WEBP, tối đa 5MB) lên `./uploads`, trả `{"url":"/uploads/..."}` |
| POST | `/api/orders` | Nhận thêm `paymentMethod` (`COD`/`BANK_TRANSFER`) và `note` |
| PUT | `/api/products/{id}` | Nhận thêm `active` (false = ẩn sản phẩm) |

## Nếu đã có database cũ
Bảng `orders` có thêm 2 cột `payment_method`, `note`. Chạy lại `schema.sql`, hoặc chạy `migration_orders.sql` để giữ dữ liệu cũ.
Ảnh sản phẩm trong `data.sql` (`/images/...`) chưa có file; sản phẩm sẽ hiện "Chưa ảnh" cho đến khi admin tải ảnh lên.
