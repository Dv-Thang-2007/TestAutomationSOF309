package aka.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LoginPage extends BasePage {

    private static final By USERNAME_INPUT = By.name("username");
    private static final By PASSWORD_INPUT = By.name("password");
    private static final By REMEMBER_ME_CHECKBOX = By.name("remember-me");
    private static final By SUBMIT_BUTTON = By.cssSelector("button.btn-submit");
    private static final By ERROR_ALERT = By.cssSelector(".alert-box.alert-error");
    private static final By SUCCESS_ALERT = By.cssSelector(".alert-box.alert-success");

    public LoginPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public LoginPage open() {
        navigateTo("/auth/login");
        waitVisible(USERNAME_INPUT);
        return this;
    }

    public void login(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        click(SUBMIT_BUTTON);
    }

    public void loginExpectingError(String username, String password) {
        login(username, password);
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.urlContains("error"));
        waitVisible(ERROR_ALERT);
    }

    public void loginWithRememberMe(String username, String password) {
        type(USERNAME_INPUT, username);
        type(PASSWORD_INPUT, password);
        if (!waitVisible(REMEMBER_ME_CHECKBOX).isSelected()) {
            click(REMEMBER_ME_CHECKBOX);
        }
        click(SUBMIT_BUTTON);
    }

    public String getErrorMessage() {
        return getText(ERROR_ALERT);
    }

    public String getSuccessMessage() {
        return getText(SUCCESS_ALERT);
    }

    public void waitForLogoutRedirect() {
        wait.until(org.openqa.selenium.support.ui.ExpectedConditions.urlContains("logout"));
        waitVisible(SUCCESS_ALERT);
    }

    public boolean isLoginPageDisplayed() {
        return isPresent(USERNAME_INPUT) && isPresent(SUBMIT_BUTTON);
    }
}
