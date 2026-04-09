package com.banking.testcases;

import com.banking.base.BaseTest;
import com.banking.config.ConfigReader;
import com.banking.pages.AccountSummaryPage;
import com.banking.pages.LoginPage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class LoginTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void resetToLoginPage() {
        driver.get(ConfigReader.getProperty("app.url"));
    }

    @Test(priority = 1, description = "Verify login fails with invalid credentials")
    public void testInvalidLogin() {
        log.info("Starting testInvalidLogin");

        LoginPage loginPage = new LoginPage(driver);
        AccountSummaryPage accountPage = loginPage.invalidLogin();

        if (accountPage != null) {
            loginPage.logout();
        }

        Assert.assertNull(accountPage, "Login should fail for invalid credentials");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should remain on login page");

        log.info("testInvalidLogin completed");
    }

    @Test(priority = 2, description = "Verify login fails with empty username")
    public void testEmptyUsername() {
        log.info("Starting testEmptyUsername");

        LoginPage loginPage = new LoginPage(driver);
        AccountSummaryPage accountPage = loginPage.login("", "demo");

        Assert.assertNull(accountPage, "Login should fail for empty username");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should remain on login page");

        log.info("testEmptyUsername completed");
    }

    @Test(priority = 3, description = "Verify login fails with empty password")
    public void testEmptyPassword() {
        log.info("Starting testEmptyPassword");

        LoginPage loginPage = new LoginPage(driver);
        AccountSummaryPage accountPage = loginPage.login("john", "");

        Assert.assertNull(accountPage, "Login should fail for empty password");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should remain on login page");

        log.info("testEmptyPassword completed");
    }

    @Test(priority = 4, description = "Verify login fails with both fields empty")
    public void testBothFieldsEmpty() {
        log.info("Starting testBothFieldsEmpty");

        LoginPage loginPage = new LoginPage(driver);
        AccountSummaryPage accountPage = loginPage.login("", "");

        Assert.assertNull(accountPage, "Login should fail for empty credentials");
        Assert.assertTrue(loginPage.isLoginPageDisplayed(), "Should remain on login page");

        log.info("testBothFieldsEmpty completed");
    }

    @Test(priority = 5, description = "Verify error message for invalid login")
    public void testErrorMessageForInvalidLogin() {
        log.info("Starting testErrorMessageForInvalidLogin");

        LoginPage loginPage = new LoginPage(driver);
        AccountSummaryPage accountPage = loginPage.invalidLogin();

        if (accountPage != null) {
            loginPage.logout();
            Assert.fail("Invalid login unexpectedly succeeded");
        }

        String errorMessage = loginPage.getErrorMessage();
        Assert.assertNotNull(errorMessage, "Error message should not be null");
        Assert.assertFalse(errorMessage.trim().isEmpty(), "Error message should be displayed");

        log.info("Error message displayed: " + errorMessage);
        log.info("testErrorMessageForInvalidLogin completed");
    }
}