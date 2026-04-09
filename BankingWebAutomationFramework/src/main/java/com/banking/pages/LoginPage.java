package com.banking.pages;

import com.banking.config.ConfigReader;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;

public class LoginPage extends BasePage {

    @FindBy(name = "username")
    private WebElement usernameField;

    @FindBy(name = "password")
    private WebElement passwordField;

    @FindBy(css = "input[value='Log In']")
    private WebElement loginButton;

    @FindBy(css = ".error")
    private WebElement errorMessage;

    @FindBy(linkText = "Log Out")
    private WebElement logoutLink;

    @FindBy(css = "h1.title")
    private WebElement pageTitle;

    private static final String VALID_USERNAME = "john";
    private static final String VALID_PASSWORD = "demo";

    public LoginPage(WebDriver driver) {
        super(driver);
    }

    public AccountSummaryPage login(String username, String password) {
        log.info("Attempting login with username: " + username);

        try {
            // Fresh session for every login attempt
            driver.manage().deleteAllCookies();
            driver.get(ConfigReader.getProperty("app.url"));

            waitUtils.waitForVisibility(usernameField);

            usernameField.clear();
            passwordField.clear();

            enterText(usernameField, username, "Username");
            enterText(passwordField, password, "Password");
            clickElement(loginButton, "Login Button");

            // Small wait for response/navigation
            Thread.sleep(2000);

            if (isErrorDisplayed()) {
                String error = getErrorMessage();
                log.error("Login failed: " + error);
                return null;
            }

            AccountSummaryPage accountSummaryPage = new AccountSummaryPage(driver);

            if (accountSummaryPage.isDashboardLoaded() && isElementDisplayed(logoutLink)) {
                log.info("Login successful");
                return accountSummaryPage;
            }

            log.error("Login failed - dashboard not loaded");
            return null;

        } catch (Exception e) {
            log.error("Exception during login: " + e.getMessage());
            return null;
        }
    }

    public AccountSummaryPage validLogin() {
        return login(VALID_USERNAME, VALID_PASSWORD);
    }

    public AccountSummaryPage invalidLogin() {
        return login("wronguser", "wrongpass");
    }

    public boolean isLoginSuccessful() {
        try {
            AccountSummaryPage accountSummaryPage = new AccountSummaryPage(driver);
            return accountSummaryPage.isDashboardLoaded() && isElementDisplayed(logoutLink);
        } catch (Exception e) {
            return false;
        }
    }

    public boolean isErrorDisplayed() {
        try {
            return isElementDisplayed(errorMessage);
        } catch (Exception e) {
            return false;
        }
    }

    public String getErrorMessage() {
        try {
            if (isElementDisplayed(errorMessage)) {
                return getElementText(errorMessage, "Error Message");
            }
        } catch (Exception e) {
            log.warn("Unable to get error message: " + e.getMessage());
        }
        return "";
    }

    public void logout() {
        try {
            if (isElementDisplayed(logoutLink)) {
                clickElement(logoutLink, "Logout Link");
            }
            driver.manage().deleteAllCookies();
            driver.get(ConfigReader.getProperty("app.url"));
        } catch (Exception e) {
            log.warn("Logout failed: " + e.getMessage());
        }
    }

    public boolean isLoginPageDisplayed() {
        try {
            return isElementDisplayed(usernameField)
                    && isElementDisplayed(passwordField)
                    && isElementDisplayed(loginButton);
        } catch (Exception e) {
            return false;
        }
    }
}