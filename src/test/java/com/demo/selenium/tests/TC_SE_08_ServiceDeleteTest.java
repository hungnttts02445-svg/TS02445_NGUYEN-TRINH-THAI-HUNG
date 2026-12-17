package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_08 - Xóa dịch vụ khám. */
@Tag("selenium")
@DisplayName("TC_SE_08 - Xóa dịch vụ khám")
class TC_SE_08_ServiceDeleteTest extends SeleniumBase {

    @Test
    @DisplayName("Xóa dịch vụ vừa tạo hiển thị thông báo thành công và dòng biến mất")
    void deleteServiceSuccess() {
        String code = "DV-" + (System.currentTimeMillis() % 1_000_000);

        new LoginPage(driver).open().login("admin", "Admin123");
        ServicesPage servicesPage = new ServicesPage(driver);
        servicesPage.waitForUrlContains("/services");

        servicesPage.createService(code, "Dịch vụ để xóa", "150000", "5", "Nội khoa");
        servicesPage.waitForText("success-msg", "Thêm dịch vụ mới thành công");
        servicesPage.waitForRowWithCode(code);
        assertTrue(servicesPage.hasRowWithCode(code));

        servicesPage.clickDelete(code);

        servicesPage.waitForText("success-msg", "Đã xóa dịch vụ thành công");
        servicesPage.waitForRowRemoved(code);
        assertFalse(servicesPage.hasRowWithCode(code), "Dịch vụ đã xóa không còn trong bảng");
    }
}
