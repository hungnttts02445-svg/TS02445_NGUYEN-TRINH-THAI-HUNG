package com.demo.selenium.tests;

import com.demo.selenium.base.SeleniumBase;
import com.demo.selenium.pages.RegisterPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TC_SE_04 - Đăng ký với xác nhận mật khẩu không khớp. */
@Tag("selenium")
@DisplayName("TC_SE_04 - Đăng ký lỗi xác nhận mật khẩu")
class TC_SE_04_RegisterPasswordMismatchTest extends SeleniumBase {

    @Test
    @DisplayName("Xác nhận mật khẩu sai hiển thị lỗi và không tạo tài khoản")
    void registerWithPasswordMismatch() {
        RegisterPage registerPage = new RegisterPage(driver).open();
        registerPage.register("qamismatch", "qamismatch@clinic.vn", "Qa1234", "Qa12345");

        assertTrue(registerPage.isLoaded(), "Phải giữ nguyên trang đăng ký");
        assertEquals("Xác nhận mật khẩu không khớp", registerPage.errorMessage());
        assertTrue(driver.getCurrentUrl().contains("/register"),
                "URL phải vẫn ở /register khi đăng ký thất bại");
    }
}
