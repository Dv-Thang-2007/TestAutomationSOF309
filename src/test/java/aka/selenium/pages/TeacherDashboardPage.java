package aka.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class TeacherDashboardPage extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector("h1.page-title");
    private static final By LOGOUT_BUTTON = By.cssSelector("a.btn-logout");

    public TeacherDashboardPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public boolean isDisplayed() {
        wait.until(ExpectedConditions.urlContains("/teacher/dashboard"));
        return getText(PAGE_TITLE).contains("Báo Cáo & Lịch Sử Cá Nhân");
    }

    public LoginPage logout() {
        click(LOGOUT_BUTTON);
        return new LoginPage(driver, baseUrl);
    }
}
