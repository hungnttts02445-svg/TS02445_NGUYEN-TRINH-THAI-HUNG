package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_03 - Đăng ký tài khoản thành công với dữ liệu động (timestamp) để chạy lại nhiều lần. */
@Tag("selenium")
@DisplayName("TC_SE_03 - Đăng ký thành công")
class TC_SE_03_RegisterSuccessTest extends SeleniumBase {

    @Test
    @DisplayName("Đăng ký username mới -> chuyển hướng /login?registered=true và hiển thị thông báo thành công")
    void registerSuccess() {
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000);
        String username = "qa" + suffix;
        String email = username + "@clinic.vn";

        RegisterPage registerPage = new RegisterPage(driver).open();
        assertTrue(registerPage.isLoaded(), "Trang đăng ký phải hiển thị form #register-form");

        registerPage.register(username, email, "Qa1234", "Qa1234");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.waitForUrlContains("registered=true");
        assertTrue(loginPage.isLoaded(), "Sau đăng ký phải quay về trang đăng nhập");
        assertTrue(loginPage.successMessage().contains("Đăng ký tài khoản thành công"),
                "Phải hiển thị thông báo đăng ký thành công");
    }
}
