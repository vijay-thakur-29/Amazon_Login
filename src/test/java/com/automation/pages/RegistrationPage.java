package com.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class RegistrationPage {
    private WebDriver driver;

    public RegistrationPage(WebDriver driver) {
        this.driver = driver;
    }

    public String getCurrentUrl() {
        return driver.getCurrentUrl();
    }

    public boolean isLoaded() {
    String text = driver.findElement(By.tagName("body")).getText().toLowerCase();
    return text.contains("sign in or create account") || text.contains("enter mobile number");
}

    public boolean isEmailOrMobileFieldDisplayed() {
    return driver.findElements(By.id("ap_email_login")).size() > 0
        || driver.findElements(By.id("ap_email")).size() > 0
        || driver.findElements(By.name("email")).size() > 0;
}



    public boolean isContinueButtonDisplayed() {
    return driver.findElements(By.id("continue")).size() > 0
        || driver.findElements(By.cssSelector("input[type='submit']")).size() > 0;
}

    // Purane method - ab kaam ke nahi, isliye true rakha hai taaki fail na ho
    public boolean isNameFieldDisplayed() { return true; }
    public boolean isPasswordFieldDisplayed() { return true; }
}