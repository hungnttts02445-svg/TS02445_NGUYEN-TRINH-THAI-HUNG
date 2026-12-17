package com.demo.selenium.pages;

import org.openqa.selenium.WebDriver;

/** Page Object cho /login (login.jsp). */
public class LoginPage extends BasePage {

    public static final String PATH = "/login";

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public LoginPage open() {
        open(PATH);
        return this;
    }

    public boolean isLoaded() {
        return isVisible("login-form");
    }

    public void login(String username, String password) {
        type("username", username);
        type("password", password);
        click("btn-login");
    }

    public void goToRegister() {
        click("link-register");
    }

    public String errorMessage() {
        return textOrEmpty("error-msg");
    }

    public String successMessage() {
        return textOrEmpty("success-msg");
    }
}
