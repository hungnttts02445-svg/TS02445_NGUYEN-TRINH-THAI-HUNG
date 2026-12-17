package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ServicesPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_01 - Luồng đăng nhập thành công trên trình duyệt. */
@Tag("selenium")
@DisplayName("TC_SE_01 - Đăng nhập thành công")
class TC_SE_01_LoginSuccessTest extends SeleniumBase {

    @Test
    @DisplayName("Đăng nhập admin/Admin123 chuyển hướng /services và hiển thị tên người dùng")
    void loginSuccess() {
        LoginPage loginPage = new LoginPage(driver).open();
        assertTrue(loginPage.isLoaded(), "Trang đăng nhập phải hiển thị form #login-form");

        loginPage.login("admin", "Admin123");

        ServicesPage servicesPage = new ServicesPage(driver);
        servicesPage.waitForUrlContains("/services");
        assertTrue(servicesPage.isLoaded(), "Phải chuyển tới trang quản lý dịch vụ (/services)");
        assertTrue(servicesPage.welcomeText().contains("admin"),
                "Khu vực #welcome-user phải hiển thị username admin");
    }
}
