package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_05 - Thêm mới dịch vụ khám với mã động DV-<6 số cuối timestamp>. */
@Tag("selenium")
@DisplayName("TC_SE_05 - Tạo dịch vụ khám")
class TC_SE_05_ServiceCreateTest extends SeleniumBase {

    @Test
    @DisplayName("Tạo dịch vụ hợp lệ hiển thị thông báo thành công và xuất hiện trong bảng")
    void createServiceSuccess() {
        String code = "DV-" + (System.currentTimeMillis() % 1_000_000);
        String name = "Dịch vụ Selenium " + code;

        new LoginPage(driver).open().login("admin", "Admin123");
        ServicesPage servicesPage = new ServicesPage(driver);
        servicesPage.waitForUrlContains("/services");

        servicesPage.createService(code, name, "250000", "15", "Nội khoa");

        servicesPage.waitForText("success-msg", "Thêm dịch vụ mới thành công");
        servicesPage.waitForRowWithCode(code);
        assertTrue(servicesPage.hasRowWithCode(code), "Bảng phải chứa dịch vụ vừa tạo " + code);
        assertEquals(name, servicesPage.rowName(code));

        // Dọn dữ liệu để bộ test có thể chạy lại nhiều lần
        servicesPage.clickDelete(code);
        servicesPage.waitForText("success-msg", "Đã xóa dịch vụ thành công");
    }
}
