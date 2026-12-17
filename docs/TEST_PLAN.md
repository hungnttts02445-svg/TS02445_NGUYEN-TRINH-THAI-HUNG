# KẾ HOẠCH KIỂM THỬ (TEST PLAN) — CLINIC SCHEDULE MINI

## 1. Thông tin tài liệu

- **Dự án:** Clinic Schedule Mini — SOF309 (Java Servlet/JSP + Embedded Tomcat + CSV)
- **Tài liệu:** Kế hoạch kiểm thử
- **Phiên bản:** 1.0
- **Ngày lập:** 16/12/2026
- **Công cụ:** JUnit 5, TestNG + Mockito, Selenium WebDriver (POM), Maven Surefire, Extent Report, GitHub Actions
- **Môi trường tham chiếu:** Windows 11, JDK 21 (target 17), Maven 3.9.16, Chrome 159 headless
- **Nguồn đặc tả:** `BUSINESS_RULES.md` (Single Source of Truth)

## 2. Giới thiệu

Clinic Schedule Mini là ứng dụng web quản lý dịch vụ khám và tính viện phí, gồm 3 module nghiệp vụ: **Xác thực** (`AuthService` + 4 servlet), **Quản lý dịch vụ khám** (`ClinicService` + `ServiceServlet` + `services.jsp`) và **Tính viện phí** (`BillingService`). Dữ liệu lưu trong bộ nhớ (`DataStore`) nạp từ 2 file CSV.

Kế hoạch này mô tả chiến lược, phạm vi, môi trường, dữ liệu, tiêu chí Pass/Fail và cách xuất báo cáo cho 3 bộ kiểm thử tự động, phục vụ bài Assignment SOF309 (Y1–Y6).

## 3. Mục tiêu kiểm thử

1. Xác minh toàn bộ quy tắc nghiệp vụ BR-AUTH-01→04, BR-SVC-01→07, BR-BILL-01→04.
2. Phát hiện sai lệch giữa code `src/main/` và đặc tả chuẩn (kỳ vọng tìm được các bug gieo sẵn).
3. Đạt tối thiểu 28 Test Case (JUnit ≥ 12, TestNG ≥ 8 với ≥ 3 `smoke`, Selenium ≥ 8).
4. Sinh đầy đủ báo cáo: Surefire, TestNG HTML/Extent, Extent + screenshot cho UI.
5. Thiết lập CI GitHub Actions chạy test, chạy riêng nhóm `smoke`, upload artifacts.

## 4. Phạm vi kiểm thử

### 4.1. Trong phạm vi

| Khu vực | Đối tượng | Mức kiểm thử |
| :--- | :--- | :--- |
| Xác thực | `AuthService.login/isValidPassword/register` | Unit (JUnit) |
| Xác thực Web | `LoginServlet`, `RegisterServlet`, `LogoutServlet` | Servlet (TestNG + Mockito) |
| Dịch vụ khám | `ClinicService` (CRUD, tìm kiếm, validate) | Unit (JUnit) |
| Dịch vụ khám Web | `ServiceServlet` (GET/POST, phân quyền) | Servlet (TestNG + Mockito) |
| Viện phí | `BillingService.calculateBill` (bulk + bảo hiểm + làm tròn) | Unit (JUnit) |
| Giao diện | `/login`, `/register`, `/services` | E2E (Selenium POM) |
| Báo cáo & CI | Surefire, TestNG HTML, Extent, GitHub Actions | Cấu hình |

### 4.2. Ngoài phạm vi

- Kiểm thử hiệu năng/tải, bảo mật chuyên sâu (pentest), đa trình duyệt ngoài Chrome.
- Kiểm thử dữ liệu CSV ở tầng I/O (được xem là fixture cố định).
- Sửa lỗi trong `src/main/` (đề cấm); mọi lỗi chỉ ghi nhận.

## 5. Hạng mục kiểm thử

