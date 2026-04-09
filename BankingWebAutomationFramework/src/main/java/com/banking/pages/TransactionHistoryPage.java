package com.banking.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

import java.util.List;

public class TransactionHistoryPage extends BasePage {

    @FindBy(id = "transactionType")
    private WebElement transactionTypeDropdown;

    @FindBy(css = "input[value='Find']")
    private WebElement findButton;

    @FindBy(css = "#transactionTable tbody tr")
    private List<WebElement> transactionRows;

    @FindBy(css = ".error")
    private WebElement errorMessage;

    @FindBy(linkText = "Reset")
    private WebElement resetButton;

    @FindBy(css = "h1.title")
    private WebElement pageTitle;

    public TransactionHistoryPage(WebDriver driver) {
        super(driver);
    }

    public boolean isPageLoaded() {
        try {
            return isElementDisplayed(pageTitle)
                    && getElementText(pageTitle, "Page Title").contains("Find Transactions");
        } catch (Exception e) {
            return false;
        }
    }

    public void filterByTransactionType(String type) {
        try {
            selectFromDropdown(transactionTypeDropdown, type, "Transaction Type");
            clickElement(findButton, "Find Button");
        } catch (Exception e) {
            log.warn("Failed to filter by transaction type '" + type + "': " + e.getMessage());
        }
    }

    public void filterByDebit() {
        filterByTransactionType("Debit");
    }

    public void filterByCredit() {
        filterByTransactionType("Credit");
    }

    public void resetFilter() {
        try {
            clickElement(resetButton, "Reset Button");
        } catch (Exception e) {
            log.warn("Reset button not available: " + e.getMessage());
        }
    }

    public int getTransactionCount() {
        try {
            return transactionRows == null ? 0 : transactionRows.size();
        } catch (Exception e) {
            log.error("Failed to get transaction count: " + e.getMessage());
            return 0;
        }
    }

    public String getErrorMessage() {
        try {
            if (isElementDisplayed(errorMessage)) {
                return getElementText(errorMessage, "Error Message");
            }
        } catch (Exception e) {
            log.error("Failed to get transaction error message: " + e.getMessage());
        }
        return "";
    }

    public boolean hasTransactions() {
        return getTransactionCount() > 0;
    }
}