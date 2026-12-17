# Nhật ký AI: Thiết kế Test Plan & Test Case (Gen AI + RAG)

## 1. Ngữ cảnh & Mục tiêu

- Dự án: **Clinic Schedule Mini** (SOF309) — Java Servlet/JSP, Embedded Tomcat, dữ liệu CSV trong RAM.
- Cần: Test Plan (Y2) và bộ Test Case (Y1) phủ 3 module `AuthService`, `ClinicService`, `BillingService` + 4 servlet + 3 trang JSP.
- Ràng buộc: **không sửa `src/main/`**, đặc tả chuẩn là `BUSINESS_RULES.md`; mọi lệch đặc tả phải ghi là Fail (bug).
- Yêu cầu tối thiểu của đề: ≥ 28 TC (JUnit ≥ 12, TestNG ≥ 8 với ≥ 3 `smoke`, Selenium ≥ 8).

## 2. Prompt đã gửi cho AI

### Prompt 1 (RAG — nạp toàn bộ `BUSINESS_RULES.md`)

> "Bạn là QA engineer. Dưới đây là `BUSINESS_RULES.md` của ứng dụng Clinic Schedule Mini. Hãy bóc tách **từng Business Rule** thành test case theo phân vùng tương đương và phân tích giá trị biên. Chia thành 3 nhóm: JUnit 5 (service), TestNG + Mockito (servlet), Selenium POM (UI). Mỗi case ghi: ID, loại (Positive/Negative/Boundary), input cụ thể, expected result bám đúng câu chữ của rule. Cuối cùng liệt kê các vị trí code có khả năng lệch đặc tả để tôi kiểm tra."

### Prompt 2 (bổ sung sau khi đọc code)

> "Đây là `BillingService.java`, `ServiceServlet.java`, `services.jsp`. Đối chiếu với các rule liên quan và chỉ ra chính xác dòng nào có thể sai. Đừng sửa code, chỉ mô tả hành vi thực tế dự kiến và test case nào sẽ phát hiện."

## 3. Kết quả AI sinh ra (Raw Output — trích)

```text
Nhóm A - AuthService (BR-AUTH-01..03)
  Login: đúng/sai mật khẩu, username không tồn tại, null/rỗng/khoảng trắng, tài khoản inactive
  Password: độ dài 6..32, phải có chữ + số, không khoảng trắng
  Register: regex username, regex email, trùng username/email, confirm khớp, trim

Nhóm B - ClinicService (BR-SVC-01..07)
  findAll/findById/search (code, name, department, không phân biệt hoa thường)
  create/update/delete + validate: code ^[A-Z0-9-]{3,15}$,
  name 2..100, fee (0..50_000_000], quota 0..200, department 2..50

Nhóm C - BillingService (BR-BILL-01..04)
  fee <= 0, qty ngoài 1..50
  bulk: 1-2 -> 0%, 3-5 -> 10%, 6-50 -> 15%
  BHYT20: afterBulk >= 1_000_000, giảm 20%, cap 600_000
  VIPCARE: giảm 30%, cap 1_200_000
  mã rỗng -> không giảm, mã lạ -> IllegalArgumentException
  làm tròn Math.round

Rủi ro phát hiện:
  1. BHYT20 có thể đang so ngưỡng trên subtotal thay vì afterBulk.
  2. ServiceServlet.doPost có thể thiếu kiểm tra đăng nhập.
  3. Form sửa dịch vụ có thể gửi sai tên tham số id.
```

## 4. Chỉnh sửa của sinh viên & lý do

- **Bỏ các case trùng**: AI sinh 3 case "login sai mật khẩu" ở 3 nhóm khác nhau → gộp thành TC_JU_04.
- **Bổ sung case AI bỏ sót**: `locked` + **sai** mật khẩu phải trả `null` (không lộ trạng thái khóa) — vì code kiểm tra mật khẩu trước khi kiểm tra `active`; đây là hành vi đúng đặc tả nhưng AI không nghĩ tới.
- **Chuẩn hóa giá trị biên**: tự chọn 5/6/32/33 ký tự cho password, 1/2/100/101 cho tên, 50.000.000/50.000.001 cho phí, quota 0/200/201, qty 1/2/3/5/6/50, afterBulk 850.000/1.000.000 cho BHYT20.
- **Chuẩn hóa ID**: `TC_JU_01..67`, `TC_NG_01..20`, `TC_SE_01..09` để trace với class/method.
- **Tách case bug**: 3 case phát hiện lỗi được đánh dấu riêng (`@Tag("known-bug")` hoặc group `regression`) để CI tách job và không che giấu kết quả.
- **Gộp case biên vào `@ParameterizedTest`**: AI sinh mỗi giá trị một method; gộp bằng `@ValueSource`/`@CsvSource`/`@NullSource` cho gọn và dễ bảo trì.

**Kết quả:** `testcase.md` (96 TC ID), `docs/TEST_CASES.md`, `docs/TEST_PLAN.md`.
