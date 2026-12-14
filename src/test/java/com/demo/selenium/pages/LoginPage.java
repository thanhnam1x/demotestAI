package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By txtUsername = By.id("username");
    private final By txtPassword = By.id("password");
    private final By btnLogin = By.id("btn-login");
    private final By errorMsg = By.id("error-msg");
    private final By successMsg = By.id("success-msg");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public void open(String baseUrl) {
        driver.get(baseUrl + "/login");
    }

    public void login(String username, String password) {
        WebElement u = wait.until(ExpectedConditions.visibilityOfElementLocated(txtUsername));
        u.clear();
        u.sendKeys(username);

        WebElement p = wait.until(ExpectedConditions.visibilityOfElementLocated(txtPassword));
        p.clear();
        p.sendKeys(password);

        wait.until(ExpectedConditions.elementToBeClickable(btnLogin)).click();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText().trim();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText().trim();
    }
}
