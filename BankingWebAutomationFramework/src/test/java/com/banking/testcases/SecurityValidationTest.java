package com.banking.testcases;

import com.banking.base.BaseTest;
import com.banking.config.ConfigReader;
import com.banking.pages.AccountSummaryPage;
import com.banking.pages.FundTransferPage;
import com.banking.pages.LoginPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class SecurityValidationTest extends BaseTest {

    @BeforeMethod(alwaysRun = true)
    public void resetToLoginPage() {
        driver.get(ConfigReader.getProperty("app.url"));
    }

    @Test(priority = 1, description = "Verify SQL Injection prevention in login")
    public void testSQLInjectionPrevention() {
        log.info("Testing SQL Injection prevention");

        LoginPage loginPage = new LoginPage(driver);
        String sqlInjectionUsername = "' OR '1'='1";

        loginPage.login(sqlInjectionUsername, "anything");

        Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                "SQL Injection should not bypass login");
        Assert.assertFalse(loginPage.isLoginSuccessful(),
                "Login should fail for SQL injection attempt");

        log.info("SQL Injection test completed");
    }

    @Test(priority = 2, description = "Verify XSS prevention in amount field")
    public void testXSSPrevention() {
        log.info("Testing XSS prevention");

        LoginPage loginPage = new LoginPage(driver);
        AccountSummaryPage accountPage = loginPage.validLogin();
        if (accountPage == null || !accountPage.isDashboardLoaded()) {
            throw new SkipException("Login failed. Skipping XSS prevention test.");
        }

        FundTransferPage fundTransferPage = accountPage.goToFundTransfer();
        String xssScript = "<script>alert('XSS')</script>";

        fundTransferPage.transferAmount(xssScript);

        Assert.assertTrue(fundTransferPage.isTransferFailed(),
                "XSS script should be rejected");

        log.info("XSS prevention test completed");
    }

    @Test(priority = 3, description = "Verify amount field validation for special characters")
    public void testAmountFieldValidation() {
        log.info("Testing amount field validation");

        LoginPage loginPage = new LoginPage(driver);
        AccountSummaryPage accountPage = loginPage.validLogin();
        if (accountPage == null || !accountPage.isDashboardLoaded()) {
            throw new SkipException("Login failed. Skipping amount field validation test.");
        }

        FundTransferPage fundTransferPage = accountPage.goToFundTransfer();
        String[] invalidInputs = {"abc", "@#$", "10.10.10", "10 20", "1e10"};

        for (String invalidInput : invalidInputs) {
            driver.get(ConfigReader.getProperty("app.url"));
            loginPage = new LoginPage(driver);
            accountPage = loginPage.validLogin();

            if (accountPage == null || !accountPage.isDashboardLoaded()) {
                throw new SkipException("Login failed during loop. Skipping remaining validation tests.");
            }

            fundTransferPage = accountPage.goToFundTransfer();
            fundTransferPage.transferAmount(invalidInput);

            Assert.assertTrue(fundTransferPage.isTransferFailed(),
                    "Should fail for invalid input: " + invalidInput);
        }

        log.info("Amount field validation completed");
    }

    @Test(priority = 4, description = "Verify error messages are displayed correctly")
    public void testErrorMessageDisplay() {
        log.info("Testing error message display");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.login("", "");

        String errorMsg = loginPage.getErrorMessage();
        Assert.assertNotNull(errorMsg, "Error message should be displayed");
        Assert.assertFalse(errorMsg.trim().isEmpty(), "Error message should not be empty");

        log.info("Error message: " + errorMsg);
    }

    @Test(priority = 5, description = "Verify no sensitive data in URL")
    public void testNoSensitiveDataInURL() {
        log.info("Testing no sensitive data in URL");

        LoginPage loginPage = new LoginPage(driver);
        loginPage.validLogin();

        String currentUrl = driver.getCurrentUrl();
        Assert.assertFalse(currentUrl.toLowerCase().contains("password"),
                "Password should not appear in URL");

        log.info("Sensitive data not exposed in URL");
    }

    @Test(priority = 6, description = "Verify multiple invalid login attempts")
    public void testMultipleInvalidAttempts() {
        log.info("Testing multiple invalid login attempts");

        for (int i = 0; i < 3; i++) {
            driver.get(ConfigReader.getProperty("app.url"));
            LoginPage loginPage = new LoginPage(driver);

            loginPage.login("wrong" + i, "wrongpass");
            Assert.assertTrue(loginPage.isLoginPageDisplayed(),
                    "Login page should be displayed after attempt " + (i + 1));
        }

        log.info("Multiple invalid attempts test completed");
    }
}