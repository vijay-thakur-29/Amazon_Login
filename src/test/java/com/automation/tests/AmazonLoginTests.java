package com.automation.tests;

import com.automation.base.BaseTest;
import com.automation.pages.ForgotPasswordPage;
import com.automation.pages.HomePage;
import com.automation.pages.LoginPage;
import com.automation.pages.RegistrationPage;
import com.automation.utils.ConfigReader;
import com.automation.utils.ExtentListener;

import org.openqa.selenium.By;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.Test;

public class AmazonLoginTests extends BaseTest {

    // ---------- Helpers ----------

    private String validEmail() {
        String email = ConfigReader.get("AMAZON_EMAIL");
        if (email == null) {
            throw new SkipException("AMAZON_EMAIL set nahi hai (-DAMAZON_EMAIL=... ya env variable)");
        }
        return email;
    }

    private String validPassword() {
        String password = ConfigReader.get("AMAZON_PASSWORD");
        if (password == null) {
            throw new SkipException("AMAZON_PASSWORD set nahi hai (-DAMAZON_PASSWORD=... ya env variable)");
        }
        return password;
    }

    // ---------- Test Cases ----------

    @Test(priority = 1, description = "TC_01: Login page properly load ho")
    public void tc01_verifyLoginPageLoads() {
        ExtentListener.logStep("STEP 1: Amazon login page khola");
        LoginPage loginPage = openLoginPage();

        ExtentListener.logStep("STEP 2: URL check kar raha hu - URL: " + driver.getCurrentUrl());
        Assert.assertTrue(driver.getCurrentUrl().contains("signin"),
                "URL me 'signin' nahi mila: " + driver.getCurrentUrl());
        ExtentListener.logStep("STEP 3: URL me 'signin' mil gaya");

        ExtentListener.logStep("STEP 4: Page title check kar raha hu - Title: " + driver.getTitle());
        Assert.assertTrue(driver.getTitle().toLowerCase().contains("sign"),
                "Title me 'sign' nahi mila: " + driver.getTitle());
        ExtentListener.logStep("STEP 5: Title me 'sign' mil gaya");

        ExtentListener.logStep("STEP 6: Email/Mobile field visible hai ya nahi check kar raha hu");
        Assert.assertTrue(loginPage.isEmailFieldDisplayed(), "Email/mobile field visible nahi hai");
        ExtentListener.logPass("Login page sahi se load ho gaya - TC_01 PASS");
    }

    @Test(priority = 2, description = "TC_02: Valid email aur password se login")
    public void tc02_loginWithValidCredentials() {
        String email = validEmail();
        String password = validPassword();

        ExtentListener.logStep("STEP 1: Login page khola");
        ExtentListener.logStep("STEP 2: Valid email enter kiya: " + email);
        ExtentListener.logStep("STEP 3: Continue button click kiya");
        ExtentListener.logStep("STEP 4: Password enter kiya");
        ExtentListener.logStep("STEP 5: Sign-In button click kiya");
        openLoginPage()
                .continueWithEmail(email)
                .enterPassword(password)
                .clickSignIn();

        ExtentListener.logStep("STEP 6: Home page par user logged in hai ya nahi check kar raha hu");
        HomePage homePage = new HomePage(driver);
        ExtentListener.logStep("STEP 7: Greeting text mila: " + homePage.getGreetingText());
        Assert.assertTrue(homePage.isUserLoggedIn(),
                "Login fail hua (CAPTCHA/OTP bhi aa sakta hai). Greeting: " + homePage.getGreetingText());
        ExtentListener.logPass("Valid credentials se login ho gaya - TC_02 PASS");
    }

    @Test(priority = 3, description = "TC_03: Email/mobile khali chhodke Continue")
    public void tc03_emptyEmail() {
        ExtentListener.logStep("STEP 1: Login page khola");
        LoginPage loginPage = openLoginPage();

        ExtentListener.logStep("STEP 2: Email/Mobile field ko khali chhoda");
        ExtentListener.logStep("STEP 3: Continue button par click kiya");
        loginPage.clickContinue();

        ExtentListener.logStep("STEP 4: Error message ka wait kar raha hu");
        String error = loginPage.getErrorMessage();
        ExtentListener.logStep("STEP 5: Error message mila: '" + error + "'");

        ExtentListener.logStep("STEP 6: Verify kar raha hu error me 'Enter your mobile number or email' hai ya nahi");
        Assert.assertTrue(error.toLowerCase().contains("enter your mobile number or email")
            || error.toLowerCase().contains("enter your email or mobile")
            || error.toLowerCase().contains("enter your email"),
            "Unexpected error message: " + error);
        ExtentListener.logPass("Khali email par sahi error aaya - TC_03 PASS");
    }

