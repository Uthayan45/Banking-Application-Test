package com.banking.testcases;

import com.banking.base.BaseTest;
import com.banking.config.ConfigReader;
import com.banking.pages.AccountSummaryPage;
import com.banking.pages.LoginPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class AccountSummaryTest extends BaseTest {

    private AccountSummaryPage accountPage;

    @BeforeMethod(alwaysRun = true)
    public void setup() {
        log.info("Setting up AccountSummaryTest");

        driver.get(ConfigReader.getProperty("app.url"));
        LoginPage loginPage = new LoginPage(driver);
        accountPage = loginPage.validLogin();

        if (accountPage == null || !accountPage.isDashboardLoaded()) {
            throw new SkipException("Login failed. Skipping AccountSummaryTest.");
        }
    }

    @Test(priority = 1, description = "Verify account balance is displayed")
    public void testAccountBalanceDisplayed() {
        log.info("Testing account balance display");

        String balance = accountPage.getAccountBalance();
        Assert.assertNotNull(balance, "Account balance should not be null");
        Assert.assertFalse(balance.trim().isEmpty(), "Account balance should not be empty");
        Assert.assertTrue(balance.contains("$") || balance.matches(".*\\d+.*"),
                "Balance should contain currency symbol or digits");

        log.info("Account balance: " + balance);
    }

    @Test(priority = 2, description = "Verify account number is visible")
    public void testAccountNumberVisibility() {
        log.info("Testing account number visibility");

        String accountNumber = accountPage.getAccountNumber();
        Assert.assertNotNull(accountNumber, "Account number should not be null");
        Assert.assertFalse(accountNumber.trim().isEmpty(), "Account number should not be empty");
        Assert.assertTrue(accountNumber.length() >= 4, "Account number should have at least 4 characters");

        log.info("Account number: " + accountNumber);
    }

    @Test(priority = 3, description = "Verify dashboard loads correctly after login")
    public void testDashboardLoadsCorrectly() {
        log.info("Testing dashboard load");

        Assert.assertTrue(accountPage.isDashboardLoaded(), "Dashboard should load completely");
        Assert.assertTrue(accountPage.getAccountCount() > 0, "Should have at least one account");

        log.info("Number of accounts: " + accountPage.getAccountCount());
    }

    @Test(priority = 4, description = "Verify navigation to Fund Transfer page")
    public void testNavigateToFundTransfer() {
        log.info("Testing navigation to Fund Transfer");

        Assert.assertNotNull(accountPage.goToFundTransfer(), "Fund Transfer page should load");
        log.info("Successfully navigated to Fund Transfer page");
    }

    @Test(priority = 5, description = "Verify navigation to Transaction History page")
    public void testNavigateToTransactionHistory() {
        log.info("Testing navigation to Transaction History");

        Assert.assertNotNull(accountPage.goToTransactionHistory(), "Transaction History page should load");
        log.info("Successfully navigated to Transaction History page");
    }
}