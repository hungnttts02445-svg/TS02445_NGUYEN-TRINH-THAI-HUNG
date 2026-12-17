package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_09 - Kiểm soát truy cập /services khi chưa đăng nhập (BR-SVC-01). */
@Tag("selenium")
@DisplayName("TC_SE_09 - Chặn truy cập /services khi chưa đăng nhập")
class TC_SE_09_ServiceAccessControlTest extends SeleniumBase {

    @Test
    @DisplayName("Mở trực tiếp /services bị chuyển hướng về /login")
    void anonymousCannotOpenServices() {
        driver.get(com.demo.selenium.base.TestConfig.baseUrl() + "/services");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForUrlContains("/login");
        assertTrue(loginPage.isLoaded(), "Người chưa đăng nhập phải bị đưa về form đăng nhập");
        assertTrue(driver.getCurrentUrl().contains("/login"));
    }
}
