package com.demo.selenium.tests;

import com.demo.selenium.pages.LoginPage;
import com.demo.selenium.pages.ShowsPage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Selenium E2E Test cho CRUD & Tìm kiếm Suất chiếu (/shows) — 4 Test Cases.
 */
public class ShowsSeleniumTest extends SeleniumTestBase {

    private ShowsPage loginAsAdmin() {
        LoginPage loginPage = new LoginPage(driver);
        loginPage.open(BASE_URL);
        loginPage.login("admin", "Admin123");
        return new ShowsPage(driver);
    }

    private String uniqueShowCode() {
        long tail = System.currentTimeMillis() % 1_000_000L;
        return String.format("MV-%06d", tail);
    }

    @Test
    @DisplayName("TC_SE_05: Thêm mới suất chiếu thành công với mã động")
    void testCreateShowUI() {
        ShowsPage showsPage = loginAsAdmin();
        String code = uniqueShowCode();

        showsPage.saveShow(code, "Inside Out 2", "110000", "80", "Animation");
        String msg = showsPage.getSuccessMessage();
        captureScreenshot("TC_SE_05_create_show");
        assertTrue(msg.contains("Thêm suất chiếu mới thành công"));
        assertTrue(showsPage.hasShowCode(code));
        currentTest.pass("Thêm mới suất chiếu thành công: " + code);
    }

    @Test
    @DisplayName("TC_SE_06: Cập nhật suất chiếu vừa tạo thành công (BR-SHOW-07)")
    void testUpdateShowUI() {
        ShowsPage showsPage = loginAsAdmin();
        String code = uniqueShowCode();

        showsPage.saveShow(code, "Before Update", "95000", "60", "Action");
        assertTrue(showsPage.hasShowCode(code));

        showsPage.clickEditByCode(code);
        showsPage.saveShow(code, "After Update", "135000", "45", "Sci-Fi");
        String msg = showsPage.getSuccessMessage();
        captureScreenshot("TC_SE_06_update_show");
        assertTrue(msg.contains("Cập nhật suất chiếu thành công"));
        assertTrue(showsPage.getRowTextByCode(code).contains("After Update"));
        currentTest.pass("Cập nhật suất chiếu thành công: " + code);
    }

    @Test
    @DisplayName("TC_SE_07: Xóa suất chiếu vừa tạo thành công")
    void testDeleteShowUI() {
        ShowsPage showsPage = loginAsAdmin();
        String code = uniqueShowCode();

        showsPage.saveShow(code, "Temp To Delete", "90000", "20", "Drama");
        assertTrue(showsPage.hasShowCode(code));

        showsPage.clickDeleteByCode(code);
        String msg = showsPage.getSuccessMessage();
        captureScreenshot("TC_SE_07_delete_show");
        assertTrue(msg.contains("Đã xóa suất chiếu thành công"));
        assertFalse(showsPage.hasShowCode(code));
        currentTest.pass("Xóa suất chiếu thành công: " + code);
    }

    @Test
    @DisplayName("TC_SE_08: Tìm kiếm suất chiếu theo mã MV-001 trên giao diện (BR-SHOW-08 — Phát hiện Bug #3)")
    void testSearchShowUI() {
        ShowsPage showsPage = loginAsAdmin();
        showsPage.search("MV-001");
        int count = showsPage.getRowCount();
        captureScreenshot("TC_SE_08_search_bug");

        try {
            assertEquals(1, count,
                    "BR-SHOW-08: Tìm kiếm 'MV-001' chỉ được trả về 1 suất chiếu (Bug #3: shows.jsp dùng name='q' thay vì 'keyword')");
            currentTest.pass("Tìm kiếm lọc đúng 1 dòng MV-001");
        } catch (AssertionError e) {
            currentTest.fail(e);
            throw e;
        }
    }
}
