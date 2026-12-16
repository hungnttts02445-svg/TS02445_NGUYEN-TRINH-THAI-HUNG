# Đặc tả Quy tắc Nghiệp vụ — Clinic Schedule Mini (SOF309)

> **Lưu ý quan trọng:** Đây là tài liệu **đặc tả chuẩn duy nhất (Single Source of Truth)** dùng làm ngữ cảnh cho **Gen AI + RAG** để thiết kế Test Case. Khi có sự sai khác giữa code hiện tại trong `src/main/` và tài liệu này, **tài liệu này là chân lý đúng** — Test Case viết theo đặc tả chuẩn nếu phát hiện sai khác phải ghi nhận **Fail (phát hiện Bug)**.

---

## 1. Module Xác thực (`AuthService` & `LoginServlet` / `RegisterServlet` / `LogoutServlet`)

### BR-AUTH-01: Đăng nhập (`AuthService.login(username, password)`)
1. `username` hoặc `password` bị `null` hoặc rỗng (`username.trim().isEmpty()` hoặc `password.isEmpty()`) -> trả về `null`.
2. Tìm `User` theo `username.trim()`:
   - Nếu không tồn tại hoặc sai mật khẩu -> trả về `null`.
   - Nếu `user.isActive() == false` -> ném `IllegalStateException("Tài khoản đã bị khóa")`.
   - Nếu hợp lệ và đang hoạt động -> trả về đối tượng `User`.

### BR-AUTH-02: Quy tắc Mật khẩu (`AuthService.isValidPassword(password)`)
1. Không được `null`.
2. Độ dài hợp lệ từ **6 đến 32 ký tự** (`6 <= length <= 32`).
3. Không được chứa bất kỳ ký tự khoảng trắng nào (`Character.isWhitespace`).
4. Phải chứa ít nhất **1 chữ cái** (`Character.isLetter`) và ít nhất **1 chữ số** (`Character.isDigit`).

### BR-AUTH-03: Đăng ký tài khoản (`AuthService.register(username, email, password, confirmPassword)`)
1. `username` (sau `trim()`):
   - Phải khớp regex `^[a-zA-Z0-9_]{3,20}$`. Nếu sai -> ném `IllegalArgumentException`.
   - Không được trùng với tài khoản đã tồn tại -> ném `IllegalArgumentException`.
2. `email` (sau `trim()`):
   - Phải khớp định dạng cơ bản `^[^@\s]+@[^@\s]+\.[^@\s]+$`. Nếu sai -> ném `IllegalArgumentException`.
   - Không được trùng với email đã tồn tại -> ném `IllegalArgumentException`.
3. `password` phải thỏa `BR-AUTH-02`. Nếu sai -> ném `IllegalArgumentException`.
4. `confirmPassword` phải khớp chính xác với `password`. Nếu sai -> ném `IllegalArgumentException`.
5. Đăng ký thành công: gán `role = "USER"`, `active = true`, lưu vào `DataStore` và trả về `User` mới.

### BR-AUTH-04: Luồng Web Servlet Xác thực
1. `GET /login`: Nếu `session != null && session.getAttribute("currentUser") != null` -> chuyển hướng `/services`; ngược lại forward tới `/WEB-INF/views/login.jsp`.
2. `POST /login`:
   - Đăng nhập thành công -> tạo `HttpSession`, lưu `currentUser`, chuyển hướng `/services`.
   - Sai thông tin -> gán attribute `error`, forward lại `/WEB-INF/views/login.jsp`.
   - Tài khoản bị khóa (`IllegalStateException`) -> gán attribute `error` thông báo tài khoản bị khóa, forward lại `/WEB-INF/views/login.jsp`.
3. `GET /register`: Forward tới `/WEB-INF/views/register.jsp`.
4. `POST /register`:
   - Hợp lệ -> lưu tài khoản, chuyển hướng `/login?registered=true`.
   - Không hợp lệ (`IllegalArgumentException`) -> gán `error`, forward lại `/WEB-INF/views/register.jsp`.
5. `GET /logout`: Nếu có session thì gọi `session.invalidate()`, chuyển hướng `/login`.

---

## 2. Module Quản lý Dịch vụ Khám (`ClinicService` & `ServiceServlet` & `services.jsp`)

### BR-SVC-01: Phân quyền truy cập `/services`
- **Mọi thao tác** `GET` và `POST` trên `/services` đều **bắt buộc** kiểm tra người dùng đã đăng nhập (`session != null && session.getAttribute("currentUser") != null`).
- Nếu chưa đăng nhập -> chuyển hướng về `/login`, **tuyệt đối không** thực hiện thêm/sửa/xóa dữ liệu.

