# KIẾN TRÚC KIỂM THỬ — CLINIC SCHEDULE MINI

> Tài liệu mô tả cấu trúc test của dự án, được tổ chức theo mẫu tham chiếu `SOF309_SD21304_TS02636_LINH-dev`
> (`backend/src/test`, `docs/`, `.github/workflows/test.yml`), áp dụng cho dự án single-module `TS02445_NGUYEN-TRINH-THAI-HUNG`.
> Toàn bộ thay đổi chỉ nằm trong `src/test`, `pom.xml`, `testng*.xml`, `.github/workflows/`, `docs/` và tài liệu — **không sửa `src/main`**.

## 1. Cấu trúc thư mục

```text
TS02445_NGUYEN-TRINH-THAI-HUNG/
├── pom.xml                             # 3 profile: junit (default), testng, selenium
├── testng.xml                          # Suite chạy toàn bộ servlet test (smoke + regression)
├── testng-smoke.xml                    # Suite chỉ chạy group smoke (CI)
├── testcase.md                         # 96 TC + kết quả thực thi + bug
├── AI_EVIDENCE.md                      # Test Plan (Y2) + minh chứng 5 giai đoạn AI (Y6)
├── BUSINESS_RULES.md                   # Đặc tả chuẩn (RAG context)
├── screenshots/                        # Ảnh chụp màn hình Selenium (.gitkeep)
├── docs/
│   ├── TEST_PLAN.md
│   ├── TEST_CASES.md
│   ├── TEST_ARCHITECTURE.md
│   ├── SPECIFICATIONS.md
│   ├── reports/                        # Bản chụp report để nộp kèm
│   └── ai-logs/                        # 01..06 + README
├── .github/workflows/test.yml          # CI: junit, testng smoke, selenium, known-defects
└── src/test/java/com/demo/
    ├── junit/                          # JUnit 5 unit test service
    │   ├── AuthServiceTest.java        # TC_JU_01→21
    │   ├── ClinicServiceTest.java      # TC_JU_22→46
    │   └── BillingServiceTest.java     # TC_JU_47→67
    ├── testng/                         # TestNG + Mockito servlet test
    │   ├── BaseServletTestNG.java      # Mock request/response/session/dispatcher
    │   ├── LoginServletTestNG.java     # TC_NG_01→06
    │   ├── RegisterServletTestNG.java  # TC_NG_07→10
    │   ├── LogoutServletTestNG.java    # TC_NG_11→12
    │   └── ServiceServletTestNG.java   # TC_NG_13→20
    └── selenium/
        ├── base/                       # Hạ tầng Selenium
        │   ├── TestConfig.java         # base.url, headless, screenshot.dir
        │   ├── DriverFactory.java      # Chrome options (headless/new)
        │   ├── DriverManager.java      # ThreadLocal WebDriver
        │   ├── AppServerBootstrap.java # Tự start Embedded Tomcat cho E2E
        │   ├── ExtentManager.java      # Extent Report (HTML)
        │   ├── ScreenshotExtension.java# Chụp ảnh + gắn vào report
        │   └── SeleniumBase.java       # @BeforeAll server, @BeforeEach/@AfterEach driver
        ├── pages/                      # Page Object Model
        │   ├── BasePage.java
        │   ├── LoginPage.java
        │   ├── RegisterPage.java
        │   └── ServicesPage.java
        └── tests/                      # TC_SE_01→09
            ├── TC_SE_01_LoginSuccessTest.java
            ├── TC_SE_02_LoginWrongCredentialsTest.java
            ├── TC_SE_03_RegisterSuccessTest.java
            ├── TC_SE_04_RegisterPasswordMismatchTest.java
            ├── TC_SE_05_ServiceCreateTest.java
            ├── TC_SE_06_ServiceSearchTest.java
            ├── TC_SE_07_ServiceUpdateTest.java
            ├── TC_SE_08_ServiceDeleteTest.java
            └── TC_SE_09_ServiceAccessControlTest.java
```

## 2. Ba nhánh kiểm thử

### 2.1. JUnit 5 — Unit test service (`com.demo.junit`)

