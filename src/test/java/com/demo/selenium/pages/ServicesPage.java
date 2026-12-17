package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

import java.util.List;
import java.util.stream.Collectors;

/** Page Object cho /services (services.jsp) - CRUD + tìm kiếm dịch vụ khám. */
public class ServicesPage extends BasePage {

    public static final String PATH = "/services";

    public ServicesPage(WebDriver driver) {
        super(driver);
    }

    public ServicesPage open() {
        open(PATH);
        return this;
    }

    public boolean isLoaded() {
        return isVisible("service-table");
    }

    public String welcomeText() {
        return textOrEmpty("welcome-user");
    }

    public void fillForm(String code, String name, String fee, String quota, String department) {
        type("code", code);
        type("name", name);
        type("fee", fee);
        type("quota", quota);
        type("department", department);
    }

    public void save() {
        click("btn-save");
    }

    public void createService(String code, String name, String fee, String quota, String department) {
        fillForm(code, name, fee, quota, department);
        save();
    }

    public void search(String keyword) {
        type("search-input", keyword);
        click("btn-search");
    }

    public String successMessage() {
        return textOrEmpty("success-msg");
    }

    public String errorMessage() {
        return textOrEmpty("error-msg");
    }

    public int rowCount() {
        return driver.findElements(By.cssSelector("#service-table tbody tr")).size();
    }

    public List<String> serviceCodes() {
        return driver.findElements(By.cssSelector("#service-table tbody tr"))
                .stream()
                .map(row -> row.findElement(By.cssSelector("td:nth-child(2)")).getText().trim())
                .collect(Collectors.toList());
    }

    private WebElement rowByCode(String code) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("#service-table tbody tr[data-service-code='" + code + "']")));
    }

    public boolean hasRowWithCode(String code) {
        return !driver.findElements(By.cssSelector(
                "#service-table tbody tr[data-service-code='" + code + "']")).isEmpty();
    }

    public String rowName(String code) {
        return rowByCode(code).findElement(By.cssSelector("td:nth-child(3)")).getText().trim();
    }

    public String rowId(String code) {
        return rowByCode(code).findElement(By.cssSelector("td:nth-child(1)")).getText().trim();
    }

    public void clickEdit(String code) {
        WebElement row = rowByCode(code);
        row.findElement(By.cssSelector("button.btn-edit")).click();
        waitForAttributeValue("service-id", rowId(code));
    }

    public void clickDelete(String code) {
        WebElement row = rowByCode(code);
        row.findElement(By.cssSelector("button.btn-danger")).click();
    }

    public void waitForRowWithCode(String code) {
        wait.until(ExpectedConditions.presenceOfElementLocated(
                By.cssSelector("#service-table tbody tr[data-service-code='" + code + "']")));
    }

    public void waitForRowRemoved(String code) {
        wait.until(ExpectedConditions.numberOfElementsToBe(
                By.cssSelector("#service-table tbody tr[data-service-code='" + code + "']"), 0));
    }
}