### BR-SVC-02: Mã dịch vụ (`code`)
- Chuẩn hóa bằng `trim().toUpperCase()`.
- Không được `null`/rỗng và phải khớp regex `^[A-Z0-9-]{3,15}$`. Nếu sai -> ném `IllegalArgumentException`.
- Không được trùng mã với dịch vụ khác (**không phân biệt hoa/thường**). Khi cập nhật (`update`), được phép giữ nguyên mã của chính dịch vụ đang sửa.

### BR-SVC-03: Tên dịch vụ (`name`)
- Chuẩn hóa bằng `trim()`.
- Độ dài hợp lệ từ **2 đến 100 ký tự** (`2 <= length <= 100`). Nếu sai -> ném `IllegalArgumentException`.

### BR-SVC-04: Phí dịch vụ (`fee`)
- Phải **lớn hơn 0** (`fee > 0`) và **không vượt quá 50.000.000 VNĐ** (`fee <= 50_000_000`). Nếu sai -> ném `IllegalArgumentException`.

### BR-SVC-05: Định mức lượt khám / ngày (`quota`)
- Phải **lớn hơn hoặc bằng 0** (`quota >= 0`, `0` nghĩa là tạm hết suất trong ngày) và **không vượt quá 200 lượt** (`quota <= 200`). Nếu sai -> ném `IllegalArgumentException`.

### BR-SVC-06: Chuyên khoa (`department`)
- Chuẩn hóa bằng `trim()`.
- Không được rỗng và độ dài từ **2 đến 50 ký tự**. Nếu sai -> ném `IllegalArgumentException`.

### BR-SVC-07: Thao tác CRUD & Tìm kiếm
- `search(keyword)`: Nếu `keyword` là `null` hoặc rỗng -> trả về toàn bộ danh sách. Ngược lại lọc theo `code`, `name`, hoặc `department` (chứa từ khóa, không phân biệt hoa/thường).
- `update(id, ...)`: Nếu không tìm thấy `id` -> ném `IllegalArgumentException`. Trên giao diện `services.jsp`, khi bấm nút **Sửa** (`#btn-edit-{id}`), form phải nạp đúng `id` vào `#service-id` và khi bấm **Lưu dịch vụ** (`#btn-save`) phải **cập nhật đúng bản ghi đó** (không tạo mới).
- `delete(id)`: Nếu không tìm thấy `id` -> ném `IllegalArgumentException`.

---

## 3. Module Tính Viện phí (`BillingService.calculateBill`)

Hàm: `double calculateBill(double fee, int qty, String insuranceCode)`

### BR-BILL-01: Kiểm tra đầu vào cơ bản
1. `fee <= 0` -> ném `IllegalArgumentException("Phí dịch vụ phải lớn hơn 0")`.
2. `qty <= 0` hoặc `qty > 50` -> ném `IllegalArgumentException("Số lượt dịch vụ phải từ 1 đến 50")`.
3. `subtotal = fee * qty`.

### BR-BILL-02: Giảm giá theo gói số lượt (`bulkDiscount`)
Tính trên `subtotal`:
- Từ **1 đến 2 lượt**: Giảm **0%**.
- Từ **3 đến 5 lượt**: Giảm **10%**.
- Từ **6 lượt trở lên** (tối đa 50 lượt): Giảm **15%**.
- `afterBulk = subtotal * (1 - bulkDiscountRate)`.

### BR-BILL-03: Mã bảo hiểm / ưu đãi (`insuranceCode`)
Sau khi trừ giảm giá theo gói lượt (tính trên **`afterBulk`**):
- Nếu `insuranceCode` là `null` hoặc rỗng (sau `trim()`) -> không giảm thêm.
- Chuẩn hóa `code = insuranceCode.trim().toUpperCase()`:
  1. **`BHYT20`**:
     - Điều kiện áp dụng: **`afterBulk >= 1_000_000`** (sau khi đã trừ giảm giá theo số lượt).
     - Nếu đủ điều kiện: giảm thêm **20% trên `afterBulk`**, mức giảm tối đa **`600_000` VNĐ**.
     - Nếu `afterBulk < 1_000_000`: không giảm thêm (giữ nguyên `afterBulk`).
  2. **`VIPCARE`**:
     - Không yêu cầu giá trị tối thiểu.
     - Giảm thêm **30% trên `afterBulk`**, mức giảm tối đa **`1_200_000` VNĐ**.
  3. **Mã khác bất kỳ**:
     - Ném `IllegalArgumentException("Mã bảo hiểm / ưu đãi không hợp lệ: " + insuranceCode)`.

### BR-BILL-04: Kết quả trả về
- `total = Math.round(Math.max(0, afterBulk - insuranceDiscount))`.
