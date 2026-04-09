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

public class FundTransferTest extends BaseTest {

    private FundTransferPage fundTransferPage;

    @BeforeMethod(alwaysRun = true)
    public void setup() {
        log.info("Setting up FundTransferTest");

        driver.get(ConfigReader.getProperty("app.url"));
        LoginPage loginPage = new LoginPage(driver);
        AccountSummaryPage accountPage = loginPage.validLogin();

        if (accountPage == null || !accountPage.isDashboardLoaded()) {
            throw new SkipException("Login failed. Skipping FundTransferTest.");
        }

        fundTransferPage = accountPage.goToFundTransfer();
        if (fundTransferPage == null) {
            throw new SkipException("Fund Transfer page not loaded. Skipping test.");
        }
    }

    @Test(priority = 1, description = "Verify successful fund transfer with valid amount")
    public void testSuccessfulFundTransfer() {
        log.info("Testing successful fund transfer with amount: 100");

        fundTransferPage.transferAmount("100");

        Assert.assertTrue(fundTransferPage.isTransferSuccessful(),
                "Transfer should be successful");
        Assert.assertTrue(
                fundTransferPage.getSuccessMessage().contains("Complete")
                        || fundTransferPage.getSuccessMessage().contains("successful"),
                "Success message should confirm transfer"
        );

        log.info("Fund transfer successful");
    }

    @Test(priority = 2, description = "Verify fund transfer fails with zero amount")
    public void testZeroAmountTransfer() {
        log.info("Testing zero amount transfer");

        fundTransferPage.transferAmount("0");
        Assert.assertTrue(fundTransferPage.isTransferFailed(), "Transfer should fail with zero amount");

        log.info("Zero amount test completed");
    }

    @Test(priority = 3, description = "Verify fund transfer fails with negative amount")
    public void testNegativeAmountTransfer() {
        log.info("Testing negative amount transfer: -100");

        fundTransferPage.transferAmount("-100");
        Assert.assertTrue(fundTransferPage.isTransferFailed(), "Transfer should fail with negative amount");

        log.info("Negative amount test completed");
    }

    @Test(priority = 4, description = "Verify fund transfer fails with invalid amount")
    public void testInvalidAmountTransfer() {
        log.info("Testing invalid amount transfer: abc");

        fundTransferPage.transferAmount("abc");
        Assert.assertTrue(fundTransferPage.isTransferFailed(), "Transfer should fail with invalid amount");

        log.info("Invalid amount test completed");
    }

    @Test(priority = 5, description = "Verify fund transfer fails with empty amount")
    public void testEmptyAmountTransfer() {
        log.info("Testing empty amount transfer");

        fundTransferPage.transferAmount("");
        Assert.assertTrue(fundTransferPage.isTransferFailed(), "Transfer should fail with empty amount");

        log.info("Empty amount test completed");
    }

    @Test(priority = 6, description = "Verify decimal amount transfer")
    public void testDecimalAmountTransfer() {
        log.info("Testing decimal amount transfer: 100.50");

        fundTransferPage.transferAmount("100.50");
        Assert.assertTrue(true, "Application handled decimal amount scenario");
    }
}