    @Test(priority = 4, description = "TC_04: Unregistered email se Continue")
    public void tc04_unregisteredEmail() {
        String unregistered = "nouser_" + System.currentTimeMillis() + "@example.com";

        ExtentListener.logStep("STEP 1: Login page khola");
        LoginPage loginPage = openLoginPage();

        ExtentListener.logStep("STEP 2: Unregistered email enter kiya: " + unregistered);
        loginPage.continueWithEmail(unregistered);

        ExtentListener.logStep("STEP 3: 2 sec wait kiya, page load hone diya");
        try { Thread.sleep(2000); } catch (Exception e) {}

        String url = driver.getCurrentUrl();
        String pageText = driver.findElement(By.tagName("body")).getText().toLowerCase();
        ExtentListener.logStep("STEP 4: Current URL: " + url);

        boolean isError = pageText.contains("cannot find") || pageText.contains("find an account");
        boolean isCreateAccount = url.contains("register")
            || url.contains("/claim/")
            || pageText.contains("you are new to amazon")
            || pageText.contains("let's create an account")
            || pageText.contains("create your amazon account")
            || pageText.contains("proceed to create an account");
        ExtentListener.logStep("STEP 5: Error aaya? " + isError + " | Create Account page aaya? " + isCreateAccount);

        ExtentListener.logStep("STEP 6: Verify kar raha hu error ya Create Account page aaya ho");
        Assert.assertTrue(isError || isCreateAccount,
            "Na error aaya, na Create Account page aaya. URL: " + url);
        ExtentListener.logStep("STEP 7: Verify kar raha hu password field na dikhe");
        Assert.assertFalse(loginPage.isPasswordFieldDisplayed(),
                "Unregistered email par password step nahi aana chahiye");
        ExtentListener.logPass("Unregistered email par sahi behavior aaya - TC_04 PASS");
    }

    @Test(priority = 5, description = "TC_05: Valid email + galat password")
    public void tc05_wrongPassword() {
        String email = validEmail();

        ExtentListener.logStep("STEP 1: Login page khola");
        LoginPage loginPage = openLoginPage();
        ExtentListener.logStep("STEP 2: Valid email enter kiya: " + email + " aur Continue click kiya");
        ExtentListener.logStep("STEP 3: Galat password enter kiya: WrongPass@12345");
        ExtentListener.logStep("STEP 4: Sign-In button click kiya");
        loginPage.continueWithEmail(email)
                .enterPassword("WrongPass@12345")
                .clickSignIn();

        ExtentListener.logStep("STEP 5: Error message check kar raha hu");
        String error = loginPage.getErrorMessage();
        ExtentListener.logStep("STEP 6: Error mila: '" + error + "'");
        Assert.assertTrue(error.toLowerCase().contains("password is incorrect"),
                "Unexpected error message: " + error);
        ExtentListener.logStep("STEP 7: Verify kar raha hu user logged in na ho");
        Assert.assertFalse(new HomePage(driver).isUserLoggedIn(), "Galat password par login nahi hona chahiye");
        ExtentListener.logPass("Galat password par sahi error aaya - TC_05 PASS");
    }

    @Test(priority = 6, description = "TC_06: Valid email + khali password")
    public void tc06_emptyPassword() {
        String email = validEmail();

        ExtentListener.logStep("STEP 1: Login page khola");
        LoginPage loginPage = openLoginPage();
        ExtentListener.logStep("STEP 2: Valid email enter kiya: " + email + " aur Continue click kiya");
        ExtentListener.logStep("STEP 3: Password field khali chhoda aur Sign-In click kiya");
        loginPage.continueWithEmail(email)
                .clickSignIn();

        ExtentListener.logStep("STEP 4: Error message check kar raha hu");
        String error = loginPage.getErrorMessage();
        ExtentListener.logStep("STEP 5: Error mila: '" + error + "'");
        Assert.assertTrue(error.toLowerCase().contains("enter your password"),
                "Unexpected error message: " + error);
        ExtentListener.logPass("Khali password par sahi error aaya - TC_06 PASS");
    }

