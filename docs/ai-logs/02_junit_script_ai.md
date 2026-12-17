# Nhật ký AI: Sinh JUnit 5 cho 3 Service

## 1. Ngữ cảnh & Mục tiêu

- Viết unit test JUnit 5 cho 3 lớp service, tối thiểu 12 TC (thực tế 67 TC ID / 120 lượt chạy).
- Dùng `@Nested`, `@ParameterizedTest`, `@ValueSource`, `@CsvSource`, `@NullSource`, `assertThrows`, `assertAll`.
- `DataStore` là singleton nạp CSV, phải reset trước mỗi test để test độc lập.
- Case bug #1 (`TC_JU_59`) phải giữ expected theo **`BUSINESS_RULES.md`**, không hạ assertion theo code sai.

## 2. Prompt đã gửi cho AI

> "Sinh JUnit 5 test cho `AuthService`, `ClinicService`, `BillingService` theo danh sách TC đính kèm. Dùng `@Nested` theo nhóm nghiệp vụ, `@ParameterizedTest` cho các case biên. Trong `@BeforeEach` gọi `DataStore.getInstance().reset()`. Riêng BHYT20, thêm case `fee=100000, qty=10`: subtotal = 1.000.000, afterBulk = 850.000, đặc tả nói **không** áp dụng giảm 20% nên expected = 850.000. Assertion phải là `assertEquals(expected, actual)`."

## 3. Kết quả AI sinh ra (Raw Output — trích)

```java
class BillingServiceTest {

    private final BillingService billingService = new BillingService();

    @BeforeEach
    void resetData() {
        DataStore.getInstance().reset();
    }

    @Test
    void bhyt20BelowThreshold() {
        // subtotal 1_000_000, afterBulk 850_000
        assertEquals(850_000, billingService.calculateBill(100_000, 10, "BHYT20"));
    }

    @ParameterizedTest
    @CsvSource({"333333,2,666666", "100000,1,100000", "123456,3,333332"})
    void rounding(double fee, int qty, double expected) { ... }
}
```

## 4. Chỉnh sửa của sinh viên & lý do

- **Sai kết quả làm tròn**: AI tính `123456 × 3 × 0.9 = 333331.2` nhưng ghi expected `333332`. Sửa thành `333331` theo `Math.round`.
- **Đảo tham số `assertEquals`** ở nhiều chỗ (`assertEquals(actual, expected)`), làm thông báo lỗi khó đọc. Chuẩn hóa lại toàn bộ.
- **Thiếu reset ở nested class**: AI đặt `@BeforeEach` chỉ ở lớp ngoài; kiểm tra lại vẫn chạy đúng nhưng thêm reset ở `@BeforeEach` của lớp ngoài để chắc chắn.
- **Gộp case biên**: 20 method riêng lẻ → 4 `@ParameterizedTest` với `@ValueSource`/`@CsvSource`, giảm trùng lặp.
- **Đánh dấu bug**: thêm `@Tag("known-bug")` cho `TC_JU_59` để CI chạy `-DexcludedGroups=known-bug` xanh, đồng thời có job riêng chứng minh bug.
- **Bổ sung case AI thiếu**: `BHYT20` với `fee = 10.000.000, qty = 1` để kiểm tra cap 600.000; `VIPCARE` cap 1.200.000; mã bảo hiểm có khoảng trắng/khác hoa thường.

**Kết quả chạy thật:**

```text
mvn test -Pjunit
Tests run: 120, Failures: 1, Errors: 0, Skipped: 0
Fail: BillingServiceTest$InsuranceDiscount.bhyt20NotAppliedWhenAfterBulkBelowThreshold
      expected: 850000.0 but was: 680000.0   -> Bug #1
```

`mvn test -Pjunit -DexcludedGroups=known-bug` → **119/119 Pass**.
