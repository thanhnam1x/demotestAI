package com.demo.testng;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * TestNG Listener xuất báo cáo Extent Report HTML vào target/extent-reports/testng-report.html.
 */
public class TestNGExtentListener implements ITestListener {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        try {
            Files.createDirectories(Paths.get("target/extent-reports"));
        } catch (IOException ignored) {
        }
        ExtentSparkReporter spark = new ExtentSparkReporter("target/extent-reports/testng-report.html");
        spark.config().setDocumentTitle("Cinema Ticket Mini — TestNG Report");
        spark.config().setReportName("SOF309 Servlet TestNG + Mockito");
        extent = new ExtentReports();
        extent.attachReporter(spark);
    }

    @Override
    public void onTestStart(ITestResult result) {
        TEST.set(extent.createTest(result.getTestClass().getRealClass().getSimpleName() + "." + result.getName()));
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        TEST.get().pass("PASSED");
    }

    @Override
    public void onTestFailure(ITestResult result) {
        TEST.get().fail(result.getThrowable());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        TEST.get().skip("SKIPPED");
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