- Chạy mặc định bằng `mvn test` hoặc `mvn test -Pjunit` (profile `junit` activeByDefault).
- Dùng `@Nested` theo nhóm nghiệp vụ, `@ParameterizedTest` + `@ValueSource`/`@CsvSource`/`@NullSource`/`@NullAndEmptySource`, `assertThrows`, `assertAll`.
- `DataStore.getInstance().reset()` trong `@BeforeEach` đảm bảo dữ liệu CSV gốc cho mọi test.
- Test phát hiện bug #1 được tag `@Tag("known-bug")`.

```bash
mvn test -Pjunit
mvn test -Pjunit "-DexcludedGroups=known-bug"   # dùng cho CI (bỏ test bug đã biết)
mvn test -Pjunit "-Dgroups=known-bug"           # chỉ chạy test phát hiện bug
```

| Class | Nội dung | Số TC |
| :--- | :--- | :---: |
| `AuthServiceTest` | Login (null/rỗng/sai/khóa), password 6–32, register (regex, trùng, confirm) | 21 |
| `ClinicServiceTest` | findAll/search/findById, create (code/name/fee/quota/department + biên), update, delete | 25 |
| `BillingServiceTest` | Input, bulk 0/10/15%, BHYT20 (ngưỡng/cap/bug), VIPCARE (cap), làm tròn | 21 |

