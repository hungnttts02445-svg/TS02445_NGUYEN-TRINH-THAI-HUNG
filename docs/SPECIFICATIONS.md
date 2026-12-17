# ĐẶC TẢ KỸ THUẬT PHỤC VỤ KIỂM THỬ — CLINIC SCHEDULE MINI

> Tài liệu tóm tắt kiến trúc, endpoint, dữ liệu, selector và quy tắc nghiệp vụ dùng để viết test.
> Nguồn chân lý nghiệp vụ: `BUSINESS_RULES.md`. Tài liệu này chỉ hệ thống hóa để tra cứu nhanh.

## 1. Kiến trúc

| Thành phần | Mô tả |
| :--- | :--- |
| `AppServer` | Embedded Tomcat 10.1.34, port 8080 (`-Dport` hoặc `PORT`), webapp `src/main/webapp` |
| Servlet | `LoginServlet` `/login`, `RegisterServlet` `/register`, `LogoutServlet` `/logout`, `ServiceServlet` `/services` |
| Service | `AuthService`, `ClinicService`, `BillingService` |
| Repository | `DataStore` (singleton, in-memory, nạp CSV, có `reset()`) |
| Model | `User(id, username, email, password, role, active)`, `MedicalService(id, code, name, fee, quota, department)` |
| View | JSP: `WEB-INF/views/login.jsp`, `register.jsp`, `services.jsp` |
| Dữ liệu | `src/main/resources/data/users.csv`, `services.csv` |

## 2. Dữ liệu mẫu

**users.csv**

| id | username | email | password | role | active |
| :---: | :--- | :--- | :--- | :--- | :--- |
| 1 | admin | admin@clinic.vn | Admin123 | ADMIN | true |
| 2 | staff | staff@clinic.vn | Staff123 | USER | true |
| 3 | locked | locked@clinic.vn | Locked123 | USER | false |

**services.csv**

| id | code | name | fee | quota | department |
| :---: | :--- | :--- | ---: | ---: | :--- |
| 1 | DV-001 | Khám Nội Tổng Quát | 250000 | 30 | Nội khoa |
| 2 | DV-002 | Siêu Âm Ổ Bụng | 350000 | 20 | Chẩn đoán hình ảnh |
| 3 | DV-003 | Xét Nghiệm Máu Tổng Quát | 400000 | 25 | Xét nghiệm |
| 4 | DV-004 | Khám Răng Hàm Mặt | 300000 | 15 | Răng Hàm Mặt |
| 5 | DV-005 | Nội Soi Dạ Dày | 1200000 | 0 | Tiêu hóa |

## 3. API nội bộ (Service)

### 3.1. `AuthService`

| Method | Chữ ký | Quy tắc |
| :--- | :--- | :--- |
| login | `User login(String username, String password)` | null/rỗng → null; không tồn tại/sai mật khẩu → null; inactive → `IllegalStateException("Tài khoản đã bị khóa")`; trim username |
| isValidPassword | `boolean isValidPassword(String password)` | 6–32, không whitespace, ≥1 chữ + ≥1 số |
| register | `User register(u, e, p, confirm)` | username regex `^[a-zA-Z0-9_]{3,20}$`, không trùng; email regex `^[^@\s]+@[^@\s]+\.[^@\s]+$`, không trùng; password hợp lệ; confirm khớp; role `USER`, active true |

### 3.2. `ClinicService`

| Method | Chữ ký | Quy tắc |
| :--- | :--- | :--- |
| findAll | `List<MedicalService> findAll()` | Toàn bộ |
| search | `List<MedicalService> search(String keyword)` | null/rỗng → findAll; lọc code/name/department chứa keyword, không phân biệt hoa/thường |
| findById | `MedicalService findById(int id)` | null nếu không có |
| create | `create(code, name, fee, quota, department)` | code `trim().toUpperCase()`, regex `^[A-Z0-9-]{3,15}$`, không trùng; name 2–100; fee (0, 50.000.000]; quota [0, 200]; department 2–50 |
| update | `update(id, ...)` | id không tồn tại → lỗi; cho phép giữ nguyên code của chính nó; các validate như create |
| delete | `delete(int id)` | không tồn tại → lỗi |

