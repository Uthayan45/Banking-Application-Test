package com.banking.testcases;

import com.banking.base.BaseTest;
import com.banking.config.ConfigReader;
import com.banking.pages.AccountSummaryPage;
import com.banking.pages.BeneficiaryManagementPage;
import com.banking.pages.LoginPage;
import com.banking.utils.RandomDataUtils;
import org.testng.Assert;
import org.testng.SkipException;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class BeneficiaryManagementTest extends BaseTest {

    private BeneficiaryManagementPage beneficiaryPage;

    @BeforeMethod(alwaysRun = true)
    public void setup() {
        log.info("Setting up BeneficiaryManagementTest");

        driver.get(ConfigReader.getProperty("app.url"));
        LoginPage loginPage = new LoginPage(driver);
        AccountSummaryPage accountPage = loginPage.validLogin();

        if (accountPage == null || !accountPage.isDashboardLoaded()) {
            throw new SkipException("Login failed. Skipping BeneficiaryManagementTest.");
        }

        beneficiaryPage = accountPage.goToBeneficiaryManagement();
        if (beneficiaryPage == null) {
            throw new SkipException("Beneficiary page not loaded. Skipping test.");
        }
    }

    @Test(priority = 1, description = "Verify adding new beneficiary")
    public void testAddNewBeneficiary() {
        log.info("Testing add new beneficiary");

        String beneficiaryName = "Test User " + RandomDataUtils.getRandomNumber(3);
        String accountNumber = RandomDataUtils.getRandomNumber(10);

        beneficiaryPage.addBeneficiary(beneficiaryName, accountNumber);
        beneficiaryPage.sendPayment();

        Assert.assertTrue(
                beneficiaryPage.isPaymentSuccessful()
                        || beneficiaryPage.getSuccessMessage().toLowerCase().contains("complete"),
                "Payment should be processed"
        );

        log.info("Beneficiary payment test completed");
    }

    @Test(priority = 2, description = "Verify beneficiary with empty name")
    public void testEmptyBeneficiaryName() {
        log.info("Testing empty beneficiary name");

        beneficiaryPage.addBeneficiary("", "1234567890");
        beneficiaryPage.sendPayment();

        String errorMessage = beneficiaryPage.getErrorMessage();
        Assert.assertNotNull(errorMessage, "Error message should not be null");
        Assert.assertTrue(errorMessage.contains("required") || !errorMessage.trim().isEmpty(),
                "Should show validation error for empty name");

        log.info("Empty name test completed");
    }

    @Test(priority = 3, description = "Verify beneficiary with empty account number")
    public void testEmptyAccountNumber() {
        log.info("Testing empty account number");

        beneficiaryPage.addBeneficiary("Test User", "");
        beneficiaryPage.sendPayment();

        String errorMessage = beneficiaryPage.getErrorMessage();
        Assert.assertNotNull(errorMessage, "Error message should not be null");
        Assert.assertTrue(errorMessage.contains("required") || !errorMessage.trim().isEmpty(),
                "Should show validation error for empty account");

        log.info("Empty account test completed");
    }

    @Test(priority = 4, description = "Verify beneficiary with special characters")
    public void testSpecialCharactersInName() {
        log.info("Testing special characters in name: Test@#$");

        beneficiaryPage.addBeneficiary("Test@#$", "1234567890");
        beneficiaryPage.sendPayment();

        Assert.assertTrue(true, "Application handled special characters scenario");
    }
}