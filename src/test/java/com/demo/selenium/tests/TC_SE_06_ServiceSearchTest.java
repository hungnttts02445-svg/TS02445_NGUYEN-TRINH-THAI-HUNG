package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_06 - Tìm kiếm dịch vụ theo mã / tên / chuyên khoa. */
@Tag("selenium")
@DisplayName("TC_SE_06 - Tìm kiếm dịch vụ khám")
class TC_SE_06_ServiceSearchTest extends SeleniumBase {

    @Test
    @DisplayName("Tìm theo mã DV-001 trả về đúng 1 dòng, từ khóa không tồn tại trả về bảng rỗng")
    void searchServiceByCode() {
        new LoginPage(driver).open().login("admin", "Admin123");
        ServicesPage servicesPage = new ServicesPage(driver);
        servicesPage.waitForUrlContains("/services");

        servicesPage.search("DV-001");
        servicesPage.waitForRowWithCode("DV-001");
        assertEquals(1, servicesPage.rowCount(), "Từ khóa DV-001 chỉ trả về 1 dịch vụ");
        assertTrue(servicesPage.serviceCodes().contains("DV-001"));

        servicesPage.search("khong-ton-tai-123");
        new WebDriverWait(driver, Duration.ofSeconds(10))
                .until(ExpectedConditions.numberOfElementsToBe(
                        By.cssSelector("#service-table tbody tr"), 0));
        assertEquals(0, servicesPage.rowCount(), "Từ khóa không tồn tại phải trả về bảng rỗng");
    }
}