| Hạng mục | Trọng tâm | Giao diện |
| :--- | :--- | :--- |
| Auth Service | Đăng nhập, khóa tài khoản, quy tắc mật khẩu, đăng ký, trùng lặp | JUnit |
| Auth Servlet | Forward/redirect, session, thông báo lỗi/thành công | TestNG |
| Clinic Service | Regex mã, biên tên/phí/quota/chuyên khoa, CRUD, tìm kiếm | JUnit |
| Clinic Servlet | Phân quyền GET/POST, tạo/sửa/xóa, lọc từ khóa | TestNG |
| Billing | Ngưỡng giảm giá, BHYT20/VIPCARE, cap, làm tròn | JUnit |
| UI E2E | Đăng ký, đăng nhập, CRUD + tìm kiếm dịch vụ, phân quyền | Selenium |

## 6. Phương pháp tiếp cận

### 6.1. Mức độ & loại kiểm thử

- **Unit test:** JUnit 5 cho 3 service, `DataStore.getInstance().reset()` trong `@BeforeEach`.
- **Servlet test:** TestNG + Mockito, mock toàn bộ request/response/session/dispatcher, kiểm tra `sendRedirect`, `forward`, `setAttribute`, session.
- **E2E UI:** Selenium 4 + Page Object Model, Chrome headless, Extent Report + screenshot mỗi test.
- **Smoke/Regression:** TestNG chia group `smoke` (9 TC) chạy CI nhanh và `regression` (11 TC, gồm bug #2).

### 6.2. Kỹ thuật thiết kế

- Phân vùng tương đương: hợp lệ / không hợp lệ / rỗng.
- Giá trị biên: mật khẩu 6–32, username 3–20, mã 3–15, tên 2–100, chuyên khoa 2–50, phí (0, 50.000.000], quota [0, 200], qty 1–50, ngưỡng BHYT 1.000.000, cap 600.000/1.200.000.
- Negative test: null, rỗng, khoảng trắng, sai định dạng, trùng lặp, sai quyền.
- Data-driven: `@ParameterizedTest` + `@CsvSource`/`@ValueSource`/`@NullSource`.

### 6.3. Chiến lược dữ liệu test

- Fixture cố định: `users.csv` (admin/staff/locked), `services.csv` (DV-001→DV-005, DV-005 quota 0).
- Mỗi unit/servlet test reset `DataStore` để độc lập, không phụ thuộc thứ tự.
- Selenium dùng dữ liệu động: `qa<6 số cuối timestamp>`, `DV-<6 số cuối timestamp>` để chạy lại nhiều lần không trùng; test tạo dữ liệu tự dọn dẹp.
- Không hard-code mật khẩu thật ngoài dữ liệu mẫu của đề.

## 7. Môi trường kiểm thử

| Thành phần | Phiên bản / Ghi chú |
| :--- | :--- |
| OS | Windows 11 (CI: ubuntu-latest) |
| JDK | 21.0.12 (source/target 17) |
| Maven | 3.9.16 |
| Tomcat | Embedded 10.1.34 (tự khởi động trong `AppServerBootstrap` khi chạy Selenium) |
| Chrome | 159.0.8154.59, `--headless=new` |
| Port | 8080 (override `-Dbase.url=...`) |
| Report | `target/surefire-reports/`, `target/extent-reports/selenium-report.html`, `screenshots/` |

## 8. Tiêu chí bắt đầu / kết thúc

### 8.1. Entry criteria

- `mvn -q test-compile` thành công.
- `DataStore` nạp được `users.csv`, `services.csv`.
- Chrome + driver sẵn sàng (Selenium Manager) cho bộ UI.
- `BUSINESS_RULES.md` là baseline đã chốt.

### 8.2. Exit criteria

- Đủ ≥ 28 TC theo yêu cầu (thực tế 96 TC ID / 149 lượt).
- 100% TC thực thi, kết quả được ghi trung thực.
- Tất cả test Pass **trừ** các test phát hiện bug lệch đặc tả; mỗi Fail phải có bug ID + evidence.
- Có đủ báo cáo Surefire/TestNG/Extent + screenshot; CI chạy được.
- 3 bug gieo sẵn được phát hiện và mô tả rõ (Bug #1, #2, #3).

## 9. Tiêu chí Pass/Fail

| Mức | Điều kiện |
| :--- | :--- |
| **Pass** | Actual khớp Expected theo `BUSINESS_RULES.md` (message, mã lỗi, redirect, dữ liệu) |
| **Fail** | Actual lệch Expected; ghi rõ expected/actual, test ID, bug ID |
| **Blocked** | Môi trường không chạy được (không xảy ra trong lần chạy này) |

## 10. Rủi ro & biện pháp

| Rủi ro | Ảnh hưởng | Giảm thiểu |
| :--- | :--- | :--- |
| Chrome/driver không khớp phiên bản | Không chạy được Selenium | Selenium Manager tự tải driver; CI dùng Chrome có sẵn; cho phép `-Dheadless=false` |
| Cổng 8080 bị chiếm | AppServer không start | `AppServerBootstrap` kiểm tra server có sẵn trước khi start; đổi `-Dbase.url` |
| Dữ liệu RAM dùng chung giữa test | Test phụ thuộc thứ tự | Reset `DataStore` mỗi test; Selenium dùng mã/username timestamp và tự dọn dẹp |
| Test phát hiện bug làm CI đỏ | Khó phân biệt lỗi mới | Tách tag/group `known-bug`; CI chạy bộ chính (loại trừ) + job riêng cho known-defects |
| JSP compile chậm lần đầu | Timeout | `WebDriverWait` 15s; server chờ tối đa 30s |

## 11. Sản phẩm bàn giao

- `testcase.md` — 96 Test Case + kết quả thực thi + danh sách bug.
- `AI_EVIDENCE.md` — Test Plan (Y2) + minh chứng 5 giai đoạn AI (Y6).
- `docs/TEST_PLAN.md`, `docs/TEST_CASES.md`, `docs/TEST_ARCHITECTURE.md`, `docs/SPECIFICATIONS.md`.
- `docs/ai-logs/01→06` — nhật ký làm việc với AI.
- Source test: `src/test/java/com/demo/{junit,testng,selenium}`.
- `testng.xml`, `testng-smoke.xml`, `.github/workflows/test.yml`.
- Report: `target/surefire-reports/`, `target/extent-reports/selenium-report.html`, `screenshots/`.

## 12. Lịch trình (4 tuần)

| Tuần | Trọng tâm | Hoạt động |
| :--- | :--- | :--- |
| 1 | Phân tích & thiết kế | Đọc `BUSINESS_RULES.md`, dùng AI+RAG sinh test case, chốt 96 TC |
| 2 | Unit + Servlet | Viết JUnit cho 3 service; TestNG + Mockito cho 4 servlet; chạy và sửa |
| 3 | E2E & Report | Dựng POM, viết 9 test Selenium, Extent + screenshot, xử lý dữ liệu động |
| 4 | CI & hoàn thiện | Workflow GitHub Actions, chạy smoke/regression, tổng hợp bug, hoàn thiện tài liệu |

## 13. Vai trò & trách nhiệm

- **Sinh viên/Người kiểm thử:** thiết kế TC, viết code test, chạy, ghi nhận kết quả/bug, cấu hình CI, viết tài liệu.
- **Giảng viên/Người đánh giá:** đánh giá theo Y1–Y6 và bảo vệ.

## 14. Giả định & phụ thuộc

- `BUSINESS_RULES.md` là chân lý; code hiện tại có thể lệch (đã phát hiện 3 bug).
- Không sửa `src/main/`; nếu cần chạy lại Selenium, server được tự động khởi động.
- Dữ liệu mẫu trong CSV không đổi giữa các lần chạy.
- Báo cáo được sinh lại mỗi lần chạy Maven.
