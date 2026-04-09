package com.banking.pages;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class BeneficiaryManagementPage extends BasePage {

    @FindBy(name = "payee.name")
    private WebElement payeeNameField;

    @FindBy(name = "payee.address.street")
    private WebElement addressField;

    @FindBy(name = "payee.address.city")
    private WebElement cityField;

    @FindBy(name = "payee.address.state")
    private WebElement stateField;

    @FindBy(name = "payee.address.zipCode")
    private WebElement zipCodeField;

    @FindBy(name = "payee.phoneNumber")
    private WebElement phoneField;

    @FindBy(name = "payee.accountNumber")
    private WebElement accountNumberField;

    @FindBy(name = "verifyAccount")
    private WebElement verifyAccountField;

    @FindBy(name = "amount")
    private WebElement amountField;

    @FindBy(css = "input[value='Send Payment']")
    private WebElement sendPaymentButton;

    @FindBy(css = "#rightPanel .title")
    private WebElement pageTitle;

    @FindBy(css = "#rightPanel")
    private WebElement rightPanel;

    @FindBy(css = ".error")
    private WebElement errorMessage;

    @FindBy(css = "#rightPanel p")
    private WebElement resultMessage;

    public BeneficiaryManagementPage(WebDriver driver) {
        super(driver);
    }

    public void addBeneficiary(String name, String accountNumber) {
        enterText(payeeNameField, name, "Payee Name");
        enterText(addressField, "123 Test Street", "Address");
        enterText(cityField, "Test City", "City");
        enterText(stateField, "TS", "State");
        enterText(zipCodeField, "12345", "Zip Code");
        enterText(phoneField, "1234567890", "Phone");
        enterText(accountNumberField, accountNumber, "Account Number");
        enterText(verifyAccountField, accountNumber, "Verify Account");
        enterText(amountField, "10", "Amount");
    }

    public void sendPayment() {
        clickElement(sendPaymentButton, "Send Payment Button");
    }

    public String getSuccessMessage() {
        try {
            if (isPaymentSuccessful()) {
                String title = isElementDisplayed(pageTitle) ? getElementText(pageTitle, "Page Title") : "";
                String message = isElementDisplayed(resultMessage) ? getElementText(resultMessage, "Result Message") : "";
                return (title + " " + message).trim();
            }
        } catch (Exception e) {
            log.error("Failed to get success message: " + e.getMessage());
        }
        return "";
    }

    public String getErrorMessage() {
        try {
            if (isElementDisplayed(errorMessage)) {
                return getElementText(errorMessage, "Error Message");
            }
        } catch (Exception e) {
            log.error("Failed to get error message: " + e.getMessage());
        }
        return "";
    }

    public boolean isPaymentSuccessful() {
        try {
            String titleText = isElementDisplayed(pageTitle) ? getElementText(pageTitle, "Page Title") : "";
            String panelText = isElementDisplayed(rightPanel) ? rightPanel.getText() : "";
            return titleText.contains("Bill Payment Complete") || panelText.contains("Bill Payment Complete");
        } catch (Exception e) {
            return false;
        }
    }
}