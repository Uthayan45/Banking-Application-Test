package com.banking.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class FundTransferPage extends BasePage {

    @FindBy(id = "amount")
    private WebElement amountField;

    @FindBy(css = "input[value='Transfer']")
    private WebElement transferButton;

    @FindBy(css = "#showResult h1.title")
    private WebElement resultTitle;

    @FindBy(css = "#showResult")
    private WebElement resultPanel;

    @FindBy(css = ".error")
    private WebElement errorMessage;

    @FindBy(css = "h1.title")
    private WebElement pageTitle;

    public FundTransferPage(WebDriver driver) {
        super(driver);
    }

    public FundTransferPage enterAmount(String amount) {
        enterText(amountField, amount, "Amount");
        return this;
    }

    public FundTransferPage clickTransfer() {
        clickElement(transferButton, "Transfer Button");
        return this;
    }

    public FundTransferPage transferAmount(String amount) {
        return enterAmount(amount).clickTransfer();
    }

    public String getSuccessMessage() {
        try {
            if (isElementDisplayed(resultTitle)) {
                return getElementText(resultTitle, "Success Message");
            }
            if (isElementDisplayed(resultPanel)) {
                return resultPanel.getText().trim();
            }
        } catch (Exception e) {
            log.error("Failed to get transfer success message: " + e.getMessage());
        }
        return "";
    }

    public String getErrorMessage() {
        try {
            if (isElementDisplayed(errorMessage)) {
                return getElementText(errorMessage, "Error Message");
            }
        } catch (Exception e) {
            log.error("Failed to get transfer error message: " + e.getMessage());
        }
        return "";
    }

    public boolean isTransferSuccessful() {
        try {
            String successText = getSuccessMessage();
            return successText.contains("Transfer Complete")
                    || successText.contains("transfer has been completed")
                    || successText.contains("Transfer Successful");
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isTransferFailed() {
        try {
            String errorText = getErrorMessage();
            return !errorText.trim().isEmpty();
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isPageLoaded() {
        try {
            return isElementDisplayed(pageTitle)
                    && getElementText(pageTitle, "Page Title").contains("Transfer Funds");
        } catch (Exception e) {
            return false;
        }
    }
}