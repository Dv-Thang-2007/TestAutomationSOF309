package aka.selenium.utils;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.testng.ITestContext;
import org.testng.ITestListener;
import org.testng.ITestResult;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

import aka.selenium.tests.BaseSeleniumTest;

public class ExtentReportListener implements ITestListener {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> TEST_THREAD = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        if (extent == null) {
            Path reportDir = Paths.get("target", "extent-report");
            try {
                Files.createDirectories(reportDir);
            } catch (Exception ignored) {
            }
            ExtentSparkReporter spark = new ExtentSparkReporter(reportDir.resolve("ExtentReport.html").toString());
            spark.config().setTheme(Theme.STANDARD);
            spark.config().setDocumentTitle("AKA System - Selenium Automation Test Report");
            spark.config().setReportName("AKA System UI Test Suite (Y4)");

            extent = new ExtentReports();
            extent.attachReporter(spark);
            extent.setSystemInfo("Project", "AKA System - Kindergarten Attendance Manager");
            extent.setSystemInfo("Framework", "Selenium WebDriver 4 + TestNG + Page Object Model");
            extent.setSystemInfo("Base URL", System.getProperty("baseUrl", "http://localhost:8081"));
        }
    }

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        ExtentTest test = extent.createTest(testName, description != null ? description : "");
        for (String group : result.getMethod().getGroups()) {
            test.assignCategory(group);
        }
        TEST_THREAD.set(test);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        TEST_THREAD.get().log(Status.PASS, "Test PASSED: " + result.getMethod().getDescription());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest test = TEST_THREAD.get();
        test.log(Status.FAIL, result.getThrowable());
        Object instance = result.getInstance();
        if (instance instanceof BaseSeleniumTest baseTest) {
            WebDriver driver = baseTest.getDriver();
            if (driver instanceof TakesScreenshot ts) {
                try {
                    File src = ts.getScreenshotAs(OutputType.FILE);
                    Path destDir = Paths.get("target", "extent-report", "screenshots");
                    Files.createDirectories(destDir);
                    Path dest = destDir.resolve(result.getMethod().getMethodName() + ".png");
                    Files.copy(src.toPath(), dest, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
                    test.addScreenCaptureFromPath("screenshots/" + result.getMethod().getMethodName() + ".png");
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        TEST_THREAD.get().log(Status.SKIP, "Test SKIPPED: " + result.getThrowable());
    }

    @Override
    public void onFinish(ITestContext context) {
        if (extent != null) {
            extent.flush();
        }
    }
}
