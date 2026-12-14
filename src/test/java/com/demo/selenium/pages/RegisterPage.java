package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class RegisterPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By txtUsername = By.id("username");
    private final By txtEmail = By.id("email");
    private final By txtPassword = By.id("password");
    private final By txtConfirmPassword = By.id("confirmPassword");
    private final By btnRegister = By.id("btn-register");
    private final By errorMsg = By.id("error-msg");

    public RegisterPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/register");
    }

    public void register(String username, String email, String password, String confirmPassword) {
        type(txtUsername, username);
        type(txtEmail, email);
        type(txtPassword, password);
        type(txtConfirmPassword, confirmPassword);
        wait.until(ExpectedConditions.elementToBeClickable(btnRegister)).click();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText().trim();
    }

    public String getUsernameValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(txtUsername)).getAttribute("value");
    }

    public String getEmailValue() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(txtEmail)).getAttribute("value");
    }

    private void type(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(value);
    }
}
