package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.LoginPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_02 - Đăng nhập sai thông tin. */
@Tag("selenium")
@DisplayName("TC_SE_02 - Đăng nhập sai mật khẩu")
class TC_SE_02_LoginWrongCredentialsTest extends SeleniumBase {

    @Test
    @DisplayName("Sai mật khẩu hiển thị lỗi #error-msg và vẫn ở trang đăng nhập")
    void loginWithWrongPassword() {
        LoginPage loginPage = new LoginPage(driver).open();
        loginPage.login("admin", "SaiMatKhau1");

        loginPage.waitForUrlContains("/login");
        assertTrue(loginPage.isLoaded(), "Phải quay lại trang đăng nhập");
        assertEquals("Tên đăng nhập hoặc mật khẩu không đúng", loginPage.errorMessage());
    }
}
