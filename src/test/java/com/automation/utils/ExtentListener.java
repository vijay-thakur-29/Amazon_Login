package com.automation.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.testng.*;

public class ExtentListener implements ITestListener {
    private static ExtentReports extent = ExtentReportManager.getInstance();
    private static ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    public void onTestStart(ITestResult result) {
        // Ab description bhi dikhega, sirf method name nahi
        String testName = result.getMethod().getDescription();
        if (testName == null || testName.isEmpty()) {
            testName = result.getMethod().getMethodName();
        }
        ExtentTest t = extent.createTest(testName);
        test.set(t);
        t.log(Status.INFO, "Test Started: " + testName);
    }

    // ===== YE 3 METHOD SABSE IMPORTANT HAI - INSE HI STEPS LIKHENGE =====

    public static void logStep(String msg) {
        if (test.get() != null) {
            test.get().log(Status.INFO, "STEP: " + msg);
        }
        System.out.println("STEP: " + msg);
    }

    public static void logPass(String msg) {
        if (test.get() != null) {
            test.get().log(Status.PASS, "✓ " + msg);
        }
        System.out.println("PASS: " + msg);
    }

    public static void logFail(String msg) {
        if (test.get() != null) {
            test.get().log(Status.FAIL, "✗ " + msg);
        }
        System.out.println("FAIL: " + msg);
    }

    public static ExtentTest getTest() {
        return test.get();
    }

    public void onTestSuccess(ITestResult result) {
        test.get().log(Status.PASS, "Test Passed");
    }

    public void onTestFailure(ITestResult result) {
        test.get().log(Status.FAIL, "Test Failed: " + result.getThrowable());
    }

    public void onTestSkipped(ITestResult result) {
        test.get().log(Status.SKIP, "Test Skipped: " + result.getThrowable());
    }

    public void onFinish(ITestContext context) {
    extent.flush();
    EmailSender.sendReportToManager();
}
}