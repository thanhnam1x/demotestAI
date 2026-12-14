package com.demo.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class ShowsPage {
    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By welcomeUser = By.id("welcome-user");
    private final By txtCode = By.id("code");
    private final By txtTitle = By.id("title");
    private final By txtTicketPrice = By.id("ticketPrice");
    private final By txtSeats = By.id("seats");
    private final By txtGenre = By.id("genre");
    private final By btnSave = By.id("btn-save");
    private final By txtSearch = By.id("search-input");
    private final By btnSearch = By.id("btn-search");
    private final By successMsg = By.id("success-msg");
    private final By errorMsg = By.id("error-msg");
    private final By tableRows = By.cssSelector("#show-table tbody tr");

    public ShowsPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
    }

    public String getWelcomeText() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(welcomeUser)).getText().trim();
    }

    public void saveShow(String code, String title, String price, String seats, String genre) {
        type(txtCode, code);
        type(txtTitle, title);
        type(txtTicketPrice, price);
        type(txtSeats, seats);
        type(txtGenre, genre);
        wait.until(ExpectedConditions.elementToBeClickable(btnSave)).click();
    }

    public void clickEditByCode(String code) {
        WebElement row = findRowByCode(code);
        row.findElement(By.cssSelector("button.btn-edit")).click();
    }

    public void clickDeleteByCode(String code) {
        WebElement row = findRowByCode(code);
        row.findElement(By.cssSelector("button.btn-danger")).click();
    }

    public void search(String keyword) {
        type(txtSearch, keyword);
        wait.until(ExpectedConditions.elementToBeClickable(btnSearch)).click();
    }

    public boolean hasShowCode(String code) {
        return !driver.findElements(By.cssSelector("tr[data-show-code='" + code + "']")).isEmpty();
    }

    public String getRowTextByCode(String code) {
        return findRowByCode(code).getText();
    }

    public int getRowCount() {
        wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("show-table")));
        List<WebElement> rows = driver.findElements(tableRows);
        return rows.size();
    }

    public String getSuccessMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(successMsg)).getText().trim();
    }

    public String getErrorMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(errorMsg)).getText().trim();
    }

    private WebElement findRowByCode(String code) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector("tr[data-show-code='" + code + "']")));
    }

    private void type(By locator, String value) {
        WebElement el = wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
        el.clear();
        el.sendKeys(value);
    }
}
