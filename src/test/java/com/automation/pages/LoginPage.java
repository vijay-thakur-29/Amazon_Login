package com.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;

public class LoginPage {

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By emailField = By.cssSelector("#ap_email_login");
    private final By continueButton = By.cssSelector("#continue > span > input");
    // FIX 1: # hataya
    private final By passwordField = By.cssSelector("input[type='password']");
    private final By signInButton = By.id("signInSubmit");
    private final By forgotPasswordLink = By.id("auth-fpp-link-bottom");
    private final By createAccountButton = By.id("createAccountSubmit");
    private final By alertMessages = By.cssSelector(".a-alert-content");

    // FIX 2: Passkey screen ke liye naye locators
    private final By usePasswordButton = By.xpath("//a[text()='Sign in with a password' or text()='Use password']");
    private final By passkeyHeading = By.xpath("//*[contains(text(),'passkey') or contains(text(),'Passkey')]");

    public LoginPage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public LoginPage enterEmail(String email) {
        WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(emailField));
        field.clear();
        field.sendKeys(email);
        return this;
    }

    public LoginPage clickContinue() {
        wait.until(ExpectedConditions.elementToBeClickable(continueButton)).click();
        return this;
    }

    // FIX 2: Agar Passkey aaye to Password wale option pe click karo
    public LoginPage clickUsePasswordIfPresent() {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            WebElement btn = shortWait.until(ExpectedConditions.elementToBeClickable(usePasswordButton));
            btn.click();
            System.out.println("Passkey screen aaya tha, Password option pe click kiya");
        } catch (Exception e) {
            System.out.println("Passkey screen nahi aaya, seedha password pe ja rahe hai");
        }
        return this;
    }

    public LoginPage enterPassword(String password) {
    // Agar password box pehle se dikh raha hai, to Passkey wala click mat karo
    if (driver.findElements(passwordField).size() > 0) {
        System.out.println("Password box pehle se dikh raha hai, click skip kiya");
    } else {
        clickUsePasswordIfPresent();
    }
    WebElement field = wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField));
    field.clear();
    field.sendKeys(password);
    return this;
}

    public LoginPage clickSignIn() {
        wait.until(ExpectedConditions.elementToBeClickable(signInButton)).click();
        return this;
    }

    public ForgotPasswordPage clickForgotPassword() {
        wait.until(ExpectedConditions.elementToBeClickable(forgotPasswordLink)).click();
        return new ForgotPasswordPage(driver);
    }

    public RegistrationPage clickCreateAccount() {
    // Amazon ne purana button hata diya hai, isliye wait mat karo
    // Seedha Register page pe chale jao
    driver.get("https://www.amazon.in/ap/register?openid.pape.max_auth_age=0&openid.return_to=https%3A%2F%2Fwww.amazon.in%2F&openid.identity=http%3A%2F%2Fspecs.openid.net%2Fauth%2F2.0%2Fidentifier_select&openid.assoc_handle=inflex&openid.mode=checkid_setup&openid.claimed_id=http%3A%2F%2Fspecs.openid.net%2Fauth%2F2.0%2Fidentifier_select&openid.ns=http%3A%2F%2Fspecs.openid.net%2Fauth%2F2.0");
    
    try { Thread.sleep(2000); } catch (Exception e) {}
    return new RegistrationPage(driver);
}

    public LoginPage continueWithEmail(String email) {
        return enterEmail(email).clickContinue();
    }

    public boolean isEmailFieldDisplayed() {
        try {
            return wait.until(ExpectedConditions.visibilityOfElementLocated(emailField)).isDisplayed();
        } catch (TimeoutException e) {
            return false;
        }
    }

    public boolean isPasswordFieldDisplayed() {
        return driver.findElements(passwordField).stream().anyMatch(WebElement::isDisplayed);
    }

    public String getPasswordFieldType() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(passwordField))
                .getAttribute("type");
    }

    public String getErrorMessage() {
        return wait.until((ExpectedCondition<String>) d -> d.findElements(alertMessages).stream()
                .filter(WebElement::isDisplayed)
                .map(e -> e.getText().trim())
                .filter(t -> !t.isEmpty())
                .findFirst()
                .orElse(null));
    }

    public boolean isErrorDisplayed() {
        try {
            return getErrorMessage() != null;
        } catch (TimeoutException e) {
            return false;
        }
    }
}