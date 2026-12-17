# Nhật ký AI: Page Object Model + Selenium + Extent Report

## 1. Ngữ cảnh & Mục tiêu

- Viết 9 test E2E Selenium (yêu cầu ≥ 8) theo Page Object Model: `pages/` (`BasePage`, `LoginPage`, `RegisterPage`, `ServicesPage`) + `tests/` (`TC_SE_01..09`).
- Chrome headless, chờ tường minh (`WebDriverWait`), không dùng `Thread.sleep`.
- Xuất Extent Report HTML + chụp screenshot mỗi test, lưu vào `screenshots/`.
- Dữ liệu động để chạy lặp: username `qa<timestamp>`, mã dịch vụ `DV-<6 số cuối timestamp>`, test tự dọn dữ liệu.
- Không được sửa `src/main/`: server phải do test tự khởi động.

## 2. Prompt đã gửi cho AI

> "Sinh Selenium 4 + JUnit 5 POM cho 3 trang `/login`, `/register`, `/services` của ứng dụng JSP. Tạo `BasePage` với `WebDriverWait`, `LoginPage`, `RegisterPage`, `ServicesPage`. Dùng selector id có sẵn trong JSP. Sinh 9 test: đăng nhập thành công/sai, đăng ký thành công/sai confirm, tạo/tìm/sửa/xóa dịch vụ, chặn `/services` khi chưa đăng nhập. Xuất Extent Report và chụp screenshot mỗi test. Dữ liệu test phải động để chạy lại nhiều lần."

## 3. Kết quả AI sinh ra (Raw Output — trích)

```java
public class ServicesPage extends BasePage {
    public void createService(String code, String name, String fee, String quota, String dept) {
        driver.findElement(By.id("code")).sendKeys(code);
        ...
        driver.findElement(By.id("btn-save")).click();
    }
}

@ExtendWith(ExtentReportExtension.class)
class TC_SE_05_ServiceCreateTest {
    @Test
    void create() {
        driver.get("http://localhost:8080/login");
        ...
        Thread.sleep(2000);
        assertEquals("Thêm dịch vụ mới thành công", driver.findElement(By.id("success-msg")).getText());
    }
}
```

## 4. Chỉnh sửa của sinh viên & lý do

- **`Thread.sleep` → `WebDriverWait`**: AI dùng sleep cố định, chậm và flaky. Thay bằng `wait.until(...)` trong `BasePage` (15s) và các helper `waitForRowWithCode`, `waitForText`.
- **Screenshot bị rỗng**: AI chụp trong `TestWatcher.testSuccessful()` — thời điểm này `@AfterEach` đã `driver.quit()`. Chuyển sang chụp trong `@AfterEach` của `SeleniumBase` **trước khi** quit, lưu PNG + nhúng base64 vào Extent.
- **Server không tự chạy**: AI hard-code `http://localhost:8080` và yêu cầu bật tay. Thêm `AppServerBootstrap` tự start Embedded Tomcat trong JVM test nếu cổng chưa có server.
- **JSP 503 do thiếu Jasper classloader**: xem `05_debug_and_ci_ai.md`.
- **Thiếu dọn dữ liệu**: test tạo dịch vụ nhưng không xóa → chạy lại bị tích lũy. Thêm xóa cuối test TC_SE_05 và test xóa riêng TC_SE_08.
- **Dữ liệu cố định**: username `qauser` chạy lần 2 bị trùng. Đổi sang `qa<6 số cuối timestamp>` / `DV-<6 số cuối timestamp>`.
- **Không đóng driver khi test fail**: bọc `DriverManager.quit()` trong `finally` của `@AfterEach`.
- **Giữ nguyên case bug #3**: AI đề xuất bỏ assertion cập nhật vì "UI hiện lỗi trùng mã"; giữ expected theo BR-SVC-07 để test Fail và ghi bug.

**Kết quả chạy thật:**

```text
mvn test -Pselenium
Tests run: 9, Failures: 1, Errors: 0, Skipped: 0
Fail: TC_SE_07_ServiceUpdateTest -> error "Mã dịch vụ đã tồn tại: DV-001"  (Bug #3)

mvn test -Pselenium -DexcludedGroups=known-bug
Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
```

- 9 screenshot PNG trong `screenshots/` (≈287 KB).
- `target/extent-reports/selenium-report.html` ≈ 418 KB (nhúng ảnh base64).