    @Test(priority = 7, description = "TC_07: Invalid format ka email")
    public void tc07_invalidEmailFormat() {
        ExtentListener.logStep("STEP 1: Login page khola");
        LoginPage loginPage = openLoginPage();
        ExtentListener.logStep("STEP 2: Invalid format ka email enter kiya: abc@");
        loginPage.continueWithEmail("abc@");

        ExtentListener.logStep("STEP 3: Verify kar raha hu error dikha ya nahi");
        Assert.assertTrue(loginPage.isErrorDisplayed(), "Invalid email par error message nahi aaya");
        ExtentListener.logStep("STEP 4: Verify kar raha hu password field na dikhe / page aage na badhe");
        Assert.assertFalse(loginPage.isPasswordFieldDisplayed(),
                "Invalid email par page aage nahi badhna chahiye");
        ExtentListener.logPass("Invalid email par error aaya - TC_07 PASS");
    }

    @Test(priority = 8, description = "TC_08: Password field masked ho")
    public void tc08_passwordFieldIsMasked() {
        String email = validEmail();

        ExtentListener.logStep("STEP 1: Login page khola");
        LoginPage loginPage = openLoginPage();
        ExtentListener.logStep("STEP 2: Valid email enter kiya: " + email + " aur Continue click kiya");
        loginPage.continueWithEmail(email);

        ExtentListener.logStep("STEP 3: Password field ka type check kar raha hu");
        String type = loginPage.getPasswordFieldType();
        ExtentListener.logStep("STEP 4: Password field type mila: '" + type + "'");
        Assert.assertEquals(type, "password",
                "Password field masked (type=password) nahi hai");
        ExtentListener.logPass("Password field masked hai - TC_08 PASS");
    }

    @Test(priority = 9, description = "TC_09: Forgot password link")
    public void tc09_forgotPasswordLink() {
        String email = validEmail();

        ExtentListener.logStep("STEP 1: Login page khola");
        LoginPage loginPage = openLoginPage();
        ExtentListener.logStep("STEP 2: Valid email enter kiya: " + email + " aur Continue click kiya");
        loginPage.continueWithEmail(email);
        ExtentListener.logStep("STEP 3: Forgot Password link par click kiya");
        ForgotPasswordPage forgotPage = loginPage.clickForgotPassword();

        ExtentListener.logStep("STEP 4: Forgot Password page ka URL: " + forgotPage.getCurrentUrl());
        Assert.assertTrue(forgotPage.isLoaded(),
                "Forgot password page nahi khula. URL: " + forgotPage.getCurrentUrl());
        ExtentListener.logStep("STEP 5: Verification input visible hai ya nahi check kar raha hu");
        Assert.assertTrue(forgotPage.isVerificationInputDisplayed(),
                "Email/mobile verification input visible nahi hai");
        ExtentListener.logPass("Forgot Password page khul gaya - TC_09 PASS");
    }

    @Test(priority = 10, description = "TC_10: Create your Amazon account button")
    public void tc10_createAccountNavigation() {
        ExtentListener.logStep("STEP 1: Login page khola");
        LoginPage loginPage = openLoginPage();
        ExtentListener.logStep("STEP 2: 'Create your Amazon account' button par click kiya");
        RegistrationPage registrationPage = loginPage.clickCreateAccount();

        ExtentListener.logStep("STEP 3: Registration page URL: " + registrationPage.getCurrentUrl());
        Assert.assertTrue(registrationPage.isLoaded(), "Registration page nahi khula. URL: " + registrationPage.getCurrentUrl());
        ExtentListener.logStep("STEP 4: Registration page load ho gaya");

        ExtentListener.logStep("STEP 5: Email/Mobile field dikh raha hai ya nahi check kar raha hu");
        Assert.assertTrue(registrationPage.isEmailOrMobileFieldDisplayed(), "Mobile/Email field missing");
        ExtentListener.logStep("STEP 6: Email/Mobile field mil gaya");

        ExtentListener.logStep("STEP 7: Continue button dikh raha hai ya nahi check kar raha hu");
        Assert.assertTrue(registrationPage.isContinueButtonDisplayed(), "Continue button missing");
        ExtentListener.logPass("Create Account page khul gaya - TC_10 PASS");
    }
}