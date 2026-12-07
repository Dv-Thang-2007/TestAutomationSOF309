package aka.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class AdminDashboardPage extends BasePage {

    private static final By PAGE_TITLE = By.cssSelector("h1.page-title");
    private static final By TEACHERS_NAV = By.cssSelector("a[href='/admin/teachers']");
    private static final By LOGOUT_BUTTON = By.cssSelector("a.btn-logout");

    public AdminDashboardPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public boolean isDisplayed() {
        wait.until(ExpectedConditions.urlContains("/admin/dashboard"));
        return getText(PAGE_TITLE).contains("Bảng Quản Trị Cơ Sở");
    }

    public AdminTeacherListPage goToTeachers() {
        click(TEACHERS_NAV);
        return new AdminTeacherListPage(driver, baseUrl);
    }

    public LoginPage logout() {
        click(LOGOUT_BUTTON);
        return new LoginPage(driver, baseUrl);
    }
}
