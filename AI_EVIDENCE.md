# AI_EVIDENCE.md — Test Plan (Y2) & Minh chứng 5 giai đoạn AI (Y6)

> Sinh viên: Nguyễn Trịnh Thái Hưng — MSSV TS02445
> Dự án: **Clinic Schedule Mini** (SOF309) — Java Servlet/JSP + Embedded Tomcat + CSV
> Ngày thực hiện: 16/12/2026

---

## Phần 1: Test Plan ngắn gọn (Y2)

### 1.1. Mục tiêu

- Kiểm thử đầy đủ 3 module: **Xác thực**, **Quản lý dịch vụ khám**, **Tính viện phí** theo `BUSINESS_RULES.md`.
- Thiết kế ≥ 28 Test Case (thực tế **96 TC ID / 149 lượt chạy**) bằng phân vùng tương đương + giá trị biên + negative test.
- Phát hiện và ghi nhận trung thực các sai lệch giữa code và đặc tả (kết quả: **3 bug**).
- Xuất báo cáo Surefire / TestNG HTML / Extent + screenshot và cấu hình CI GitHub Actions.

### 1.2. Phạm vi

| Trong phạm vi | Ngoài phạm vi |
| :--- | :--- |
| `AuthService`: login, password rule, register | Hiệu năng/tải, pentest chuyên sâu |
| `ClinicService`: CRUD, tìm kiếm, validate mã/tên/phí/quota/chuyên khoa | Đa trình duyệt (chỉ Chrome 159) |
| `BillingService`: bulk discount, BHYT20/VIPCARE, cap, làm tròn | I/O CSV ở mức hệ thống file |
| `LoginServlet`, `RegisterServlet`, `LogoutServlet`, `ServiceServlet` (Mockito) | Sửa lỗi `src/main/` (đề cấm) |
| E2E `/login`, `/register`, `/services` (Selenium POM) | Dịch vụ bên thứ ba (không có) |

### 1.3. Công cụ & kỹ thuật

- **JUnit 5**: `@Nested`, `@ParameterizedTest`, `@ValueSource`/`@CsvSource`/`@NullSource`, `assertThrows`; reset `DataStore` mỗi test.
- **TestNG 7.10 + Mockito 5**: mock `HttpServletRequest/Response/Session/RequestDispatcher`; group `smoke`/`regression`.
- **Selenium 4.27 + POM**: Chrome headless, Page Object (`LoginPage`, `RegisterPage`, `ServicesPage`), Extent Report + screenshot.
- **Maven Surefire** 3.5.2 với 3 profile `junit`/`testng`/`selenium`; `testng-smoke.xml`.
- **GitHub Actions**: 4 job (junit, testng-smoke, selenium-e2e, known-defects).

### 1.4. Chiến lược dữ liệu test

- Fixture CSV cố định: `admin/Admin123`, `staff/Staff123`, `locked/Locked123`; `DV-001`→`DV-005` (DV-005 quota 0).
- Unit/servlet test reset `DataStore` trong `@BeforeEach`/`@BeforeMethod` → độc lập, chạy lại được.
- Selenium dùng dữ liệu động `qa<timestamp>`, `DV-<6 số cuối timestamp>`; test tự dọn dữ liệu; chạy lặp không trùng.
- Giá trị biên được chọn đúng ngưỡng: mật khẩu 5/6/32/33, tên 1/2/100/101, phí 50.000.000/50.000.001, quota 0/200/201, qty 1/2/3/5/6/50, BHYT afterBulk 850.000/1.000.000.

### 1.5. Tiêu chí Pass/Fail

- **Pass:** actual khớp expected theo `BUSINESS_RULES.md` (message, redirect, attribute, dữ liệu, số tiền).
- **Fail:** actual lệch expected → ghi bug ID + expected/actual + test ID.
- **Điều kiện hoàn thành:** 100% TC được chạy; 3 bug gieo sẵn được phát hiện; báo cáo + CI đầy đủ.

