package com.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class ForgotPasswordPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By verificationInput =
            By.cssSelector("#ap_email, #ap_email_login, input[name='email']");

    public ForgotPasswordPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public boolean isLoaded() {
        try {
            return wait.until((ExpectedCondition<Boolean>) d -> {
                String url = d.getCurrentUrl().toLowerCase();
                return url.contains("forgotpassword") || url.contains("/ax/claim");
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isVerificationInputDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(verificationInput))
                    .isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }
}
