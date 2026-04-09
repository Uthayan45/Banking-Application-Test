package com.banking.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class AccountSummaryPage extends BasePage {

    @FindBy(css = "h1.title")
    private WebElement pageTitle;

    @FindBy(css = "table#accountTable")
    private WebElement accountTable;

    @FindBy(css = "#accountTable tbody tr")
    private List<WebElement> accountRows;

    @FindBy(css = "#accountTable tbody tr td a")
    private List<WebElement> accountNumberLinks;

    @FindBy(css = "#accountTable tbody tr td:nth-child(2)")
    private List<WebElement> accountBalanceCells;

    @FindBy(linkText = "Transfer Funds")
    private WebElement fundTransferLink;

    @FindBy(linkText = "Find Transactions")
    private WebElement findTransactionsLink;

    @FindBy(linkText = "Bill Pay")
    private WebElement billPayLink;

    public AccountSummaryPage(WebDriver driver) {
        super(driver);
    }

    public boolean isDashboardLoaded() {
        try {
            return isElementDisplayed(pageTitle)
                    && getElementText(pageTitle, "Page Title").contains("Accounts Overview")
                    && isElementDisplayed(accountTable);
        } catch (Exception e) {
            return false;
        }
    }

    public String getAccountBalance() {
        try {
            if (accountBalanceCells != null && !accountBalanceCells.isEmpty()) {
                return accountBalanceCells.get(0).getText().trim();
            }
        } catch (Exception e) {
            log.error("Failed to get account balance: " + e.getMessage());
        }
        return "";
    }

    public String getAccountNumber() {
        try {
            if (accountNumberLinks != null && !accountNumberLinks.isEmpty()) {
                return accountNumberLinks.get(0).getText().trim();
            }
        } catch (Exception e) {
            log.error("Failed to get account number: " + e.getMessage());
        }
        return "";
    }

    public FundTransferPage goToFundTransfer() {
        clickElement(fundTransferLink, "Fund Transfer Link");
        FundTransferPage page = new FundTransferPage(driver);
        return page;
    }

    public TransactionHistoryPage goToTransactionHistory() {
        try {
            if (accountNumberLinks != null && !accountNumberLinks.isEmpty()) {
                clickElement(accountNumberLinks.get(0), "First Account Number Link");
            }
            clickElement(findTransactionsLink, "Find Transactions Link");
            return new TransactionHistoryPage(driver);
        } catch (Exception e) {
            log.error("Failed to navigate to Transaction History page: " + e.getMessage());
            return null;
        }
    }

    public BeneficiaryManagementPage goToBeneficiaryManagement() {
        clickElement(billPayLink, "Bill Pay Link");
        return new BeneficiaryManagementPage(driver);
    }

    public int getAccountCount() {
        try {
            return accountRows == null ? 0 : accountRows.size();
        } catch (Exception e) {
            log.error("Failed to get account count: " + e.getMessage());
            return 0;
        }
    }
}