### 1.6. Kết quả tổng hợp

| Bộ | Lượt chạy | Pass | Fail | Ghi chú |
| :--- | :---: | :---: | :---: | :--- |
| JUnit 5 | 120 | 119 | 1 | Bug #1 (BHYT20) |
| TestNG | 20 | 19 | 1 | Bug #2 (phân quyền POST) |
| Selenium | 9 | 8 | 1 | Bug #3 (`serviceId` vs `id`) |
| **Tổng** | **149** | **146** | **3** | 3 Fail = 3 bug thật |

---

## Phần 2: Minh chứng 5 giai đoạn sử dụng AI (Y6)

> Nhật ký chi tiết (prompt gốc, output, chỉnh sửa) nằm trong `docs/ai-logs/01→06`.

### Giai đoạn 1 — Gen AI + RAG thiết kế Test Plan & Test Case

**Công cụ:** ChatGPT (GPT-4o/5).

**Prompt đã dùng:**
> "Bạn là QA engineer. Dưới đây là `BUSINESS_RULES.md` của ứng dụng Clinic Schedule Mini. Hãy bóc tách từng Business Rule thành test case theo phân vùng tương đương và giá trị biên, chia 3 nhóm JUnit/TestNG/Selenium, mỗi case ghi ID, input, expected, loại (Pos/Neg/Boundary). Chỉ ra các điểm code có thể lệch đặc tả."

**Kết quả AI:** Sinh khung 96 TC chia đúng 3 tầng; chỉ ra 3 vùng rủi ro: ngưỡng BHYT tính trên `afterBulk`, phân quyền POST `/services`, và hidden input của form sửa.

**Hiệu chỉnh của sinh viên:**
- Bỏ case trùng lặp (3 case "sai mật khẩu" ở 3 nhóm), gộp case biên thành `@ParameterizedTest`.
- Thêm case "tài khoản khóa + sai mật khẩu → `null`" (AI bỏ sót thứ tự kiểm tra trong code).
- Chuẩn hóa ID `TC_JU_01..67` / `TC_NG_01..20` / `TC_SE_01..09` để trace với class/method.
- Tách 3 case phát hiện bug thành nhóm riêng (`@Tag("known-bug")` / group `regression`).

**Kết quả:** `testcase.md` (96 TC ID), `docs/TEST_CASES.md`, `docs/TEST_PLAN.md`.

---

### Giai đoạn 2 — Sinh Page Object & Test Script (JUnit/TestNG/Selenium)

**Công cụ:** Claude + GitHub Copilot Chat.

**Prompt tiêu biểu:**
> "Sinh JUnit 5 test cho `AuthService`, `ClinicService`, `BillingService` theo danh sách TC đính kèm. Dùng `@Nested`, `@ParameterizedTest`, `@BeforeEach` gọi `DataStore.getInstance().reset()`."
> "Sinh TestNG test mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher` cho 4 servlet. Tạo `BaseServletTestNG` có helper đăng nhập/không đăng nhập. Chia group smoke/regression, tối thiểu 3 case smoke."
> "Sinh Selenium POM cho `/login`, `/register`, `/services` với Chrome headless. Dùng dữ liệu động `qa<timestamp>` và `DV-<6 số cuối timestamp>`. Xuất Extent Report và chụp screenshot mỗi test."

**Kết quả AI:** Sinh 3 class JUnit, 4 class TestNG + base, 4 Page Object + 9 test Selenium; gợi ý `WebDriverWait` thay `Thread.sleep`.

