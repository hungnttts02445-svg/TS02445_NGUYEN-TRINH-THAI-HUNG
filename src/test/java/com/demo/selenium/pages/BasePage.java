package com.demo.selenium.pages;

import com.demo.selenium.base.TestConfig;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

/** Page Object cơ sở: chờ tường minh + các thao tác dùng chung. */
public abstract class BasePage {

    protected static final Duration DEFAULT_TIMEOUT = Duration.ofSeconds(15);

    protected final WebDriver driver;
    protected final WebDriverWait wait;

    protected BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, DEFAULT_TIMEOUT);
    }

    public void open(String path) {
        driver.get(TestConfig.baseUrl() + path);
    }

    public String currentUrl() {
        return driver.getCurrentUrl();
    }

    public void waitForUrlContains(String fragment) {
        wait.until(ExpectedConditions.urlContains(fragment));
    }

    protected WebElement visible(String id) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.id(id)));
    }

    protected WebElement presence(String id) {
        return wait.until(ExpectedConditions.presenceOfElementLocated(By.id(id)));
    }

    public boolean exists(String id) {
        return !driver.findElements(By.id(id)).isEmpty();
    }

    public boolean isVisible(String id) {
        try {
            return visible(id).isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    public void type(String id, String value) {
        WebElement element = visible(id);
        element.clear();
        element.sendKeys(value);
    }

    public void click(String id) {
        wait.until(ExpectedConditions.elementToBeClickable(By.id(id))).click();
    }

    public String text(String id) {
        return visible(id).getText().trim();
    }

    public String textOrEmpty(String id) {
        return exists(id) ? text(id) : "";
    }

    public String value(String id) {
        return presence(id).getAttribute("value");
    }

    public void waitForText(String id, String expectedContains) {
        wait.until(d -> {
            WebElement element = d.findElement(By.id(id));
            return element.isDisplayed() && element.getText().contains(expectedContains);
        });
    }

    public void waitForAttributeValue(String id, String expected) {
        wait.until(ExpectedConditions.attributeToBe(By.id(id), "value", expected));
    }
}
