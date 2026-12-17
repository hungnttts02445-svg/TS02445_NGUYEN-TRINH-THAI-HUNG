# Danh sách Test Case — Clinic Schedule Mini (SOF309)

> Tài liệu được thiết kế từ đặc tả chuẩn `BUSINESS_RULES.md` (Gen AI + RAG), áp dụng phân vùng tương đương, phân tích giá trị biên và negative test.
> Kết quả **Actual Result / Trạng thái** là kết quả thực thi thật trên máy local ngày **16/12/2026**, không chỉnh sửa code `src/main/`.

## 0. Thông tin thực thi

| Hạng mục | Giá trị |
| :--- | :--- |
| Hệ điều hành | Windows 11 (64-bit) |
| JDK | Java 21.0.12 (compile target Java 17) |
| Maven | Apache Maven 3.9.16 |
| Web server | Embedded Tomcat 10.1.34 (khởi động tự động bởi `AppServerBootstrap`) |
| Trình duyệt | Google Chrome 159.0.8154.59 — `--headless=new` |
| Ngày chạy | 16/12/2026 |
| Lệnh JUnit | `mvn test -Pjunit` → **120 tests, 119 Pass, 1 Fail (Bug #1)** |
| Lệnh TestNG (đầy đủ) | `mvn test -Ptestng` → **20 tests, 19 Pass, 1 Fail (Bug #2)** |
| Lệnh TestNG (smoke) | `mvn test -Ptestng -Dgroups=smoke` → **9 tests, 9 Pass** |
| Lệnh Selenium | `mvn test -Pselenium` → **9 tests, 8 Pass, 1 Fail (Bug #3)** |
| Tổng | **96 Test Case ID / 149 lượt thực thi — 146 Pass, 3 Fail (đều là bug thật theo đặc tả)** |

---

## 1. Bảng tổng hợp

| Bộ kiểm thử | Số lượng yêu cầu | Số TC ID | Lượt thực thi | Pass | Fail | Ghi chú |
| :--- | :---: | :---: | :---: | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | 67 | 120 | 119 | 1 | Service, phân vùng + giá trị biên; `@ParameterizedTest` |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | 20 | 20 | 19 | 1 | Mockito `HttpServletRequest/Response/Session/RequestDispatcher`; 9 TC `smoke` |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | 9 | 9 | 8 | 1 | Chrome headless, POM, Extent Report + screenshot |
| **Tổng cộng** | **≥ 28** | **96** | **149** | **146** | **3** | 3 Fail = 3 bug gieo sẵn, ghi nhận trung thực |

---

## 2. Quy ước trạng thái

| Ký hiệu | Ý nghĩa |
| :--- | :--- |
| **Pass** | Kết quả thực tế khớp 100% với `BUSINESS_RULES.md` |
| **Fail (Bug #n)** | Kết quả thực tế lệch đặc tả — test đúng, code sai; đã ghi nhận bug kèm evidence |
| `smoke` | Nhóm test hồi quy nhanh, chạy trên CI bằng `-Dgroups=smoke` |
| `known-bug` | Tag JUnit cho các test phát hiện bug đã biết (CI tách job riêng) |

---

## 3. JUnit 5 Test Cases (`AuthService`, `ClinicService`, `BillingService`)

### 3.1. `AuthService` — Module Xác thực (BR-AUTH-01 → BR-AUTH-03)

| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công với admin | `admin` / `Admin123` | Trả `User`, role `ADMIN`, active `true` | Đúng | **Pass** |
| TC_JU_02 | Đăng nhập thành công với staff | `staff` / `Staff123` | Trả `User`, role `USER` | Đúng | **Pass** |
| TC_JU_03 | Username được trim | `"  admin  "` / `Admin123` | Đăng nhập thành công | Đúng | **Pass** |
| TC_JU_04 | Sai mật khẩu | `admin` / `admin123` | Trả `null` | `null` | **Pass** |
| TC_JU_05 | Username không tồn tại | `ghost` / `Admin123` | Trả `null` | `null` | **Pass** |
| TC_JU_06 | Username/password rỗng | 4 tổ hợp: `''/Admin123`, `'   '/Admin123`, `admin/''`, `admin/'   '` | Trả `null` | `null` cả 4 | **Pass** |
| TC_JU_07 | Username `null` | `null` / `Admin123` | Trả `null` | `null` | **Pass** |
| TC_JU_08 | Tài khoản bị khóa | `locked` / `Locked123` | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Đúng message | **Pass** |
| TC_JU_09 | Tài khoản khóa + sai mật khẩu | `locked` / `SaiMatKhau1` | Trả `null` (không lộ trạng thái khóa) | `null` | **Pass** |
| TC_JU_10 | Mật khẩu hợp lệ | 4 giá trị: `Abc123` (6), `A1b2c3`, `admin123`, chuỗi 32 ký tự | `isValidPassword = true` | `true` cả 4 | **Pass** |
| TC_JU_11 | Mật khẩu không hợp lệ | 8 giá trị: `null`, 5 ký tự, 33 ký tự, toàn chữ, toàn số, có space, có tab | `false` | `false` cả 8 | **Pass** |
| TC_JU_12 | Đăng ký thành công | `newuser` / `newuser@clinic.vn` / `New123` | `User` mới, role `USER`, active, login lại được | Đúng | **Pass** |
| TC_JU_13 | Trim username/email khi đăng ký | `"  trimguy  "`, `"  trim@clinic.vn  "` | Lưu `trimguy`, `trim@clinic.vn` | Đúng | **Pass** |
| TC_JU_14 | Username trùng (khác hoa/thường) | `ADMIN` / `other@clinic.vn` | Ném `IllegalArgumentException("Tên đăng nhập đã tồn tại")` | Đúng | **Pass** |
| TC_JU_15 | Username sai định dạng | 6 giá trị: `null`, `ab`, `abc def`, `user@name`, `user-name`, 21 ký tự | Ném `IllegalArgumentException` | Đúng cả 6 | **Pass** |
| TC_JU_16 | Email sai định dạng | 6 giá trị: `null`, `abc`, `a@b`, `a b@clinic.vn`, `a@b@clinic.vn`, `a@clinic` | Ném `IllegalArgumentException` | Đúng cả 6 | **Pass** |
| TC_JU_17 | Email đã tồn tại | Email `admin@clinic.vn` | Ném `IllegalArgumentException("Email đã được sử dụng")` | Đúng | **Pass** |
| TC_JU_18 | Mật khẩu yếu | `abcdef` | Ném `IllegalArgumentException` | Đúng | **Pass** |
| TC_JU_19 | Xác nhận mật khẩu không khớp | `Abc123` / `Abc124` | Ném `IllegalArgumentException("Xác nhận mật khẩu không khớp")` | Đúng | **Pass** |
| TC_JU_20 | `confirmPassword = null` | `Abc123` / `null` | Ném `IllegalArgumentException` | Đúng | **Pass** |
| TC_JU_21 | Đăng ký thất bại không ghi dữ liệu | Username `ab` | Không tìm thấy user/email trong `DataStore` | Đúng | **Pass** |

### 3.2. `ClinicService` — Quản lý Dịch vụ Khám (BR-SVC-01 → BR-SVC-07)

| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_22 | Lấy toàn bộ dịch vụ | `findAll()` | Đúng 5 dịch vụ `DV-001` → `DV-005` | 5 dịch vụ | **Pass** |
| TC_JU_23 | Tìm theo id | `2` và `999` | `DV-002` và `null` | Đúng | **Pass** |
| TC_JU_24 | Tìm theo mã (không phân biệt hoa/thường) | `dv-001` | 1 kết quả `DV-001` | Đúng | **Pass** |
| TC_JU_25 | Tìm theo tên | `Siêu Âm` | 1 kết quả `DV-002` | Đúng | **Pass** |
| TC_JU_26 | Tìm theo chuyên khoa | `Răng` | 1 kết quả `DV-004` | Đúng | **Pass** |
| TC_JU_27 | Keyword rỗng | `null`, `""`, `"   "` | Trả toàn bộ 5 dịch vụ | Đúng | **Pass** |
| TC_JU_28 | Không có kết quả | `zzz-khong-ton-tai` | Danh sách rỗng | Rỗng | **Pass** |
| TC_JU_29 | Tạo thành công + chuẩn hóa | `"  dv-100  "`, `"  Đo Điện Tâm Đồ  "`, fee 120000, quota 10, `"  Tim mạch  "` | Code `DV-100`, trim name/department, id > 0, tổng 6 | Đúng | **Pass** |
| TC_JU_30 | Trùng mã (khác hoa/thường) | `dv-001` | Ném `IllegalArgumentException("Mã dịch vụ đã tồn tại...")` | Đúng | **Pass** |
| TC_JU_31 | Mã sai regex | 7 giá trị: `null`, `""`, `"   "`, `AB`, `DV 006`, `DV_006`, 16 ký tự | Ném `IllegalArgumentException` | Đúng cả 7 | **Pass** |
| TC_JU_32 | Tên biên dưới | `AB`, `Aa` (2 ký tự) | Tạo thành công | Đúng | **Pass** |
| TC_JU_33 | Tên biên trên | 100 ký tự / 101 ký tự | 100 OK; 101 ném lỗi | Đúng | **Pass** |
| TC_JU_34 | Tên 1 ký tự | `A` | Ném `IllegalArgumentException` | Đúng | **Pass** |
| TC_JU_35 | Phí biên trên | 50.000.000 / 50.000.001 | 50.000.000 OK; vượt ném lỗi | Đúng | **Pass** |
| TC_JU_36 | Phí <= 0 | `0`, `-1`, `-250000` | Ném `IllegalArgumentException` | Đúng cả 3 | **Pass** |
| TC_JU_37 | Quota biên | `0`, `200` | Tạo thành công | Đúng | **Pass** |
| TC_JU_38 | Quota ngoài khoảng | `-1`, `201`, `500` | Ném `IllegalArgumentException` | Đúng cả 3 | **Pass** |
| TC_JU_39 | Chuyên khoa biên | 2 ký tự, 50 ký tự | Tạo thành công | Đúng | **Pass** |
| TC_JU_40 | Chuyên khoa rỗng/1 ký tự | `null`, `""`, `"   "`, `A` | Ném `IllegalArgumentException` | Đúng cả 4 | **Pass** |
| TC_JU_41 | Chuyên khoa 51 ký tự | 51 ký tự | Ném `IllegalArgumentException` | Đúng | **Pass** |
| TC_JU_42 | Cập nhật giữ nguyên mã | id 1, code `DV-001`, tên mới, fee 350000, quota 40 | Cập nhật đúng bản ghi, vẫn 5 dịch vụ | Đúng | **Pass** |
| TC_JU_43 | Cập nhật id không tồn tại | id `999` | Ném `IllegalArgumentException("Không tìm thấy dịch vụ...")` | Đúng | **Pass** |
| TC_JU_44 | Cập nhật sang mã dịch vụ khác | id 1 → `DV-002` | Ném `IllegalArgumentException("Mã dịch vụ đã tồn tại...")` | Đúng | **Pass** |
| TC_JU_45 | Xóa thành công | id `1` | Xóa, còn 4 dịch vụ, `findById(1) = null` | Đúng | **Pass** |
| TC_JU_46 | Xóa id không tồn tại | id `999` | Ném `IllegalArgumentException("Không tìm thấy dịch vụ để xóa...")` | Đúng | **Pass** |

### 3.3. `BillingService` — Tính viện phí (BR-BILL-01 → BR-BILL-04)

| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_47 | Phí <= 0 | `0`, `-1`, `-500000` | Ném `IllegalArgumentException("Phí dịch vụ phải lớn hơn 0")` | Đúng | **Pass** |
| TC_JU_48 | Số lượt ngoài 1–50 | `0`, `-1`, `51`, `100` | Ném `IllegalArgumentException("Số lượt dịch vụ phải từ 1 đến 50")` | Đúng cả 4 | **Pass** |
| TC_JU_49 | Số lượt biên trên | fee 100000, qty 50 | 4.250.000 (giảm 15%) | 4.250.000 | **Pass** |
| TC_JU_50 | 1 lượt — không giảm | fee 500000, qty 1 | 500.000 | 500.000 | **Pass** |
| TC_JU_51 | 2 lượt — biên nhóm 0% | fee 500000, qty 2 | 1.000.000 | 1.000.000 | **Pass** |
| TC_JU_52 | 3 lượt — biên nhóm 10% | fee 500000, qty 3 | 1.350.000 | 1.350.000 | **Pass** |
| TC_JU_53 | 5 lượt — biên trên nhóm 10% | fee 500000, qty 5 | 2.250.000 | 2.250.000 | **Pass** |
| TC_JU_54 | 6 lượt — biên nhóm 15% | fee 500000, qty 6 | 2.550.000 | 2.550.000 | **Pass** |
| TC_JU_55 | 15 lượt — giảm 15% | fee 100000, qty 15 | 1.275.000 | 1.275.000 | **Pass** |
| TC_JU_56 | BHYT20 đủ điều kiện | fee 500000, qty 3, `BHYT20` | afterBulk 1.350.000 − 20% = 1.080.000 | 1.080.000 | **Pass** |
| TC_JU_57 | BHYT20 đúng biên 1.000.000 | fee 1000000, qty 1 | 800.000 | 800.000 | **Pass** |
| TC_JU_58 | BHYT20 giảm tối đa 600.000 | fee 10.000.000, qty 1 | 9.400.000 | 9.400.000 | **Pass** |
| TC_JU_59 | BHYT20 không áp dụng khi `afterBulk < 1.000.000` (BR-BILL-03) | fee 100000, qty 10 → subtotal 1.000.000, afterBulk 850.000 | **850.000** (không giảm thêm) | **680.000** (code kiểm tra nhầm trên `subtotal`) | **Fail (Bug #1)** |
| TC_JU_60 | BHYT20 dưới ngưỡng cả 2 giá trị | fee 100000, qty 6 → afterBulk 510.000 | 510.000 | 510.000 | **Pass** |
| TC_JU_61 | VIPCARE giảm 30% | fee 500000, qty 3 | 945.000 | 945.000 | **Pass** |
| TC_JU_62 | VIPCARE giảm tối đa 1.200.000 | fee 10.000.000, qty 3 | 25.800.000 | 25.800.000 | **Pass** |
| TC_JU_63 | Chuẩn hóa mã bảo hiểm | `vipcare`, `"  VIPCARE  "`, `VipCare` | Cùng kết quả 945.000 | Đúng cả 3 | **Pass** |
| TC_JU_64 | Mã rỗng | `null`, `""`, `"   "`, `"\t"` | Không giảm thêm → 1.350.000 | Đúng cả 4 | **Pass** |
| TC_JU_65 | Mã không hợp lệ | `ABC123`, `BHYT`, `VIP`, `BHYT21` | Ném `IllegalArgumentException("Mã bảo hiểm / ưu đãi không hợp lệ: ...")` | Đúng cả 4 | **Pass** |
| TC_JU_66 | Làm tròn kết quả | (333333,2), (100000,1), (123456,3) | 666.666; 100.000; 333.331 | Đúng cả 3 | **Pass** |
| TC_JU_67 | Tổng không âm | fee 1000, qty 1, `VIPCARE` | ≥ 0 | 700 | **Pass** |

---

## 4. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ServiceServlet`)

> Mock: `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` bằng Mockito.
> `DataStore.getInstance().reset()` được gọi trong `@BeforeMethod` của `BaseServletTestNG`.

| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke` | `LoginServlet.doGet` khi chưa đăng nhập | `getSession(false) = null` | Forward `/WEB-INF/views/login.jsp` | Đúng | **Pass** |
| TC_NG_02 | `smoke` | `LoginServlet.doGet` khi đã đăng nhập | session có `currentUser = admin` | `sendRedirect("/services")` | Đúng | **Pass** |
| TC_NG_03 | `regression` | `GET /login?registered=true` | Chưa đăng nhập, param `registered=true` | Set `success` chứa "Đăng ký tài khoản thành công", forward login.jsp | Đúng | **Pass** |
| TC_NG_04 | `smoke` | `LoginServlet.doPost` thành công | `admin/Admin123`, `getSession(true) = session` | `session.setAttribute("currentUser", admin)`, redirect `/services` | Đúng | **Pass** |
| TC_NG_05 | `regression` | `LoginServlet.doPost` sai mật khẩu | `admin/SaiMatKhau1` | `error = "Tên đăng nhập hoặc mật khẩu không đúng"`, forward login.jsp, không tạo session | Đúng | **Pass** |
| TC_NG_06 | `regression` | `LoginServlet.doPost` tài khoản bị khóa | `locked/Locked123` | `error = "Tài khoản đã bị khóa"`, forward login.jsp | Đúng | **Pass** |
| TC_NG_07 | `smoke` | `RegisterServlet.doGet` | — | Forward `/WEB-INF/views/register.jsp` | Đúng | **Pass** |
| TC_NG_08 | `smoke` | `RegisterServlet.doPost` thành công | `newmember` / `newmember@clinic.vn` / `New123` | Redirect `/login?registered=true`, lưu user role `USER` | Đúng | **Pass** |
| TC_NG_09 | `regression` | `RegisterServlet.doPost` trùng username | `admin` | `error` chứa "Tên đăng nhập đã tồn tại", forward register.jsp | Đúng | **Pass** |
| TC_NG_10 | `regression` | `RegisterServlet.doPost` xác nhận sai | `New123` / `New124` | `error` chứa "Xác nhận mật khẩu không khớp", forward register.jsp | Đúng | **Pass** |
| TC_NG_11 | `smoke` | `LogoutServlet.doGet` có session | session tồn tại | `session.invalidate()`, redirect `/login` | Đúng | **Pass** |
| TC_NG_12 | `regression` | `LogoutServlet.doGet` không session | `getSession(false) = null` | Không invalidate, vẫn redirect `/login` | Đúng | **Pass** |
| TC_NG_13 | `smoke` | `ServiceServlet.doGet` chưa đăng nhập | `getSession(false) = null` | Redirect `/login`, không forward | Đúng | **Pass** |
| TC_NG_14 | `smoke` | `ServiceServlet.doGet` đã đăng nhập | `currentUser = admin` | Attribute `services` có 5 phần tử, forward services.jsp | Đúng | **Pass** |
| TC_NG_15 | `regression` | `ServiceServlet.doGet?keyword=DV-001` | keyword `DV-001` | Danh sách còn 1 phần tử `DV-001`, attribute `keyword` được set | Đúng | **Pass** |
| TC_NG_16 | `smoke` | `ServiceServlet.doPost` tạo mới | action `save`, id rỗng, `DV-200` | `success = "Thêm dịch vụ mới thành công"`, tổng 6 dịch vụ | Đúng | **Pass** |
| TC_NG_17 | `regression` | `ServiceServlet.doPost` phí không phải số | fee `abc` | `error` chứa "phải là số hợp lệ", không thêm dữ liệu | Đúng | **Pass** |
| TC_NG_18 | `regression` | `ServiceServlet.doPost` xóa | action `delete`, id `1` | `success = "Đã xóa dịch vụ thành công"`, còn 4 dịch vụ | Đúng | **Pass** |
| TC_NG_19 | `regression` | `ServiceServlet.doPost` cập nhật | id `1`, tên mới, fee 300000, quota 35 | `success = "Cập nhật dịch vụ thành công"`, đúng bản ghi id 1 | Đúng | **Pass** |
| TC_NG_20 | `regression` | `ServiceServlet.doPost` khi **chưa đăng nhập** phải bị chặn (BR-SVC-01) | Không session, action `delete`, id `1` | Redirect `/login` và **không xóa** dữ liệu | **Không redirect; xóa `DV-001` thành công; forward services.jsp** | **Fail (Bug #2)** |

---

## 5. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `services.jsp`)

> Chrome headless; mỗi test chụp screenshot lưu tại `screenshots/` và nhúng vào `target/extent-reports/selenium-report.html`.
> Dữ liệu động: username `qa<6 số cuối timestamp>`, mã dịch vụ `DV-<6 số cuối timestamp>` để chạy lại nhiều lần.

| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng nhập thành công | Mở `/login` → nhập `admin`/`Admin123` → `#btn-login` | URL `/services`, `#welcome-user` chứa `admin`, bảng dịch vụ hiển thị | Đúng, screenshot `TC_SE_01_*.png` | **Pass** |
| TC_SE_02 | Đăng nhập sai mật khẩu | `admin` / `SaiMatKhau1` → `#btn-login` | Ở lại `/login`, `#error-msg` = "Tên đăng nhập hoặc mật khẩu không đúng" | Đúng | **Pass** |
| TC_SE_03 | Đăng ký thành công | Mở `/register`, nhập username động + email + `Qa1234`/`Qa1234` → `#btn-register` | Redirect `/login?registered=true`, `#success-msg` chứa "Đăng ký tài khoản thành công" | Đúng | **Pass** |
| TC_SE_04 | Đăng ký sai xác nhận mật khẩu | `Qa1234` / `Qa12345` | Ở lại `/register`, `#error-msg` = "Xác nhận mật khẩu không khớp" | Đúng | **Pass** |
| TC_SE_05 | Tạo dịch vụ khám | Đăng nhập → nhập `DV-xxxxxx`, tên, fee 250000, quota 15, "Nội khoa" → `#btn-save` | `#success-msg` "Thêm dịch vụ mới thành công", dòng mới xuất hiện đúng tên | Đúng (dọn dữ liệu sau test) | **Pass** |
| TC_SE_06 | Tìm kiếm dịch vụ | Đăng nhập → `#search-input` = `DV-001` → `#btn-search`; sau đó tìm từ khóa không tồn tại | Lần 1: đúng 1 dòng `DV-001`; lần 2: 0 dòng | Đúng | **Pass** |
| TC_SE_07 | Cập nhật dịch vụ (BR-SVC-07) | Đăng nhập → bấm `#btn-edit-1` → sửa tên → `#btn-save` | `#success-msg` "Cập nhật dịch vụ thành công", tên `DV-001` đổi trên bảng | `#error-msg` = "Mã dịch vụ đã tồn tại: DV-001"; tên không đổi (form gửi `serviceId`, servlet đọc `id` nên tạo mới) | **Fail (Bug #3)** |
| TC_SE_08 | Xóa dịch vụ | Đăng nhập → tạo `DV-xxxxxx` → bấm nút Xóa của dòng | `#success-msg` "Đã xóa dịch vụ thành công", dòng biến mất | Đúng | **Pass** |
| TC_SE_09 | Chặn truy cập `/services` khi chưa đăng nhập | Mở trực tiếp `/services` | Bị redirect về `/login`, form đăng nhập hiển thị | Đúng | **Pass** |

---

## 6. Danh sách Bug phát hiện (Fail đúng theo `BUSINESS_RULES.md`)

| Bug | Đặc tả bị vi phạm | Mô tả | Test phát hiện | Evidence |
| :--- | :--- | :--- | :--- | :--- |
| **Bug #1** | BR-BILL-03 (BHYT20) | Code kiểm tra ngưỡng `1.000.000` trên `subtotal` thay vì `afterBulk`. Với fee 100.000 × 10 lượt: đặc tả yêu cầu **850.000** (không giảm vì afterBulk 850.000 < 1.000.000) nhưng code trả **680.000** (giảm 20% sai). | TC_JU_59 | `BillingServiceTest$InsuranceDiscount.bhyt20NotAppliedWhenAfterBulkBelowThreshold` — expected 850000 but was 680000 |
| **Bug #2** | BR-SVC-01 (phân quyền `/services`) | `ServiceServlet.doPost()` thiếu kiểm tra `isAuthenticated(req)`, cho phép người chưa đăng nhập thực hiện thêm/sửa/xóa qua POST. | TC_NG_20 | `ServiceServletTestNG.doPostWithoutLoginMustBeRejected` — không `sendRedirect("/login")`, `DV-001` bị xóa |
| **Bug #3** | BR-SVC-07 (cập nhật trên UI) | `services.jsp` đặt `name="serviceId"` nhưng `ServiceServlet.doPost()` đọc `getParameter("id")`, nên khi bấm Lưu sau khi Sửa, servlet hiểu là tạo mới → lỗi trùng mã, không cập nhật bản ghi. | TC_SE_07 | Screenshot `TC_SE_07_ServiceUpdateTest_updateServiceSuccess_*.png`, error "Mã dịch vụ đã tồn tại: DV-001" |

> Cả 3 bug đều **không sửa** trong `src/main/` theo nguyên tắc của đề; test được giữ nguyên để làm minh chứng.

---

## 7. Mapping Test Case → Class/Method

| Bộ | Test Case | Class / Method |
| :--- | :--- | :--- |
| JUnit | TC_JU_01 → TC_JU_21 | `com.demo.junit.AuthServiceTest` (+ nested `Login`, `PasswordRule`, `Register`) |
| JUnit | TC_JU_22 → TC_JU_46 | `com.demo.junit.ClinicServiceTest` (+ nested `ReadAndSearch`, `Create`, `UpdateAndDelete`) |
| JUnit | TC_JU_47 → TC_JU_67 | `com.demo.junit.BillingServiceTest` (+ nested `InputValidation`, `BulkDiscount`, `InsuranceDiscount`, `Rounding`) |
| TestNG | TC_NG_01 → TC_NG_06 | `com.demo.testng.LoginServletTestNG` |
| TestNG | TC_NG_07 → TC_NG_10 | `com.demo.testng.RegisterServletTestNG` |
| TestNG | TC_NG_11 → TC_NG_12 | `com.demo.testng.LogoutServletTestNG` |
| TestNG | TC_NG_13 → TC_NG_20 | `com.demo.testng.ServiceServletTestNG` |
| Selenium | TC_SE_01 → TC_SE_09 | `com.demo.selenium.tests.TC_SE_0X_*Test` (Page Object: `LoginPage`, `RegisterPage`, `ServicesPage`) |
