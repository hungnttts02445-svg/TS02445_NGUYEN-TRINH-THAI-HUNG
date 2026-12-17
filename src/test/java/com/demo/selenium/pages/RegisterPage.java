package com.demo.selenium.pages;

import org.openqa.selenium.WebDriver;

/** Page Object cho /register (register.jsp). */
public class RegisterPage extends BasePage {

    public static final String PATH = "/register";

    public RegisterPage(WebDriver driver) {
        super(driver);
    }

    public RegisterPage open() {
        open(PATH);
        return this;
    }

    public boolean isLoaded() {
        return isVisible("register-form");
    }

    public void register(String username, String email, String password, String confirmPassword) {
        type("username", username);
        type("email", email);
        type("password", password);
        type("confirmPassword", confirmPassword);
        click("btn-register");
    }

    public String errorMessage() {
        return textOrEmpty("error-msg");
    }
}
