package com.demo.junit;

import com.demo.model.MedicalService;
import com.demo.repository.DataStore;
import com.demo.service.ClinicService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit Test tầng Service cho module Quản lý Dịch vụ Khám (BR-SVC-01 -> BR-SVC-07).
 */
@DisplayName("ClinicService - Unit Test")
class ClinicServiceTest {

    private ClinicService clinicService;

    @BeforeEach
    void setUp() {
        DataStore.getInstance().reset();
        clinicService = new ClinicService(DataStore.getInstance());
    }

    @Nested
    @DisplayName("BR-SVC-07: Đọc & Tìm kiếm")
    class ReadAndSearch {

        @Test
        @DisplayName("TC_JU_22 - findAll trả về đúng 5 dịch vụ mẫu")
        void findAllReturnsSeedData() {
            List<MedicalService> services = clinicService.findAll();

            assertEquals(5, services.size());
            assertEquals("DV-001", services.get(0).getCode());
            assertEquals("DV-005", services.get(4).getCode());
        }

        @Test
        @DisplayName("TC_JU_23 - findById trả về đúng dịch vụ, id không tồn tại trả về null")
        void findById() {
            assertEquals("DV-002", clinicService.findById(2).getCode());
            assertNull(clinicService.findById(999));
        }

        @Test
        @DisplayName("TC_JU_24 - Tìm kiếm theo mã không phân biệt hoa/thường")
        void searchByCodeIgnoreCase() {
            List<MedicalService> result = clinicService.search("dv-001");

            assertEquals(1, result.size());
            assertEquals("DV-001", result.get(0).getCode());
        }

        @Test
        @DisplayName("TC_JU_25 - Tìm kiếm theo tên dịch vụ")
        void searchByName() {
            List<MedicalService> result = clinicService.search("Siêu Âm");

            assertEquals(1, result.size());
            assertEquals("DV-002", result.get(0).getCode());
        }

        @Test
        @DisplayName("TC_JU_26 - Tìm kiếm theo chuyên khoa")
        void searchByDepartment() {
            List<MedicalService> result = clinicService.search("Răng");

            assertEquals(1, result.size());
            assertEquals("DV-004", result.get(0).getCode());
        }

        @ParameterizedTest(name = "TC_JU_27 - keyword=[{0}] trả về toàn bộ")
        @NullAndEmptySource
        @ValueSource(strings = {"   "})
        @DisplayName("TC_JU_27 - Keyword null/rỗng trả về toàn bộ danh sách")
        void searchBlankReturnsAll(String keyword) {
            assertEquals(5, clinicService.search(keyword).size());
        }

        @Test
        @DisplayName("TC_JU_28 - Không tìm thấy kết quả trả về danh sách rỗng")
        void searchNoMatchReturnsEmpty() {
            assertTrue(clinicService.search("zzz-khong-ton-tai").isEmpty());
        }
    }

    @Nested
    @DisplayName("BR-SVC-02 -> BR-SVC-06: Tạo dịch vụ")
    class Create {

        @Test
        @DisplayName("TC_JU_29 - Tạo thành công, chuẩn hóa code và trim name/department")
        void createSuccessNormalizesInput() {
            MedicalService created = clinicService.create("  dv-100  ", "  Đo Điện Tâm Đồ  ", 120_000, 10, "  Tim mạch  ");

            assertNotNull(created);
            assertTrue(created.getId() > 0);
            assertEquals("DV-100", created.getCode());
            assertEquals("Đo Điện Tâm Đồ", created.getName());
            assertEquals("Tim mạch", created.getDepartment());
            assertEquals(6, clinicService.findAll().size());
        }

