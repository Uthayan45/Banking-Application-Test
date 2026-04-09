package com.banking.pages;

import com.banking.utils.LoggerUtils;
import com.banking.utils.WaitUtils;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.Select;

public class BasePage {

    protected WebDriver driver;
    protected WaitUtils waitUtils;
    protected LoggerUtils log;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.waitUtils = new WaitUtils(driver);
        this.log = LoggerUtils.getInstance();
        PageFactory.initElements(driver, this);
    }

    protected void enterText(WebElement element, String text, String fieldName) {
        try {
            waitUtils.waitForElementToBeClickable(element);
            element.clear();
            if (text != null && !text.isEmpty()) {
                element.sendKeys(text);
            }
            log.info("Entered text in " + fieldName + ": " + text);
        } catch (StaleElementReferenceException e) {
            log.warn("Stale element while entering text in " + fieldName + ". Retrying...");
            waitUtils.waitForElementToBeClickable(element);
            element.clear();
            if (text != null && !text.isEmpty()) {
                element.sendKeys(text);
            }
        } catch (Exception e) {
            log.error("Failed to enter text in " + fieldName + ": " + e.getMessage());
            throw new RuntimeException("Element not interactable: " + fieldName, e);
        }
    }

    protected void clickElement(WebElement element, String elementName) {
        try {
            waitUtils.waitForElementToBeClickable(element);
            element.click();
            log.info("Clicked on: " + elementName);
        } catch (Exception e) {
            try {
                ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
                log.info("Clicked on using JS: " + elementName);
            } catch (Exception ex) {
                log.error("Failed to click on: " + elementName + " - " + ex.getMessage());
                throw new RuntimeException("Element not clickable: " + elementName, ex);
            }
        }
    }

    protected String getElementText(WebElement element, String elementName) {
        try {
            waitUtils.waitForVisibility(element);
            String text = element.getText();
            log.info("Retrieved text from " + elementName + ": " + text);
            return text;
        } catch (Exception e) {
            log.error("Failed to get text from " + elementName + ": " + e.getMessage());
            return "";
        }
    }

    protected void selectFromDropdown(WebElement element, String value, String dropdownName) {
        try {
            waitUtils.waitForVisibility(element);
            Select select = new Select(element);
            select.selectByVisibleText(value);
            log.info("Selected " + value + " from " + dropdownName);
        } catch (Exception e) {
            log.error("Failed to select " + value + " from " + dropdownName + ": " + e.getMessage());
            throw new RuntimeException("Dropdown selection failed: " + dropdownName, e);
        }
    }

    protected boolean isElementDisplayed(WebElement element) {
        try {
            waitUtils.waitForVisibility(element);
            return element.isDisplayed();
        } catch (Exception e) {
            return false;
        }
    }

    protected boolean isElementEnabled(WebElement element) {
        try {
            waitUtils.waitForVisibility(element);
            return element.isEnabled();
        } catch (Exception e) {
            return false;
        }
    }
}