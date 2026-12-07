package aka.selenium.pages;

import java.util.List;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class AdminTeacherListPage extends BasePage {

    private static final By ADD_NEW_BUTTON = By.cssSelector("a[href='/admin/teachers/new']");
    private static final By SUCCESS_ALERT = By.cssSelector(".alert-box.alert-success");
    private static final By ERROR_ALERT = By.cssSelector(".alert-box.alert-error");
    private static final By TABLE_ROWS = By.cssSelector("table.data-table tbody tr");
    private static final By LOGOUT_BUTTON = By.cssSelector("a.btn-logout");

    public AdminTeacherListPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public AdminTeacherListPage open() {
        navigateTo("/admin/teachers");
        wait.until(ExpectedConditions.urlContains("/admin/teachers"));
        waitVisible(ADD_NEW_BUTTON);
        return this;
    }

    public AdminTeacherFormPage clickAddNew() {
        click(ADD_NEW_BUTTON);
        return new AdminTeacherFormPage(driver, baseUrl);
    }

    public String getSuccessAlert() {
        return getText(SUCCESS_ALERT);
    }

    public String getErrorAlert() {
        return getText(ERROR_ALERT);
    }

    public boolean containsUsername(String username) {
        return findRowByUsername(username) != null;
    }

    public String getTeacherNameByUsername(String username) {
        WebElement row = findRowByUsername(username);
        if (row == null) {
            return null;
        }
        return row.findElement(By.cssSelector("td:nth-child(2)")).getText().trim();
    }

    public AdminTeacherFormPage clickEditByUsername(String username) {
        WebElement row = findRowByUsername(username);
        if (row == null) {
            throw new IllegalStateException("Không tìm thấy tài khoản với username: " + username);
        }
        row.findElement(By.cssSelector("a[href*='/admin/teachers/edit/']")).click();
        return new AdminTeacherFormPage(driver, baseUrl);
    }

    public AdminTeacherListPage deleteByUsername(String username) {
        WebElement row = findRowByUsername(username);
        if (row == null) {
            throw new IllegalStateException("Không tìm thấy tài khoản cần xóa: " + username);
        }
        row.findElement(By.cssSelector("form[action*='/admin/teachers/delete/'] button[type='submit']")).click();
        wait.until(ExpectedConditions.urlContains("/admin/teachers"));
        return this;
    }

    public LoginPage logout() {
        click(LOGOUT_BUTTON);
        return new LoginPage(driver, baseUrl);
    }

    private WebElement findRowByUsername(String username) {
        List<WebElement> rows = driver.findElements(TABLE_ROWS);
        for (WebElement row : rows) {
            List<WebElement> cells = row.findElements(By.tagName("td"));
            if (cells.size() >= 5 && cells.get(4).getText().trim().equalsIgnoreCase(username)) {
                return row;
            }
        }
        return null;
    }
}