        @Test
        @DisplayName("TC_JU_30 - Mã dịch vụ trùng (khác hoa/thường) ném IllegalArgumentException")
        void createDuplicateCodeThrows() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> clinicService.create("dv-001", "Dịch vụ trùng", 100_000, 10, "Nội khoa"));
            assertTrue(ex.getMessage().contains("Mã dịch vụ đã tồn tại"));
        }

        @ParameterizedTest(name = "TC_JU_31 - code=[{0}] không hợp lệ")
        @NullSource
        @ValueSource(strings = {
                "",
                "   ",
                "AB",                  // 2 ký tự - dưới biên
                "DV 006",              // khoảng trắng
                "DV_006",              // gạch dưới
                "DV-0000000000000"     // 16 ký tự - trên biên
        })
        @DisplayName("TC_JU_31 - Mã dịch vụ sai regex ném IllegalArgumentException")
        void createInvalidCodeThrows(String code) {
            assertThrows(IllegalArgumentException.class,
                    () -> clinicService.create(code, "Dịch vụ", 100_000, 10, "Nội khoa"));
        }

        @ParameterizedTest(name = "TC_JU_32 - name=[{0}] hợp lệ")
        @ValueSource(strings = {"AB", "Aa"})
        @DisplayName("TC_JU_32 - Tên dịch vụ biên dưới 2 ký tự hợp lệ")
        void createNameLowerBoundary(String name) {
            MedicalService created = clinicService.create("DV-101", name, 100_000, 10, "Nội khoa");
            assertEquals(2, created.getName().length());
        }

        @Test
        @DisplayName("TC_JU_33 - Tên dịch vụ 100 ký tự hợp lệ, 101 ký tự ném lỗi")
        void createNameBoundaries() {
            String name100 = "A".repeat(100);
            MedicalService created = clinicService.create("DV-102", name100, 100_000, 10, "Nội khoa");
            assertEquals(100, created.getName().length());

            String name101 = "A".repeat(101);
            assertThrows(IllegalArgumentException.class,
                    () -> clinicService.create("DV-103", name101, 100_000, 10, "Nội khoa"));
        }

        @Test
        @DisplayName("TC_JU_34 - Tên dịch vụ 1 ký tự ném IllegalArgumentException")
        void createNameTooShortThrows() {
            assertThrows(IllegalArgumentException.class,
                    () -> clinicService.create("DV-104", "A", 100_000, 10, "Nội khoa"));
        }

        @Test
        @DisplayName("TC_JU_35 - Phí đúng biên trên 50.000.000 hợp lệ, vượt 1 đồng ném lỗi")
        void createFeeBoundaries() {
            MedicalService created = clinicService.create("DV-105", "Dịch vụ biên phí", 50_000_000, 10, "Nội khoa");
            assertEquals(50_000_000, created.getFee());

            assertThrows(IllegalArgumentException.class,
                    () -> clinicService.create("DV-106", "Dịch vụ vượt phí", 50_000_001, 10, "Nội khoa"));
        }

        @ParameterizedTest(name = "TC_JU_36 - fee={0} không hợp lệ")
        @ValueSource(doubles = {0.0, -1.0, -250_000.0})
        @DisplayName("TC_JU_36 - Phí <= 0 ném IllegalArgumentException")
        void createInvalidFeeThrows(double fee) {
            assertThrows(IllegalArgumentException.class,
                    () -> clinicService.create("DV-107", "Dịch vụ phí âm", fee, 10, "Nội khoa"));
        }

        @Test
        @DisplayName("TC_JU_37 - Định mức biên 0 và 200 hợp lệ")
        void createQuotaBoundariesValid() {
            assertEquals(0, clinicService.create("DV-108", "Hết suất", 100_000, 0, "Nội khoa").getQuota());
            assertEquals(200, clinicService.create("DV-109", "Tối đa", 100_000, 200, "Nội khoa").getQuota());
        }

        @ParameterizedTest(name = "TC_JU_38 - quota={0} không hợp lệ")
        @ValueSource(ints = {-1, 201, 500})
        @DisplayName("TC_JU_38 - Định mức ngoài khoảng 0-200 ném IllegalArgumentException")
        void createInvalidQuotaThrows(int quota) {
            assertThrows(IllegalArgumentException.class,
                    () -> clinicService.create("DV-110", "Sai định mức", 100_000, quota, "Nội khoa"));
        }

        @Test
        @DisplayName("TC_JU_39 - Chuyên khoa biên 2 và 50 ký tự hợp lệ")
        void createDepartmentBoundariesValid() {
            assertEquals("AB", clinicService.create("DV-111", "Dịch vụ", 100_000, 10, "AB").getDepartment());
            String dept50 = "A".repeat(50);
            assertEquals(50, clinicService.create("DV-112", "Dịch vụ", 100_000, 10, dept50).getDepartment().length());
        }

        @ParameterizedTest(name = "TC_JU_40 - department=[{0}] không hợp lệ")
        @NullSource
        @ValueSource(strings = {"", "   ", "A"})
        @DisplayName("TC_JU_40 - Chuyên khoa rỗng/1 ký tự ném IllegalArgumentException")
        void createInvalidDepartmentThrows(String department) {
            assertThrows(IllegalArgumentException.class,
                    () -> clinicService.create("DV-113", "Dịch vụ", 100_000, 10, department));
        }

        @Test
        @DisplayName("TC_JU_41 - Chuyên khoa 51 ký tự ném IllegalArgumentException")
        void createDepartmentTooLongThrows() {
            assertThrows(IllegalArgumentException.class,
                    () -> clinicService.create("DV-114", "Dịch vụ", 100_000, 10, "A".repeat(51)));
        }
    }

    @Nested
    @DisplayName("BR-SVC-07: Cập nhật & Xóa")
    class UpdateAndDelete {

        @Test
        @DisplayName("TC_JU_42 - Cập nhật thành công và giữ nguyên mã của chính dịch vụ")
        void updateSuccessKeepsOwnCode() {
            MedicalService updated = clinicService.update(1, "DV-001", "Khám Nội Tổng Quát (VIP)",
                    350_000, 40, "Nội khoa");

            assertEquals(1, updated.getId());
            assertEquals("DV-001", updated.getCode());
            assertEquals("Khám Nội Tổng Quát (VIP)", updated.getName());
            assertEquals(350_000, updated.getFee());
            assertEquals(40, updated.getQuota());
            assertEquals(5, clinicService.findAll().size());
        }

        @Test
        @DisplayName("TC_JU_43 - Cập nhật id không tồn tại ném IllegalArgumentException")
        void updateMissingIdThrows() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> clinicService.update(999, "DV-999", "Không tồn tại", 100_000, 10, "Nội khoa"));
            assertTrue(ex.getMessage().contains("Không tìm thấy dịch vụ"));
        }

        @Test
        @DisplayName("TC_JU_44 - Cập nhật sang mã của dịch vụ khác ném IllegalArgumentException")
        void updateDuplicateCodeThrows() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> clinicService.update(1, "DV-002", "Trùng mã", 100_000, 10, "Nội khoa"));
            assertTrue(ex.getMessage().contains("Mã dịch vụ đã tồn tại"));
        }

        @Test
        @DisplayName("TC_JU_45 - Xóa thành công dịch vụ tồn tại")
        void deleteSuccess() {
            clinicService.delete(1);

            assertNull(clinicService.findById(1));
            assertEquals(4, clinicService.findAll().size());
        }

        @Test
        @DisplayName("TC_JU_46 - Xóa id không tồn tại ném IllegalArgumentException")
        void deleteMissingIdThrows() {
            IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                    () -> clinicService.delete(999));
            assertTrue(ex.getMessage().contains("Không tìm thấy dịch vụ để xóa"));
        }
    }
}
