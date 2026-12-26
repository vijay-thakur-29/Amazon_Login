package com.automation.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.TimeoutException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedCondition;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

public class HomePage {

    private static final String BASE_URL = "https://www.amazon.in";

    private final WebDriver driver;
    private final WebDriverWait wait;

    private final By accountAndLists = By.id("nav-link-accountList");
    private final By greetingText = By.id("nav-link-accountList-nav-line-1");
    private final By continueShoppingBtn =
            By.cssSelector("button[alt='Continue shopping'], input[alt='Continue shopping']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    public HomePage open() {
        driver.get(BASE_URL);
        // Kabhi kabhi Amazon "Continue shopping" interstitial dikhata hai
        List<WebElement> interstitial = driver.findElements(continueShoppingBtn);
        if (!interstitial.isEmpty() && interstitial.get(0).isDisplayed()) {
            interstitial.get(0).click();
        }
        return this;
    }

    public LoginPage clickAccountAndLists() {
        wait.until(ExpectedConditions.elementToBeClickable(accountAndLists)).click();
        return new LoginPage(driver);
    }

    /** Login ke baad greeting "Hello, <name>" hoti hai; logout state me "Hello, sign in". */
    public boolean isUserLoggedIn() {
        try {
            return wait.until((ExpectedCondition<Boolean>) d -> {
                String text = d.findElement(greetingText).getText().toLowerCase();
                return text.contains("hello") && !text.contains("sign in");
            });
        } catch (TimeoutException e) {
            return false;
        }
    }

    public String getGreetingText() {
        return driver.findElement(greetingText).getText();
    }
}
