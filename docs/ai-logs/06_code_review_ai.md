# Nhật ký AI: Code Review bộ test

## 1. Ngữ cảnh & Mục tiêu

- Sau khi 3 bộ test chạy được, nhờ AI review toàn bộ `src/test` + cấu hình Maven/CI.
- Mục tiêu: tìm điểm làm test flaky, phụ thuộc thứ tự, thiếu assert, hard-code, trùng lặp.
- Sinh viên quyết định tiếp thu hay bác bỏ từng góp ý (không áp dụng máy móc).

## 2. Prompt đã gửi cho AI

> "Review code test trong `src/test/java/com/demo/{junit,testng,selenium}`, `pom.xml`, `testng.xml`, `testng-smoke.xml`, `.github/workflows/test.yml`. Chỉ ra: (1) test có thể flaky hoặc phụ thuộc thứ tự, (2) assertion thiếu/yếu, (3) hard-code nên tách hằng số, (4) trùng lặp nên gộp, (5) rủi ro khi chạy CI. Không đề xuất sửa `src/main`."

## 3. Kết quả AI sinh ra (Raw Output — trích)

```text
1. [High] Test phụ thuộc thứ tự: DataStore là singleton dùng chung, nếu thiếu reset sẽ flaky.
2. [High] Selenium screenshot có thể chụp sau khi driver.quit() -> ảnh rỗng.
3. [Medium] Nhiều assertEquals thiếu message -> khó debug khi CI đỏ.
4. [Medium] Credentials/URL hard-code rải rác -> nên gom vào TestConfig/hằng số.
5. [Medium] TC_SE_05 tạo dữ liệu nhưng không dọn -> chạy lặp sẽ tích lũy.
6. [Low] Các test đăng nhập lặp lại cùng 4 dòng -> tách helper.
7. [Low] Thread.sleep còn sót trong test search.
8. [Low] Nên thêm @DisplayName tiếng Việt cho report dễ đọc.
9. [Info] CDP warning do Selenium 4.27 chưa hỗ trợ Chrome 159, không ảnh hưởng chức năng.
```

## 4. Chỉnh sửa của sinh viên & lý do

| # | Góp ý | Quyết định | Lý do |
| :---: | :--- | :--- | :--- |
| 1 | Reset `DataStore` | **Tiếp thu** | Đã có `@BeforeEach`/`@BeforeMethod`; kiểm tra lại toàn bộ, bổ sung cho lớp TestNG base |
| 2 | Screenshot trước `quit()` | **Tiếp thu** | Chuyển sang `@AfterEach`, đã xác minh 9 PNG > 0 byte |
| 3 | Assert message | **Tiếp thu** | Thêm message tiếng Việt cho các assert quan trọng (đặc biệt case bug) |
| 4 | Gom cấu hình | **Tiếp thu một phần** | Tạo `TestConfig` cho base URL/headless/screenshot dir; credentials mẫu giữ nguyên vì là fixture của đề |
| 5 | Dọn dữ liệu TC_SE_05 | **Tiếp thu** | Xóa dịch vụ sau khi assert, và TC_SE_08 kiểm tra riêng luồng xóa |
| 6 | Helper đăng nhập | **Tiếp thu** | `LoginPage.login()` đã là helper; không tạo thêm lớp trung gian |
| 7 | Bỏ `Thread.sleep` | **Tiếp thu** | Thay bằng `WebDriverWait` + `numberOfElementsToBe` |
| 8 | `@DisplayName` | **Tiếp thu** | Đã thêm cho mọi class/method |
| 9 | CDP warning | **Bác bỏ** | Chỉ là warning, không ảnh hưởng; nâng Selenium có thể phá tương thích Extent |

## 5. Kết quả sau review

- Không còn test phụ thuộc thứ tự: mỗi unit/servlet test reset dữ liệu; Selenium dùng dữ liệu động.
- 3 case bug vẫn giữ expected theo `BUSINESS_RULES.md` (không bị "làm xanh").
- CI tách bộ chính (xanh) và bộ bug (đỏ có kiểm soát) — minh bạch kết quả.

```text
JUnit:    120 lượt - 119 Pass - 1 Fail (Bug #1)
TestNG:    20 lượt -  19 Pass - 1 Fail (Bug #2)
Selenium:   9 lượt -   8 Pass - 1 Fail (Bug #3)
```
