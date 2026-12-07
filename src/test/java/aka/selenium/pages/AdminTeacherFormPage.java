package aka.selenium.pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;

public class AdminTeacherFormPage extends BasePage {

    private static final By USERNAME_INPUT = By.name("username");
    private static final By NAME_INPUT = By.name("name");
    private static final By EMAIL_INPUT = By.name("email");
    private static final By PHONE_INPUT = By.name("phone");
    private static final By PASSWORD_INPUT = By.name("password");
    private static final By ROLE_SELECT = By.name("role");
    private static final By SUBMIT_BUTTON = By.cssSelector("form.form-layout button[type='submit']");

    public AdminTeacherFormPage(WebDriver driver, String baseUrl) {
        super(driver, baseUrl);
    }

    public AdminTeacherFormPage fillCreateForm(String username, String name, String email,
                                               String phone, String password, String role) {
        waitVisible(USERNAME_INPUT);
        type(USERNAME_INPUT, username);
        type(NAME_INPUT, name);
        type(EMAIL_INPUT, email);
        type(PHONE_INPUT, phone);
        type(PASSWORD_INPUT, password);
        if (role != null && !role.isBlank()) {
            selectByValue(ROLE_SELECT, role);
        }
        return this;
    }

    public AdminTeacherFormPage fillEditForm(String name, String email, String phone,
                                             String newPassword, String role) {
        waitVisible(NAME_INPUT);
        type(NAME_INPUT, name);
        type(EMAIL_INPUT, email);
        type(PHONE_INPUT, phone);
        type(PASSWORD_INPUT, newPassword);
        if (role != null && !role.isBlank()) {
            selectByValue(ROLE_SELECT, role);
        }
        return this;
    }

    public AdminTeacherListPage submit() {
        click(SUBMIT_BUTTON);
        wait.until(ExpectedConditions.urlContains("/admin/teachers"));
        return new AdminTeacherListPage(driver, baseUrl);
    }
}