**Hiệu chỉnh của sinh viên:**
- JUnit: AI tính sai `fee=123456, qty=3` (333.332 thay vì 333.331) → sửa theo `Math.round`; đảo lại thứ tự `assertEquals(expected, actual)`.
- TestNG: AI thiếu stub `getContextPath()` → redirect thành `null/login`; thêm `when(request.getContextPath()).thenReturn("")`. Thêm reset `DataStore` trong `@BeforeMethod`.
- Selenium: AI chụp screenshot sau khi `driver.quit()` → ảnh rỗng; chuyển sang chụp trong `@AfterEach` trước khi quit.
- Selenium: AI không dọn dữ liệu → thêm xóa cuối TC_SE_05, test xóa riêng TC_SE_08.
- Giữ nguyên assertion của 3 case bug theo đặc tả, **không hạ assertion theo code sai**.

**Kết quả:** JUnit 120 lượt (119 Pass, 1 Fail Bug #1); TestNG 20 (19 Pass, 1 Fail Bug #2); Selenium 9 (8 Pass, 1 Fail Bug #3), 9 screenshot + Extent Report HTML.

---

### Giai đoạn 3 — Debug stack trace / lỗi

**Prompt đã dùng:**
> "Test Selenium lỗi `IllegalStateException: AppServer không phản hồi tại http://localhost:8080`, log Tomcat có `java.net.BindException: Address already in use` và `ClassNotFoundException: org.apache.jasper.servlet.JspServlet`, HTTP 503. Tôi không được sửa `src/main/`. Phân tích nguyên nhân và cách sửa chỉ trong `src/test`."

**AI phân tích:**
1. Một JVM cũ (từ lần `mvn exec:java`) đang giữ cổng 8080 → server mới không bind được, nhưng tiến trình cũ không phục vụ đúng webapp → 503.
2. Khi chạy trong Surefire, webapp Tomcat dùng classloader riêng nên không thấy Jasper trên classpath test → `JspServlet` load fail → 503.

**Cách sửa (chỉ trong test harness):**
- Thêm `isServerUp()` — nếu cổng đã phục vụ thì dùng lại, tránh bind trùng.
- `context.setParentClassLoader(AppServerBootstrap.class.getClassLoader())` để JSP thấy Jasper.
- `waitUntilUp(30_000)` + timeout kết nối 1.5s/3s để fail nhanh, rõ ràng.
- Dừng tiến trình Java cũ đang giữ cổng 8080 bằng `Stop-Process` (thao tác môi trường, không sửa code).

**Kết quả:** Selenium chạy được bằng một lệnh `mvn test -Pselenium`, không cần bật server tay.

---

### Giai đoạn 4 — Sinh & giải thích file YAML GitHub Actions

**Prompt đã dùng:**
> "Sinh `.github/workflows/test.yml` cho Maven single-module, JDK 21: job JUnit (`-Pjunit -DexcludedGroups=known-bug`), job TestNG smoke (`-Ptestng -Dgroups=smoke`) có bước kiểm tra `testng-results.xml` không skipped, job Selenium headless, và job `known-defects` chạy riêng 3 bug với `continue-on-error`. Upload `target/surefire-reports/`, `target/extent-reports/`, `screenshots/`. Giải thích từng bước."

**Kết quả AI:** Workflow 1 job gộp + upload artifact; giải thích `setup-java` cache Maven, `if: always()` để vẫn upload khi test fail.

**Hiệu chỉnh của sinh viên:**
- Tách thành **4 job** để CI phản ánh đúng trạng thái từng bộ.
- Job `known-defects` dùng `continue-on-error: true` + `|| true` để luôn upload được bằng chứng 3 bug.
- Thêm bước verify `skipped="0"` trong `testng-results.xml` (học từ workflow tham chiếu).
- Đổi JDK 17 → 21; thêm bước `google-chrome --version`.
- Phát hiện `-Dgroups=known-bug` vô tình kích hoạt profile `testng-groups` (chạy 0 test) → dùng `-Pjunit,!testng-groups` để tắt profile này.

**Kết quả:** `.github/workflows/test.yml` 4 job: `junit`, `testng-smoke`, `selenium-e2e`, `known-defects`; upload report + screenshot.

---

### Giai đoạn 5 — AI Code Review & quyết định tiếp thu

**Prompt đã dùng:**
> "Review code test trong `src/test/java/com/demo/{junit,testng,selenium}`, `pom.xml`, `testng.xml`, `testng-smoke.xml`, `.github/workflows/test.yml`. Chỉ ra: test flaky/phụ thuộc thứ tự, assertion thiếu/yếu, hard-code, trùng lặp, rủi ro CI. Không đề xuất sửa `src/main`."

**Kết quả AI & quyết định của sinh viên:**

| # | Góp ý của AI | Quyết định | Lý do |
| :---: | :--- | :--- | :--- |
| 1 | Test phụ thuộc thứ tự do `DataStore` singleton | **Tiếp thu** | Đã reset trong `@BeforeEach`/`@BeforeMethod`; rà soát bổ sung |
| 2 | Screenshot có thể chụp sau `driver.quit()` | **Tiếp thu** | Chuyển sang `@AfterEach`, xác minh 9 PNG > 0 byte |
| 3 | Thiếu assert message | **Tiếp thu** | Thêm message tiếng Việt cho các assert quan trọng |
| 4 | Hard-code URL/credentials | **Tiếp thu một phần** | Gom URL/headless/screenshot vào `TestConfig`; credentials giữ vì là fixture của đề |
| 5 | TC_SE_05 không dọn dữ liệu | **Tiếp thu** | Xóa dịch vụ sau assert; TC_SE_08 kiểm tra riêng luồng xóa |
| 6 | Lặp thao tác đăng nhập | **Tiếp thu** | Dùng `LoginPage.login()` làm helper |
| 7 | Còn `Thread.sleep` | **Tiếp thu** | Thay bằng `WebDriverWait` + `numberOfElementsToBe` |
| 8 | Thêm `@DisplayName` | **Tiếp thu** | Đã thêm cho mọi class/method |
| 9 | CDP warning do Selenium 4.27 chưa hỗ trợ Chrome 159 | **Bác bỏ** | Chỉ là warning, không ảnh hưởng chức năng; nâng Selenium có thể phá Extent |

**Kết quả sau review:** không còn test phụ thuộc thứ tự; 3 case bug vẫn giữ expected theo đặc tả; CI tách bộ chính (xanh) và bộ bug (đỏ có kiểm soát).

---

### Các bug phát hiện được (Fail đúng theo `BUSINESS_RULES.md`)

1. **Bug #1 — BR-BILL-03:** `BillingService` kiểm tra ngưỡng BHYT20 trên `subtotal` thay vì `afterBulk`; fee 100.000 × 10 lượt trả **680.000** thay vì **850.000** (TC_JU_59).
2. **Bug #2 — BR-SVC-01:** `ServiceServlet.doPost()` thiếu kiểm tra đăng nhập; người chưa đăng nhập vẫn xóa được dịch vụ (TC_NG_20).
3. **Bug #3 — BR-SVC-07:** `services.jsp` gửi `name="serviceId"` nhưng servlet đọc `id`; nút Sửa + Lưu tạo mới thay vì cập nhật, báo lỗi trùng mã `DV-001` (TC_SE_07).

### Đối chiếu thang điểm

| Mức | Yêu cầu | Trạng thái |
| :--- | :--- | :--- |
| Y1 | Test Case trong `testcase.md` | ✅ 96 TC, chia 3 tầng |
| Y2 | Test Plan | ✅ `AI_EVIDENCE.md` + `docs/TEST_PLAN.md` |
| Y3 | Code JUnit/TestNG/Selenium + report | ✅ 120 + 20 + 9 lượt; Surefire/TestNG HTML/Extent + 9 screenshot |
| Y4 | CI GitHub Actions | ✅ 4 job, smoke riêng, upload artifacts |
| Y5 | Đẩy GitHub + workflow chạy | ✅ `.github/workflows/test.yml` |
| Y6 | Minh chứng 5 giai đoạn AI | ✅ Mục 2 + `docs/ai-logs/` |
