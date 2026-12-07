package aka.selenium.tests;

import static org.testng.Assert.assertTrue;

import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import aka.selenium.pages.AdminDashboardPage;
import aka.selenium.pages.LoginPage;
import aka.selenium.pages.TeacherDashboardPage;

public class LoginSeleniumTest extends BaseSeleniumTest {

    private LoginPage loginPage;

    @BeforeMethod(alwaysRun = true)
    public void initPage() {
        driver.manage().deleteAllCookies();
        loginPage = new LoginPage(driver, baseUrl).open();
    }

    @Test(priority = 1, groups = {"smoke", "login"},
          description = "TC_UI_LOGIN_01: Đăng nhập thành công với tài khoản ADMIN -> điều hướng /admin/dashboard")
    public void testAdminLoginSuccess() {
        loginPage.login("admin.trungtam@gmail.com", "123456");

        AdminDashboardPage adminDashboard = new AdminDashboardPage(driver, baseUrl);
        assertTrue(adminDashboard.isDisplayed(), "Phải chuyển hướng sang Admin Dashboard!");
    }

    @Test(priority = 2, groups = {"smoke", "login"},
          description = "TC_UI_LOGIN_02: Đăng nhập thành công với tài khoản TEACHER -> điều hướng /teacher/dashboard")
    public void testTeacherLoginSuccess() {
        loginPage.login("teacher.mai@gmail.com", "123456");

        TeacherDashboardPage teacherDashboard = new TeacherDashboardPage(driver, baseUrl);
        assertTrue(teacherDashboard.isDisplayed(), "Phải chuyển hướng sang Teacher Dashboard!");
    }

    @Test(priority = 3, groups = {"login"},
          description = "TC_UI_LOGIN_03: Đăng nhập thất bại khi sai mật khẩu -> hiển thị thông báo lỗi")
    public void testLoginInvalidPassword() {
        loginPage.loginExpectingError("admin.trungtam@gmail.com", "sai_mat_khau");

        assertTrue(loginPage.getCurrentUrl().contains("/auth/login?error"),
                "URL phải giữ ở /auth/login?error!");
        assertTrue(loginPage.getErrorMessage().contains("Tên đăng nhập hoặc mật khẩu không chính xác"),
                "Phải hiển thị thông báo lỗi đăng nhập!");
    }

    @Test(priority = 4, groups = {"login"},
          description = "TC_UI_LOGIN_04: Đăng nhập thất bại khi để trống username và password")
    public void testLoginEmptyCredentials() {
        loginPage.loginExpectingError("", "");

        assertTrue(loginPage.getCurrentUrl().contains("/auth/login?error"),
                "URL phải giữ ở /auth/login?error khi bỏ trống!");
        assertTrue(loginPage.getErrorMessage().contains("Tên đăng nhập hoặc mật khẩu không chính xác"));
    }

    @Test(priority = 5, groups = {"smoke", "login"},
          description = "TC_UI_LOGOUT_01: Đăng xuất khỏi hệ thống -> quay về /auth/login?logout")
    public void testLogoutSuccess() {
        loginPage.login("admin.trungtam@gmail.com", "123456");
        AdminDashboardPage adminDashboard = new AdminDashboardPage(driver, baseUrl);
        assertTrue(adminDashboard.isDisplayed());

        LoginPage afterLogout = adminDashboard.logout();
        afterLogout.waitForLogoutRedirect();
        assertTrue(afterLogout.getCurrentUrl().contains("/auth/login?logout"),
                "URL sau đăng xuất phải là /auth/login?logout!");
        assertTrue(afterLogout.getSuccessMessage().contains("Đã đăng xuất khỏi hệ thống thành công"));
    }
}
