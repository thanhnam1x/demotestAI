package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.RegisterPage;
import com.demo.selenium.pages.ShowsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Selenium E2E Test cho luồng Đăng ký (/register) và Đăng nhập (/login) — 4 Test Cases.
 */
public class AuthSeleniumTest extends SeleniumTestBase {

    @Test
    @DisplayName("TC_SE_01: Đăng ký tài khoản mới thành công trên /register")
    void testRegisterSuccessUI() {
        String suffix = String.valueOf(System.currentTimeMillis() % 1_000_000L);
        String username = "usr_" + suffix;
        String email = username + "@cinema.vn";

        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register(username, email, "Pass123", "Pass123");

        LoginPage loginPage = new LoginPage(driver);
        String msg = loginPage.getSuccessMessage();
        captureScreenshot("TC_SE_01_register_success");
        assertTrue(msg.contains("Đăng ký thành công"), "Phải hiển thị thông báo đăng ký thành công");
        currentTest.pass("Đăng ký thành công tài khoản " + username);
    }

    @Test
    @DisplayName("TC_SE_02: Đăng ký thất bại khi mật khẩu xác nhận không khớp và giữ lại username/email")
    void testRegisterMismatchPasswordUI() {
        RegisterPage registerPage = new RegisterPage(driver);
        registerPage.open(BASE_URL);
        registerPage.register("user_err", "user_err@cinema.vn", "Pass123", "Wrong123");

        String err = registerPage.getErrorMessage();
        captureScreenshot("TC_SE_02_register_mismatch");
        assertTrue(err.contains("Xác nhận mật khẩu không khớp"));
        assertEquals("user_err", registerPage.getUsernameValue());
        assertEquals("user_err@cinema.vn", registerPage.getEmailValue());
        currentTest.pass("Hiển thị đúng lỗi xác nhận mật khẩu không khớp");
    }

    @Test
    @DisplayName("TC_SE_03: Đăng nhập thành công với tài khoản admin/Admin123")
    void testLoginSuccessUI() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");

        ShowsPage showsPage = new ShowsPage(driver);
        String welcome = showsPage.getWelcomeText();
        captureScreenshot("TC_SE_03_login_success");
        assertTrue(driver.getCurrentUrl().contains("/shows"));
        assertTrue(welcome.contains("admin"));
        currentTest.pass("Đăng nhập thành công vào /shows");
    }

    @Test
    @DisplayName("TC_SE_04: Đăng nhập thất bại với tài khoản bị khóa (locked/Locked123)")
    void testLoginLockedAccountUI() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("locked", "Locked123");

        String err = loginPage.getErrorMessage();
        captureScreenshot("TC_SE_04_login_locked");
        assertEquals("Tài khoản đã bị khóa", err);
        currentTest.pass("Chặn đăng nhập tài khoản bị khóa đúng theo BR-AUTH-02");
    }
}
