# Nhật ký AI: Debug stack trace & Sinh GitHub Actions

## 1. Ngữ cảnh & Mục tiêu

- Bộ Selenium ban đầu fail ngay khi khởi động server: `IllegalStateException: AppServer không phản hồi tại http://localhost:8080`.
- Log Tomcat có `BindException: Address already in use` và `ClassNotFoundException: org.apache.jasper.servlet.JspServlet`, HTTP trả 503.
- Cần sinh workflow CI chạy 3 bộ test + job riêng cho bug đã biết, upload report/screenshot.

## 2. Prompt đã gửi cho AI

### Prompt 1 — Debug

> "Test Selenium lỗi:
> `IllegalStateException: Không thể khởi động AppServer cho Selenium: AppServer không phản hồi tại http://localhost:8080`.
> Log Tomcat:
> `java.net.BindException: Address already in use: bind`
> `SEVERE: Servlet [jsp] ... ClassNotFoundException: org.apache.jasper.servlet.JspServlet`
> `503 Server Unavailable`.
> Tôi không được sửa `src/main/`. Hãy phân tích nguyên nhân và cách sửa chỉ trong `src/test`."

### Prompt 2 — CI

> "Sinh `.github/workflows/test.yml` cho Maven single-module, JDK 21: job JUnit (`-Pjunit -DexcludedGroups=known-bug`), job TestNG smoke (`-Ptestng -Dgroups=smoke`) có bước kiểm tra `testng-results.xml` không skipped, job Selenium headless (`-Pselenium -DexcludedGroups=known-bug`), và job `known-defects` chạy riêng 3 bug với `continue-on-error`. Upload `target/surefire-reports/`, `target/extent-reports/`, `screenshots/`."

## 3. Kết quả AI sinh ra (Raw Output — trích)

```text
Nguyên nhân 1: một JVM khác đang giữ cổng 8080 (BindException) -> server mới không bind được,
              nhưng tiến trình cũ không phục vụ đúng webapp nên trả 503.
Nguyên nhân 2: khi chạy trong Surefire, webapp Tomcat dùng classloader riêng nên không thấy
              Jasper (tomcat-embed-jasper) trên classpath test -> JspServlet load fail -> 503.
Cách sửa (chỉ trong test):
  - Kiểm tra server đã chạy chưa trước khi start (tránh bind trùng).
  - context.setParentClassLoader(AppServerBootstrap.class.getClassLoader()).
  - Chờ tối đa 30s cho /login trả 2xx/3xx.
```

```yaml
jobs:
  junit:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-java@v4
        with: { java-version: '21', distribution: temurin, cache: maven }
      - run: mvn -B test -Pjunit -DexcludedGroups=known-bug
      - uses: actions/upload-artifact@v4
        if: always()
        with: { name: junit-surefire-report, path: target/surefire-reports/ }
```

## 4. Chỉnh sửa của sinh viên & lý do

- **Xác định đúng nguyên nhân**: kiểm tra `Get-NetTCPConnection -LocalPort 8080` thấy PID Java cũ (từ lần chạy `exec:java` trước) đang giữ cổng → dừng tiến trình, sau đó áp dụng `isServerUp()` để tái sử dụng server nếu có.
- **Sửa JSP 503**: thêm `context.setParentClassLoader(...)` — đây là thay đổi trong **test harness**, không đụng `src/main`.
- **Bổ sung kiểm tra server**: `waitUntilUp(30_000)` + timeout kết nối 1.5s/3s để fail nhanh và rõ ràng.
- **Workflow**: AI sinh 1 job gộp; tách thành **4 job** để CI phản ánh đúng trạng thái từng bộ, đồng thời job `known-defects` dùng `continue-on-error: true` + `|| true` để luôn upload được bằng chứng.
- **Thêm bước verify skipped**: lấy từ workflow tham chiếu, đảm bảo smoke không bị skip âm thầm.
- **JDK**: AI đề xuất JDK 17; đổi sang 21 (máy local dùng 21, pom target 17 nên vẫn tương thích).
- **Cache Maven**: giữ `cache: maven` để CI nhanh.

**Kết quả:** `.github/workflows/test.yml` 4 job; Selenium chạy được cả local và CI mà không cần bật server tay.
