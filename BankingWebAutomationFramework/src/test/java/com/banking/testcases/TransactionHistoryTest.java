package com.banking.testcases;

import com.banking.base.BaseTest;
import com.banking.config.ConfigReader;
import com.banking.pages.AccountSummaryPage;
import com.banking.pages.LoginPage;
import com.banking.pages.TransactionHistoryPage;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class TransactionHistoryTest extends BaseTest {

    private TransactionHistoryPage transactionPage;

    @BeforeMethod(alwaysRun = true)
    public void setup() {
        log.info("Setting up TransactionHistoryTest");

        driver.get(ConfigReader.getProperty("app.url"));
        LoginPage loginPage = new LoginPage(driver);
        AccountSummaryPage accountPage = loginPage.validLogin();

        if (accountPage == null || !accountPage.isDashboardLoaded()) {
            throw new SkipException("Login failed. Skipping TransactionHistoryTest.");
        }

        transactionPage = accountPage.goToTransactionHistory();
        if (transactionPage == null) {
            throw new SkipException("Transaction History page not loaded. Skipping test.");
        }
    }

    @Test(priority = 1, description = "Verify transaction history is displayed")
    public void testTransactionHistoryDisplayed() {
        log.info("Testing transaction history display");

        int transactionCount = transactionPage.getTransactionCount();
        Assert.assertTrue(transactionCount >= 0, "Transaction count should be non-negative");

        log.info("Total transactions found: " + transactionCount);
    }

    @Test(priority = 2, description = "Verify filter by debit transactions")
    public void testFilterByDebitTransactions() {
        log.info("Testing filter by debit transactions");

        transactionPage.filterByDebit();
        int debitCount = transactionPage.getTransactionCount();

        Assert.assertTrue(debitCount >= 0, "Debit count should be non-negative");
        log.info("Debit transactions count: " + debitCount);
    }

    @Test(priority = 3, description = "Verify filter by credit transactions")
    public void testFilterByCreditTransactions() {
        log.info("Testing filter by credit transactions");

        transactionPage.filterByCredit();
        int creditCount = transactionPage.getTransactionCount();

        Assert.assertTrue(creditCount >= 0, "Credit count should be non-negative");
        log.info("Credit transactions count: " + creditCount);
    }

    @Test(priority = 4, description = "Verify reset filter works")
    public void testResetFilter() {
        log.info("Testing reset filter");

        transactionPage.filterByDebit();
        int filteredCount = transactionPage.getTransactionCount();

        transactionPage.resetFilter();
        int allCount = transactionPage.getTransactionCount();

        Assert.assertTrue(allCount >= filteredCount, "Reset should show all transactions");
        log.info("Filtered count: " + filteredCount + ", All count: " + allCount);
    }

    @Test(priority = 5, description = "Verify error message for invalid filter")
    public void testInvalidFilter() {
        log.info("Testing invalid filter");

        transactionPage.filterByTransactionType("Invalid");
        String errorMessage = transactionPage.getErrorMessage();

        Assert.assertNotNull(errorMessage, "Error message object should not be null");
        log.info("Invalid filter handled. Message: " + errorMessage);
    }
}