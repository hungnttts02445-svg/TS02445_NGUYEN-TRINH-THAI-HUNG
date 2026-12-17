package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * TC_SE_07 - Sửa dịch vụ trên giao diện.
 * Đặc tả BR-SVC-07 yêu cầu nút Sửa phải nạp đúng id và nút Lưu phải cập nhật đúng bản ghi.
 * Test này phát hiện Bug #3: services.jsp đặt name="serviceId" trong khi servlet đọc "id",
 * nên thao tác Lưu tạo mới thay vì cập nhật -> FAIL (đúng với bug đã gieo).
 */
@Tag("selenium")
@Tag("known-bug")
@DisplayName("TC_SE_07 - Cập nhật dịch vụ khám")
class TC_SE_07_ServiceUpdateTest extends SeleniumBase {

    @Test
    @DisplayName("Sửa tên dịch vụ DV-001 và Lưu phải cập nhật đúng bản ghi (phát hiện Bug #3)")
    void updateServiceSuccess() {
        new LoginPage(driver).open().login("admin", "Admin123");
        ServicesPage servicesPage = new ServicesPage(driver);
        servicesPage.waitForUrlContains("/services");

        String updatedName = "Khám Nội Tổng Quát (Selenium)";
        servicesPage.clickEdit("DV-001");
        servicesPage.type("name", updatedName);
        servicesPage.save();

        new WebDriverWait(driver, Duration.ofSeconds(10)).until(d ->
                !servicesPage.successMessage().isEmpty() || !servicesPage.errorMessage().isEmpty());

        assertTrue(servicesPage.successMessage().contains("Cập nhật dịch vụ thành công"),
                "Phải hiển thị thông báo cập nhật thành công. Thực tế: success='" 
                        + servicesPage.successMessage() + "', error='" + servicesPage.errorMessage() + "'");
        assertTrue(servicesPage.rowName("DV-001").contains("Selenium"),
                "Tên dịch vụ DV-001 phải được cập nhật trên bảng");
    }
}