### 3.3. `BillingService`

`double calculateBill(double fee, int qty, String insuranceCode)`

1. `fee <= 0` → `IllegalArgumentException("Phí dịch vụ phải lớn hơn 0")`.
2. `qty < 1 || qty > 50` → `IllegalArgumentException("Số lượt dịch vụ phải từ 1 đến 50")`.
3. `subtotal = fee * qty`.
4. Bulk trên subtotal: qty 1–2 → 0%; 3–5 → 10%; 6–50 → 15% → `afterBulk`.
5. Bảo hiểm trên `afterBulk`:
   - `BHYT20`: chỉ khi `afterBulk >= 1.000.000`, giảm 20%, cap 600.000.
   - `VIPCARE`: giảm 30%, cap 1.200.000.
   - Mã khác → `IllegalArgumentException("Mã bảo hiểm / ưu đãi không hợp lệ: " + code)`.
   - null/rỗng sau trim → không giảm.
6. `total = Math.round(Math.max(0, afterBulk - insuranceDiscount))`.

## 4. Luồng Web & selector UI

### 4.1. Route

| Route | Method | Hành vi |
| :--- | :--- | :--- |
| `/login` | GET | Đã đăng nhập → redirect `/services`; ngược lại forward `login.jsp`; `?registered=true` → attribute `success` |
| `/login` | POST | Thành công → tạo session, `currentUser`, redirect `/services`; sai → `error`, forward `login.jsp`; khóa → `error`, forward |
| `/register` | GET | Forward `register.jsp` |
| `/register` | POST | Thành công → redirect `/login?registered=true`; lỗi → `error`, forward `register.jsp` |
| `/logout` | GET | Có session → `invalidate()`, redirect `/login` |
| `/services` | GET | Chưa đăng nhập → redirect `/login`; ngược lại nạp `services`, `keyword`, forward `services.jsp` |
| `/services` | POST | **Bắt buộc đăng nhập** (BR-SVC-01); action `delete` → xóa; còn lại create/update theo `id`; lỗi → `error`; luôn forward `services.jsp` |

### 4.2. Selector Selenium

| Trang | Selector | Ý nghĩa |
| :--- | :--- | :--- |
| login | `#login-form`, `#username`, `#password`, `#btn-login`, `#error-msg`, `#success-msg`, `#link-register` | Form & thông báo |
| register | `#register-form`, `#username`, `#email`, `#password`, `#confirmPassword`, `#btn-register`, `#error-msg` | Form đăng ký |
| services | `#welcome-user`, `#btn-logout`, `#service-form`, `#service-id`, `#code`, `#name`, `#fee`, `#quota`, `#department`, `#btn-save`, `#btn-reset` | Form CRUD |
| services | `#search-input`, `#btn-search`, `#service-table`, `tr[data-service-code]`, `#btn-edit-{id}`, `#btn-delete-{id}`, `#error-msg`, `#success-msg` | Tìm kiếm/bảng |

## 5. Điểm lệch đặc tả đã phát hiện (không sửa)

| Bug | Vị trí | Mô tả kỹ thuật |
| :--- | :--- | :--- |
| #1 | `BillingService.calculateBill` | `if (subtotal >= MIN_AFTER_BULK_FOR_BHYT20)` — phải là `afterBulk` |
| #2 | `ServiceServlet.doPost` | Thiếu `if (!isAuthenticated(req)) { resp.sendRedirect(...); return; }` |
| #3 | `services.jsp` | `<input id="service-id" name="serviceId">` nhưng servlet đọc `getParameter("id")` |
