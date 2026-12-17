package com.demo.junit;

import com.demo.repository.DataStore;
import com.demo.service.BillingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test tầng Service cho module Tính viện phí (BR-BILL-01 -> BR-BILL-04).
 * Các test gắn tag "known-bug" là test phát hiện lỗi lệch đặc tả (ghi nhận Fail trong testcase.md).
 */
@DisplayName("BillingService - Unit Test")
class BillingServiceTest {

    private BillingService billingService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        billingService = new BillingService(DataStore.getInstance());
    }

    @Nested
    @DisplayName("BR-BILL-01: Kiểm tra đầu vào")
    class InputValidation {

        @ParameterizedTest(name = "TC_JU_47 - fee={0} ném lỗi")
        @ValueSource(doubles = {0.0, -1.0, -500_000.0})
        @DisplayName("TC_JU_47 - Phí <= 0 ném IllegalArgumentException")
        void feeNotPositiveThrows(double fee) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> billingService.calculateBill(fee, 1, null));
            assertEquals("Phí dịch vụ phải lớn hơn 0", ex.getMessage());
        }

        @ParameterizedTest(name = "TC_JU_48 - qty={0} ném lỗi")
        @ValueSource(ints = {0, -1, 51, 100})
        @DisplayName("TC_JU_48 - Số lượt ngoài khoảng 1-50 ném IllegalArgumentException")
        void qtyOutOfRangeThrows(int qty) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> billingService.calculateBill(100_000, qty, null));
            assertEquals("Số lượt dịch vụ phải từ 1 đến 50", ex.getMessage());
        }

        @Test
        @DisplayName("TC_JU_49 - Số lượt đúng biên trên 50 hợp lệ")
        void qtyUpperBoundaryValid() {
            assertEquals(4_250_000, billingService.calculateBill(100_000, 50, null));
        }
    }

    @Nested
    @DisplayName("BR-BILL-02: Giảm giá theo gói số lượt")
    class BulkDiscount {

        @Test
        @DisplayName("TC_JU_50 - 1 lượt không giảm giá")
        void qtyOneNoDiscount() {
            assertEquals(500_000, billingService.calculateBill(500_000, 1, null));
        }

        @Test
        @DisplayName("TC_JU_51 - 2 lượt (biên trên nhóm 0%) không giảm giá")
        void qtyTwoNoDiscount() {
            assertEquals(1_000_000, billingService.calculateBill(500_000, 2, null));
        }

        @Test
        @DisplayName("TC_JU_52 - 3 lượt (biên dưới nhóm 10%) giảm 10%")
        void qtyThreeDiscount10() {
            assertEquals(1_350_000, billingService.calculateBill(500_000, 3, null));
        }

        @Test
        @DisplayName("TC_JU_53 - 5 lượt (biên trên nhóm 10%) giảm 10%")
        void qtyFiveDiscount10() {
            assertEquals(2_250_000, billingService.calculateBill(500_000, 5, null));
        }

        @Test
        @DisplayName("TC_JU_54 - 6 lượt (biên dưới nhóm 15%) giảm 15%")
        void qtySixDiscount15() {
            assertEquals(2_550_000, billingService.calculateBill(500_000, 6, null));
        }

        @Test
        @DisplayName("TC_JU_55 - 15 lượt giảm 15%")
        void qtyFifteenDiscount15() {
            assertEquals(1_275_000, billingService.calculateBill(100_000, 15, null));
        }
    }

    @Nested
    @DisplayName("BR-BILL-03: Mã bảo hiểm / ưu đãi")
    class InsuranceDiscount {

        @Test
        @DisplayName("TC_JU_56 - BHYT20 đủ điều kiện (afterBulk >= 1.000.000) giảm 20%")
        void bhyt20Eligible() {
            // 500.000 x 3 = 1.500.000; afterBulk = 1.350.000; giảm 20% = 270.000
            assertEquals(1_080_000, billingService.calculateBill(500_000, 3, "BHYT20"));
        }

        @Test
        @DisplayName("TC_JU_57 - BHYT20 đúng biên afterBulk = 1.000.000 vẫn được giảm 20%")
        void bhyt20BoundaryAfterBulk() {
            assertEquals(800_000, billingService.calculateBill(1_000_000, 1, "BHYT20"));
        }

        @Test
        @DisplayName("TC_JU_58 - BHYT20 áp mức giảm tối đa 600.000")
        void bhyt20DiscountCap() {
            // afterBulk = 10.000.000, 20% = 2.000.000 -> chỉ giảm 600.000
            assertEquals(9_400_000, billingService.calculateBill(10_000_000, 1, "BHYT20"));
        }

        @Test
        @Tag("known-bug")
        @DisplayName("TC_JU_59 - BHYT20 KHÔNG áp dụng khi afterBulk < 1.000.000 (đặc tả) - phát hiện Bug #1")
        void bhyt20NotAppliedWhenAfterBulkBelowThreshold() {
            // 100.000 x 10 = 1.000.000; afterBulk = 850.000 (< 1.000.000) -> đặc tả: không giảm thêm
            // Code hiện tại kiểm tra nhầm trên subtotal nên vẫn giảm -> FAIL (Bug #1)
            assertEquals(850_000, billingService.calculateBill(100_000, 10, "BHYT20"));
        }

        @Test
        @DisplayName("TC_JU_60 - BHYT20 không áp dụng khi cả subtotal và afterBulk đều dưới ngưỡng")
        void bhyt20BelowThresholdBothValues() {
            assertEquals(510_000, billingService.calculateBill(100_000, 6, "BHYT20"));
        }

        @Test
        @DisplayName("TC_JU_61 - VIPCARE giảm 30% không yêu cầu giá trị tối thiểu")
        void vipcareDiscount30() {
            assertEquals(945_000, billingService.calculateBill(500_000, 3, "VIPCARE"));
        }

        @Test
        @DisplayName("TC_JU_62 - VIPCARE áp mức giảm tối đa 1.200.000")
        void vipcareDiscountCap() {
            // afterBulk = 27.000.000, 30% = 8.100.000 -> chỉ giảm 1.200.000
            assertEquals(25_800_000, billingService.calculateBill(10_000_000, 3, "VIPCARE"));
        }

        @ParameterizedTest(name = "TC_JU_63 - code=[{0}] được chuẩn hóa")
        @ValueSource(strings = {"vipcare", "  VIPCARE  ", "VipCare"})
        @DisplayName("TC_JU_63 - Mã bảo hiểm không phân biệt hoa/thường và được trim")
        void insuranceCodeNormalized(String code) {
            assertEquals(945_000, billingService.calculateBill(500_000, 3, code));
        }

        @ParameterizedTest(name = "TC_JU_64 - code=[{0}] không giảm giá")
        @NullAndEmptySource
        @ValueSource(strings = {"   ", "\t"})
        @DisplayName("TC_JU_64 - Mã bảo hiểm null/rỗng không giảm thêm")
        void blankInsuranceCodeNoDiscount(String code) {
            assertEquals(1_350_000, billingService.calculateBill(500_000, 3, code));
        }

        @ParameterizedTest(name = "TC_JU_65 - code=[{0}] ném lỗi")
        @ValueSource(strings = {"ABC123", "BHYT", "VIP", "BHYT21"})
        @DisplayName("TC_JU_65 - Mã bảo hiểm không hợp lệ ném IllegalArgumentException")
        void invalidInsuranceCodeThrows(String code) {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> billingService.calculateBill(500_000, 3, code));
            assertTrue(ex.getMessage().contains("Mã bảo hiểm / ưu đãi không hợp lệ"));
            assertTrue(ex.getMessage().contains(code));
        }
    }

    @Nested
    @DisplayName("BR-BILL-04: Kết quả trả về")
    class Rounding {

        @ParameterizedTest(name = "TC_JU_66 - fee={0}, qty={1} -> {2}")
        @CsvSource({
                "333333, 2, 666666",
                "100000, 1, 100000",
                "123456, 3, 333331"   // 370.368 * 0,9 = 333.331,2 -> làm tròn 333.331
        })
        @DisplayName("TC_JU_66 - Kết quả được làm tròn Math.round")
        void resultRounded(double fee, int qty, double expected) {
            assertEquals(expected, billingService.calculateBill(fee, qty, null));
        }

        @Test
        @DisplayName("TC_JU_67 - Tổng tiền không bao giờ âm")
        void totalNeverNegative() {
            assertTrue(billingService.calculateBill(1_000, 1, "VIPCARE") >= 0);
        }
    }
}
