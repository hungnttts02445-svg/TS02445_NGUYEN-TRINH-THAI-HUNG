# BỘ KỊCH BẢN KIỂM THỬ (TEST CASES) — CLINIC SCHEDULE MINI

## 1. Thông tin chung

- **Dự án:** Clinic Schedule Mini (SOF309)
- **Phiên bản:** 1.0 — kết quả thực thi ngày 16/12/2026
- **Nguồn đặc tả:** `BUSINESS_RULES.md` (RAG context)
- **Môi trường:** Windows 11, JDK 21, Maven 3.9.16, Embedded Tomcat 10.1.34, Chrome 159 headless
- **Tổng số:** 96 Test Case ID / 149 lượt thực thi (146 Pass, 3 Fail là bug #1–#3)
- **Quy ước:** `Pass` = khớp đặc tả; `Fail (Bug #n)` = lệch đặc tả, đã ghi nhận bug.

## 2. JUnit 5 — `AuthService` (BR-AUTH-01 → BR-AUTH-03)

| ID | Loại | Tiền điều kiện | Dữ liệu / thao tác | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Positive | DataStore reset | `login("admin","Admin123")` | User role ADMIN, active | Đúng | Pass |
| TC_JU_02 | Positive | DataStore reset | `login("staff","Staff123")` | User role USER | Đúng | Pass |
| TC_JU_03 | Boundary | DataStore reset | `login("  admin  ","Admin123")` | Trim username, thành công | Đúng | Pass |
| TC_JU_04 | Negative | DataStore reset | `login("admin","admin123")` | `null` | `null` | Pass |
| TC_JU_05 | Negative | DataStore reset | `login("ghost","Admin123")` | `null` | `null` | Pass |
| TC_JU_06 | Negative | DataStore reset | 4 tổ hợp username/password rỗng hoặc khoảng trắng | `null` | `null` | Pass |
| TC_JU_07 | Negative | DataStore reset | `login(null,"Admin123")` | `null` | `null` | Pass |
| TC_JU_08 | Negative | Tài khoản locked | `login("locked","Locked123")` | `IllegalStateException("Tài khoản đã bị khóa")` | Đúng | Pass |
| TC_JU_09 | Negative | Tài khoản locked | `login("locked","SaiMatKhau1")` | `null` (không lộ khóa) | `null` | Pass |
| TC_JU_10 | Boundary | — | Password: `Abc123` (6), `A1b2c3`, `admin123`, 32 ký tự | `true` | `true` | Pass |
| TC_JU_11 | Negative | — | Password: null, 5 ký tự, 33 ký tự, `abcdef`, `123456`, `Abc 123`, tab | `false` | `false` | Pass |
| TC_JU_12 | Positive | Username/email chưa tồn tại | `register("newuser","newuser@clinic.vn","New123","New123")` | User mới role USER, active, login được | Đúng | Pass |
| TC_JU_13 | Boundary | Username/email chưa tồn tại | `register("  trimguy  ","  trim@clinic.vn  ",...)` | Lưu `trimguy`, `trim@clinic.vn` | Đúng | Pass |
| TC_JU_14 | Negative | admin tồn tại | `register("ADMIN","other@clinic.vn",...)` | `IllegalArgumentException("Tên đăng nhập đã tồn tại")` | Đúng | Pass |
| TC_JU_15 | Negative | — | Username: null, `ab`, `abc def`, `user@name`, `user-name`, 21 ký tự | `IllegalArgumentException` | Đúng | Pass |
| TC_JU_16 | Negative | — | Email: null, `abc`, `a@b`, `a b@clinic.vn`, `a@b@clinic.vn`, `a@clinic` | `IllegalArgumentException` | Đúng | Pass |
| TC_JU_17 | Negative | admin@clinic.vn tồn tại | `register("newuser","admin@clinic.vn",...)` | `IllegalArgumentException("Email đã được sử dụng")` | Đúng | Pass |
| TC_JU_18 | Negative | — | Password `abcdef` | `IllegalArgumentException` | Đúng | Pass |
| TC_JU_19 | Negative | — | `Abc123` / confirm `Abc124` | `IllegalArgumentException("Xác nhận mật khẩu không khớp")` | Đúng | Pass |
| TC_JU_20 | Negative | — | confirm `null` | `IllegalArgumentException` | Đúng | Pass |
| TC_JU_21 | Negative | — | `register("ab", "new@clinic.vn", "Abc123", "Abc123")` | Không lưu user/email | Không lưu | Pass |

## 3. JUnit 5 — `ClinicService` (BR-SVC-01 → BR-SVC-07)

| ID | Loại | Tiền điều kiện | Dữ liệu / thao tác | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_22 | Positive | 5 dịch vụ seed | `findAll()` | 5 phần tử, DV-001…DV-005 | Đúng | Pass |
| TC_JU_23 | Positive | 5 dịch vụ seed | `findById(2)`, `findById(999)` | DV-002; null | Đúng | Pass |
| TC_JU_24 | Positive | 5 dịch vụ seed | `search("dv-001")` | 1 kết quả DV-001 | Đúng | Pass |
| TC_JU_25 | Positive | 5 dịch vụ seed | `search("Siêu Âm")` | 1 kết quả DV-002 | Đúng | Pass |
| TC_JU_26 | Positive | 5 dịch vụ seed | `search("Răng")` | 1 kết quả DV-004 | Đúng | Pass |
| TC_JU_27 | Boundary | 5 dịch vụ seed | `search(null)`, `search("")`, `search("   ")` | 5 kết quả | Đúng | Pass |
| TC_JU_28 | Negative | 5 dịch vụ seed | `search("zzz-khong-ton-tai")` | Danh sách rỗng | Rỗng | Pass |
| TC_JU_29 | Positive | Mã DV-100 chưa tồn tại | `create("  dv-100  ","  Đo Điện Tâm Đồ  ",120000,10,"  Tim mạch  ")` | Normalize code/name/department, id > 0 | Đúng | Pass |
| TC_JU_30 | Negative | DV-001 tồn tại | `create("dv-001",...)` | `IllegalArgumentException("Mã dịch vụ đã tồn tại...")` | Đúng | Pass |
| TC_JU_31 | Negative | — | Code: null, rỗng, `AB`, `DV 006`, `DV_006`, 16 ký tự | `IllegalArgumentException` | Đúng | Pass |
| TC_JU_32 | Boundary | Mã mới | Name `AB`, `Aa` | Tạo thành công (2 ký tự) | Đúng | Pass |
| TC_JU_33 | Boundary | Mã mới | Name 100 / 101 ký tự | 100 OK; 101 lỗi | Đúng | Pass |
| TC_JU_34 | Boundary | Mã mới | Name `A` | `IllegalArgumentException` | Đúng | Pass |
| TC_JU_35 | Boundary | Mã mới | Fee 50.000.000 / 50.000.001 | OK / lỗi | Đúng | Pass |
| TC_JU_36 | Negative | Mã mới | Fee 0, −1, −250000 | `IllegalArgumentException` | Đúng | Pass |
| TC_JU_37 | Boundary | Mã mới | Quota 0 / 200 | OK | Đúng | Pass |
| TC_JU_38 | Negative | Mã mới | Quota −1 / 201 / 500 | `IllegalArgumentException` | Đúng | Pass |
| TC_JU_39 | Boundary | Mã mới | Department 2 / 50 ký tự | OK | Đúng | Pass |
| TC_JU_40 | Negative | Mã mới | Department null, rỗng, `"   "`, `A` | `IllegalArgumentException` | Đúng | Pass |
| TC_JU_41 | Negative | Mã mới | Department 51 ký tự | `IllegalArgumentException` | Đúng | Pass |
| TC_JU_42 | Positive | DV-001 tồn tại | `update(1,"DV-001","Khám Nội Tổng Quát (VIP)",350000,40,"Nội khoa")` | Cập nhật đúng id 1, vẫn 5 dịch vụ | Đúng | Pass |
| TC_JU_43 | Negative | — | `update(999,...)` | `IllegalArgumentException("Không tìm thấy dịch vụ...")` | Đúng | Pass |
| TC_JU_44 | Negative | DV-002 tồn tại | `update(1,"DV-002",...)` | `IllegalArgumentException("Mã dịch vụ đã tồn tại...")` | Đúng | Pass |
| TC_JU_45 | Positive | DV-001 tồn tại | `delete(1)` | Xóa, còn 4, findById null | Đúng | Pass |
| TC_JU_46 | Negative | — | `delete(999)` | `IllegalArgumentException("Không tìm thấy dịch vụ để xóa...")` | Đúng | Pass |

## 4. JUnit 5 — `BillingService` (BR-BILL-01 → BR-BILL-04)

| ID | Loại | Dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_47 | Negative | fee 0, −1, −500000 | `IllegalArgumentException("Phí dịch vụ phải lớn hơn 0")` | Đúng | Pass |
| TC_JU_48 | Negative | qty 0, −1, 51, 100 | `IllegalArgumentException("Số lượt dịch vụ phải từ 1 đến 50")` | Đúng | Pass |
| TC_JU_49 | Boundary | fee 100000, qty 50 | 4.250.000 | 4.250.000 | Pass |
| TC_JU_50 | Boundary | fee 500000, qty 1 | 500.000 | 500.000 | Pass |
| TC_JU_51 | Boundary | fee 500000, qty 2 | 1.000.000 | 1.000.000 | Pass |
| TC_JU_52 | Boundary | fee 500000, qty 3 | 1.350.000 | 1.350.000 | Pass |
| TC_JU_53 | Boundary | fee 500000, qty 5 | 2.250.000 | 2.250.000 | Pass |
| TC_JU_54 | Boundary | fee 500000, qty 6 | 2.550.000 | 2.550.000 | Pass |
| TC_JU_55 | Positive | fee 100000, qty 15 | 1.275.000 | 1.275.000 | Pass |
| TC_JU_56 | Positive | fee 500000, qty 3, BHYT20 | 1.080.000 | 1.080.000 | Pass |
| TC_JU_57 | Boundary | fee 1000000, qty 1, BHYT20 | 800.000 | 800.000 | Pass |
| TC_JU_58 | Boundary | fee 10.000.000, qty 1, BHYT20 | 9.400.000 (cap 600.000) | 9.400.000 | Pass |
| TC_JU_59 | Boundary | fee 100000, qty 10, BHYT20 (afterBulk 850.000) | **850.000** (không giảm) | **680.000** | **Fail (Bug #1)** |
| TC_JU_60 | Negative | fee 100000, qty 6, BHYT20 | 510.000 | 510.000 | Pass |
| TC_JU_61 | Positive | fee 500000, qty 3, VIPCARE | 945.000 | 945.000 | Pass |
| TC_JU_62 | Boundary | fee 10.000.000, qty 3, VIPCARE | 25.800.000 (cap 1.200.000) | 25.800.000 | Pass |
| TC_JU_63 | Positive | `vipcare`, `"  VIPCARE  "`, `VipCare` | 945.000 | 945.000 | Pass |
| TC_JU_64 | Boundary | null, rỗng, khoảng trắng, tab | 1.350.000 | 1.350.000 | Pass |
| TC_JU_65 | Negative | `ABC123`, `BHYT`, `VIP`, `BHYT21` | `IllegalArgumentException` chứa mã | Đúng | Pass |
| TC_JU_66 | Boundary | (333333,2), (100000,1), (123456,3) | 666.666; 100.000; 333.331 | Đúng | Pass |
| TC_JU_67 | Positive | fee 1000, qty 1, VIPCARE | ≥ 0 | 700 | Pass |

## 5. TestNG — Servlet (BR-AUTH-04, BR-SVC-01, BR-SVC-07)

| ID | Group | Mock / dữ liệu | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | smoke | `LoginServlet.doGet`, session null | Forward login.jsp | Đúng | Pass |
| TC_NG_02 | smoke | `doGet`, session có currentUser | Redirect `/services` | Đúng | Pass |
| TC_NG_03 | regression | `doGet`, param `registered=true` | Attribute success + forward login.jsp | Đúng | Pass |
| TC_NG_04 | smoke | `doPost("admin","Admin123")`, getSession(true) | Session có currentUser, redirect `/services` | Đúng | Pass |
| TC_NG_05 | regression | `doPost`, sai mật khẩu | error + forward, không session | Đúng | Pass |
| TC_NG_06 | regression | `doPost("locked","Locked123")` | error "Tài khoản đã bị khóa" + forward | Đúng | Pass |
| TC_NG_07 | smoke | `RegisterServlet.doGet` | Forward register.jsp | Đúng | Pass |
| TC_NG_08 | smoke | `doPost("newmember",...,"New123","New123")` | Redirect `/login?registered=true`, role USER | Đúng | Pass |
| TC_NG_09 | regression | `doPost` username `admin` | error "Tên đăng nhập đã tồn tại" + forward | Đúng | Pass |
| TC_NG_10 | regression | `doPost`, confirm sai | error "Xác nhận mật khẩu không khớp" + forward | Đúng | Pass |
| TC_NG_11 | smoke | `LogoutServlet.doGet`, có session | invalidate + redirect `/login` | Đúng | Pass |
| TC_NG_12 | regression | `LogoutServlet.doGet`, không session | Không invalidate, redirect `/login` | Đúng | Pass |
| TC_NG_13 | smoke | `ServiceServlet.doGet`, chưa login | Redirect `/login` | Đúng | Pass |
| TC_NG_14 | smoke | `doGet`, đã login | Attribute services 5 phần tử + forward | Đúng | Pass |
| TC_NG_15 | regression | `doGet?keyword=DV-001` | 1 phần tử DV-001 + attribute keyword | Đúng | Pass |
| TC_NG_16 | smoke | `doPost` action save, DV-200, đã login | success "Thêm dịch vụ mới thành công", 6 dịch vụ | Đúng | Pass |
| TC_NG_17 | regression | `doPost` fee `abc` | error "phải là số hợp lệ", không thêm | Đúng | Pass |
| TC_NG_18 | regression | `doPost` action delete id 1 | success "Đã xóa dịch vụ thành công", 4 dịch vụ | Đúng | Pass |
| TC_NG_19 | regression | `doPost` id 1, tên mới | success "Cập nhật dịch vụ thành công", đúng bản ghi | Đúng | Pass |
| TC_NG_20 | regression | `doPost` không session, action delete id 1 | Redirect `/login`, không xóa (BR-SVC-01) | Không redirect, đã xóa DV-001 | **Fail (Bug #2)** |

## 6. Selenium — E2E UI

| ID | Tiền điều kiện | Các bước | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | AppServer chạy | Mở `/login`; nhập admin/Admin123; bấm `#btn-login` | URL `/services`, welcome chứa admin | Đúng; screenshot | Pass |
| TC_SE_02 | AppServer chạy | Nhập admin/SaiMatKhau1; bấm login | Ở `/login`, error đúng thông điệp | Đúng | Pass |
| TC_SE_03 | AppServer chạy | Mở `/register`; nhập username `qa<timestamp>`, email, Qa1234/Qa1234; submit | `/login?registered=true`, success "Đăng ký tài khoản thành công" | Đúng | Pass |
| TC_SE_04 | AppServer chạy | Đăng ký với confirm Qa12345 | Ở `/register`, error "Xác nhận mật khẩu không khớp" | Đúng | Pass |
| TC_SE_05 | Đã đăng nhập admin | Tạo `DV-<timestamp>`, tên, fee 250000, quota 15, Nội khoa; Lưu | success, dòng mới đúng tên | Đúng; dọn dữ liệu | Pass |
| TC_SE_06 | Đã đăng nhập admin | Tìm `DV-001`; sau đó tìm `khong-ton-tai-123` | 1 dòng DV-001; 0 dòng | Đúng | Pass |
| TC_SE_07 | Đã đăng nhập admin, DV-001 tồn tại | Bấm `#btn-edit-1`; sửa tên; bấm `#btn-save` | success "Cập nhật dịch vụ thành công", tên đổi | error "Mã dịch vụ đã tồn tại: DV-001"; tên không đổi | **Fail (Bug #3)** |
| TC_SE_08 | Đã đăng nhập admin | Tạo `DV-<timestamp>`; bấm Xóa dòng đó | success "Đã xóa dịch vụ thành công", dòng biến mất | Đúng | Pass |
| TC_SE_09 | Chưa đăng nhập | Mở trực tiếp `/services` | Redirect `/login`, form login hiển thị | Đúng | Pass |

## 7. Tổng hợp & truy vết

| Bộ | TC ID | Lượt chạy | Pass | Fail | Report |
| :--- | :--- | :---: | :---: | :---: | :--- |
| JUnit 5 | TC_JU_01 → TC_JU_67 | 120 | 119 | 1 | `target/surefire-reports/` |
| TestNG | TC_NG_01 → TC_NG_20 | 20 | 19 | 1 | `target/surefire-reports/index.html`, `emailable-report.html` |
| Selenium | TC_SE_01 → TC_SE_09 | 9 | 8 | 1 | `target/extent-reports/selenium-report.html`, `screenshots/` |
| **Tổng** | **96 ID** | **149** | **146** | **3** | |

Bug #1: `BillingService` — ngưỡng BHYT20 dùng `subtotal` thay vì `afterBulk` (TC_JU_59).
Bug #2: `ServiceServlet.doPost` — thiếu kiểm tra đăng nhập (TC_NG_20).
Bug #3: `services.jsp` — `name="serviceId"` ≠ `getParameter("id")` (TC_SE_07).