Kết quả: **120 lượt test — 119 Pass, 1 Fail (Bug #1)**.

### 2.2. TestNG — Servlet test (`com.demo.testng`)

- `BaseServletTestNG` mock `HttpServletRequest`, `HttpServletResponse`, `HttpSession`, `RequestDispatcher`; helper `loggedInAs`, `notLoggedIn`, `stubLoginForm`, `stubRegisterForm`.
- Test dùng `groups = {"smoke", "regression"}`; 9 TC `smoke`.
- `testng.xml` chạy toàn bộ; `testng-smoke.xml` chỉ chạy `smoke`; hỗ trợ `-Dgroups=smoke` qua profile `testng-groups`.

```bash
mvn test -Ptestng                                            # 20 test
mvn test -Ptestng -Dgroups=smoke                             # 9 test smoke
mvn test -Ptestng "-Dsurefire.suiteXmlFiles=testng-smoke.xml" # 9 test smoke
```

| Class | Nội dung | Smoke |
| :--- | :--- | :---: |
| `LoginServletTestNG` | GET chưa/đã đăng nhập, registered=true, POST success/sai mật khẩu/khóa | 3 |
| `RegisterServletTestNG` | GET, POST success, trùng username, confirm sai | 2 |
| `LogoutServletTestNG` | Có/không session | 1 |
| `ServiceServletTestNG` | Phân quyền GET, list, search, create, lỗi số, delete, update, **auth bypass (Bug #2)** | 3 |

Kết quả: **20 test — 19 Pass, 1 Fail (Bug #2)**; smoke **9/9 Pass**.
Report: `target/surefire-reports/index.html`, `emailable-report.html`, `testng-results.xml`.

### 2.3. Selenium — E2E UI test (`com.demo.selenium`)

- JUnit 5 + Page Object Model + Extent Report.
- `SeleniumBase`:
  - `@BeforeAll`: `AppServerBootstrap.ensureStarted()` — nếu cổng 8080 đã có server thì dùng lại; nếu chưa thì khởi động Embedded Tomcat ngay trong JVM test (set parent classloader để JSP/Jasper hoạt động).
  - `@BeforeEach`: tạo Chrome mới (`--headless=new` mặc định, đổi bằng `-Dheadless=false`).
  - `@AfterEach`: chụp screenshot vào `screenshots/`, gắn base64 vào Extent Report, quit driver.
- `ExtentManager` xuất `target/extent-reports/selenium-report.html`; screenshot cũng lưu file PNG riêng.
- Dữ liệu động: `qa<6 số cuối timestamp>`, `DV-<6 số cuối timestamp>`; test tạo dữ liệu tự xóa.

| Mã | Class | Nội dung |
| :--- | :--- | :--- |
| TC_SE_01 | `TC_SE_01_LoginSuccessTest` | admin/Admin123 → `/services`, `#welcome-user` |
| TC_SE_02 | `TC_SE_02_LoginWrongCredentialsTest` | Sai mật khẩu → `#error-msg` |
| TC_SE_03 | `TC_SE_03_RegisterSuccessTest` | Đăng ký động → `/login?registered=true` |
| TC_SE_04 | `TC_SE_04_RegisterPasswordMismatchTest` | Confirm sai → lỗi |
| TC_SE_05 | `TC_SE_05_ServiceCreateTest` | Tạo dịch vụ → success + dòng mới |
| TC_SE_06 | `TC_SE_06_ServiceSearchTest` | Tìm `DV-001` (1 dòng), từ khóa lạ (0 dòng) |
| TC_SE_07 | `TC_SE_07_ServiceUpdateTest` | Sửa + Lưu → **Bug #3** (`serviceId` vs `id`) |
| TC_SE_08 | `TC_SE_08_ServiceDeleteTest` | Tạo → xóa → dòng biến mất |
| TC_SE_09 | `TC_SE_09_ServiceAccessControlTest` | `/services` chưa login → `/login` |

```bash
mvn test -Pselenium                          # 9 test (8 Pass, 1 Fail bug #3)
mvn test -Pselenium "-DexcludedGroups=known-bug"  # CI: 8/8 Pass
mvn test -Pselenium -Dheadless=false -Dbase.url=http://localhost:8080
```

Kết quả: **9 test — 8 Pass, 1 Fail (Bug #3)**; 9 screenshot; Extent Report ~418 KB nhúng ảnh.

## 3. Kết quả chạy xác minh (local, 16/12/2026)

| Lệnh | Kết quả |
| :--- | :--- |
| `mvn -q -DskipTests test-compile` | BUILD SUCCESS |
| `mvn test -Pjunit` | 120 tests — 119 Pass, **1 Fail (Bug #1)** |
| `mvn test -Pjunit -DexcludedGroups=known-bug` | 119 tests — 0 Fail |
| `mvn test -Ptestng` | 20 tests — 19 Pass, **1 Fail (Bug #2)** |
| `mvn test -Ptestng -Dgroups=smoke` | 9 tests — 0 Fail |
| `mvn test -Pselenium` | 9 tests — 8 Pass, **1 Fail (Bug #3)**, 9 screenshots |
| `mvn test -Pselenium -DexcludedGroups=known-bug` | 8 tests — 0 Fail |

> 3 Fail là 3 bug gieo sẵn, test đúng theo đặc tả; không sửa `src/main` và không "làm xanh" bằng cách hạ assertion.

## 4. CI (`.github/workflows/test.yml`)

Workflow gồm 4 job, chạy khi `push`/`pull_request`/`workflow_dispatch`:

1. **`junit`** — `mvn -B test -Pjunit -DexcludedGroups=known-bug`; upload `target/surefire-reports/`.
2. **`testng-smoke`** — `mvn -B test -Ptestng -Dgroups=smoke`; kiểm tra `testng-results.xml` không có skipped; upload report.
3. **`selenium-e2e`** — `mvn -B test -Pselenium -DexcludedGroups=known-bug -Dheadless=true`; upload `screenshots/`, `target/extent-reports/`, `target/surefire-reports/`.
4. **`known-defects`** — job `continue-on-error: true`, chạy riêng các test bug (`-Dgroups=known-bug`, regression TestNG, `TC_SE_07`) để lưu bằng chứng 3 bug; upload report.

> Bộ chính (job 1–3) chạy xanh; job 4 chấp nhận đỏ để chứng minh bug đã biết, không che giấu kết quả.

## 5. Quy ước & lưu ý

- Test ID trùng với `testcase.md` và `docs/TEST_CASES.md`.
- Không sửa `src/main/**`; mọi sai lệch ghi thành bug.
- Test độc lập: reset `DataStore`, dùng mock mới, dữ liệu UI động.
- Report/screenshot là artifact của CI, đồng thời được lưu bản chụp trong `docs/reports/`.
