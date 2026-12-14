package com.demo.selenium.tests;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.demo.AppServer;
import org.apache.catalina.startup.Tomcat;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInfo;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;

/**
 * Lớp cơ sở cho các Selenium E2E test: tự khởi động Embedded AppServer (nếu chưa có baseUrl ngoài),
 * khởi tạo ChromeDriver (hỗ trợ Headless CI), chụp ảnh màn hình vào screenshots/ và xuất Extent Report.
 */
public abstract class SeleniumTestBase {

    private static final int EMBEDDED_PORT = Integer.parseInt(System.getProperty("test.port", "18080"));
    protected static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:" + EMBEDDED_PORT);
    private static Tomcat embeddedServer;
    protected static ExtentReports extent;
    protected WebDriver driver;
    protected ExtentTest currentTest;

    @BeforeAll
    static void initEnvironment() throws Exception {
        if (embeddedServer == null && System.getProperty("baseUrl") == null) {
            embeddedServer = AppServer.createAndStart(EMBEDDED_PORT);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    if (embeddedServer != null) {
                        embeddedServer.stop();
                        embeddedServer.destroy();
                    }
                } catch (Exception ignored) {
                }
            }));
        }
        if (extent == null) {
            Files.createDirectories(Paths.get("target/extent-reports"));
            Files.createDirectories(Paths.get("screenshots"));
            ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/selenium-report.html");
            spark.config().setDocumentTitle("Cinema Ticket Mini — Selenium E2E Report");
            spark.config().setReportName("SOF309 Selenium WebDriver POM");
            extent = new ExtentReports();
            extent.attachReporter(spark);
        }
    }

    @AfterAll
    static void flushReport() {
        if (extent != null) {
            extent.flush();
        }
    }

    @BeforeEach
    void setUpDriver(TestInfo testInfo) {
        ChromeOptions options = new ChromeOptions();
        boolean headless = Boolean.parseBoolean(System.getenv("CI"))
                || Boolean.parseBoolean(System.getProperty("headless", "false"));
        if (headless) {
            options.addArguments("--headless=new");
            options.addArguments("--no-sandbox");
            options.addArguments("--disable-dev-shm-usage");
            options.addArguments("--window-size=1440,900");
        }
        driver = new ChromeDriver(options);
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(5));
        if (!headless) {
            driver.manage().window().maximize();
        }
        currentTest = extent.createTest(testInfo.getDisplayName());
    }

    @AfterEach
    void tearDownDriver() {
        if (driver != null) {
            driver.quit();
        }
    }

    protected String captureScreenshot(String name) {
        if (!(driver instanceof TakesScreenshot)) {
            return null;
        }
        try {
            File src = ((TakesScreenshot) driver).getScreenshotAs(OutputType.FILE);
            Path dir = Paths.get("screenshots");
            Files.createDirectories(dir);
            String fileName = name + "_" + System.currentTimeMillis() + ".png";
            Path dest = dir.resolve(fileName);
            Files.copy(src.toPath(), dest, StandardCopyOption.REPLACE_EXISTING);
            return dest.toAbsolutePath().toString();
        } catch (IOException e) {
            return null;
        }
    }
}
