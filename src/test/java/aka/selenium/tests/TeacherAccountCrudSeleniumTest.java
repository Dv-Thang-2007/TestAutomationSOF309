package aka.selenium.tests;

import static org.testng.Assert.assertFalse;
import static org.testng.Assert.assertTrue;

import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import aka.selenium.pages.AdminDashboardPage;
import aka.selenium.pages.AdminTeacherFormPage;
import aka.selenium.pages.AdminTeacherListPage;
import aka.selenium.pages.LoginPage;
import aka.selenium.pages.TeacherDashboardPage;

/**
 * Kiểm thử UI Selenium cho nghiệp vụ:
 * 1. Cấp tài khoản Giáo viên mới (thay thế chức năng tự đăng ký theo business-rules.txt)
 * 2. Đăng nhập bằng tài khoản vừa được cấp
 * 3. CRUD đầy đủ (Create - Read - Update - Delete) trên trang Quản lý Tài khoản (/admin/teachers)
 */
public class TeacherAccountCrudSeleniumTest extends BaseSeleniumTest {

    private String testUsername;
    private String initialName;
    private String updatedName;

    @BeforeClass(alwaysRun = true, dependsOnMethods = "setUpDriver")
    public void initTestData() {
        long suffix = System.currentTimeMillis() % 100000;
        testUsername = "selenium.gv" + suffix + "@gmail.com";
        initialName = "Giáo Viên Selenium " + suffix;
        updatedName = "Giáo Viên Đã Sửa " + suffix;
    }

    private AdminTeacherListPage loginAsAdminAndOpenTeachers() {
        driver.manage().deleteAllCookies();
        LoginPage loginPage = new LoginPage(driver, baseUrl).open();
        loginPage.login("admin.trungtam@gmail.com", "123456");

        AdminDashboardPage dashboard = new AdminDashboardPage(driver, baseUrl);
        assertTrue(dashboard.isDisplayed(), "Admin phải đăng nhập thành công!");
        return dashboard.goToTeachers();
    }

    @Test(priority = 1, groups = {"smoke", "crud"},
          description = "TC_UI_CRUD_01: Create - Admin cấp tài khoản & hồ sơ Giáo viên mới thành công")
    public void testCreateTeacherAccount_Success() {
        AdminTeacherListPage listPage = loginAsAdminAndOpenTeachers();

        AdminTeacherFormPage formPage = listPage.clickAddNew();
        formPage.fillCreateForm(
                testUsername,
                initialName,
                testUsername,
                "0909123456",
                "123456",
                "ROLE_TEACHER"
        );
        AdminTeacherListPage afterCreate = formPage.submit();

        assertTrue(afterCreate.getSuccessAlert().contains("Tạo tài khoản và hồ sơ mới cho '" + initialName + "' thành công!"),
                "Phải hiển thị thông báo tạo tài khoản thành công!");
        assertTrue(afterCreate.containsUsername(testUsername),
                "Tài khoản mới tạo phải xuất hiện trong bảng danh sách!");
    }

    @Test(priority = 2, groups = {"smoke", "crud"}, dependsOnMethods = "testCreateTeacherAccount_Success",
          description = "TC_UI_CRUD_02: Xác minh tài khoản vừa cấp đăng nhập được vào hệ thống (thay thế tự đăng ký)")
    public void testLoginWithNewlyProvisionedAccount() {
        driver.manage().deleteAllCookies();
        LoginPage loginPage = new LoginPage(driver, baseUrl).open();
        loginPage.login(testUsername, "123456");

        TeacherDashboardPage teacherDashboard = new TeacherDashboardPage(driver, baseUrl);
        assertTrue(teacherDashboard.isDisplayed(),
                "Tài khoản vừa được Admin cấp phải đăng nhập thành công vào Teacher Dashboard!");
        teacherDashboard.logout();
    }

    @Test(priority = 3, groups = {"crud"}, dependsOnMethods = "testCreateTeacherAccount_Success",
          description = "TC_UI_CRUD_03: Create Validation - Báo lỗi khi cấp tài khoản trùng username")
    public void testCreateTeacherAccount_DuplicateUsername() {
        AdminTeacherListPage listPage = loginAsAdminAndOpenTeachers();

        AdminTeacherFormPage formPage = listPage.clickAddNew();
        formPage.fillCreateForm(
                testUsername,
                "Trùng Tài Khoản",
                "trung@gmail.com",
                "0909000111",
                "123456",
                "ROLE_TEACHER"
        );
        AdminTeacherListPage afterSubmit = formPage.submit();

        assertTrue(afterSubmit.getErrorAlert().contains("đã tồn tại trong hệ thống!"),
                "Phải báo lỗi trùng username!");
    }

    @Test(priority = 4, groups = {"crud"},
          description = "TC_UI_CRUD_04: Create Validation - Báo lỗi khi để trống Họ và tên Giáo viên")
    public void testCreateTeacherAccount_BlankName() {
        AdminTeacherListPage listPage = loginAsAdminAndOpenTeachers();

        AdminTeacherFormPage formPage = listPage.clickAddNew();
        formPage.fillCreateForm(
                "blank.name.test@gmail.com",
                "",
                "blank@gmail.com",
                "0909000222",
                "123456",
                "ROLE_TEACHER"
        );
        AdminTeacherListPage afterSubmit = formPage.submit();

        assertTrue(afterSubmit.getErrorAlert().contains("Họ và tên Giáo viên không được để trống!"),
                "Phải báo lỗi validation họ tên!");
    }

    @Test(priority = 5, groups = {"smoke", "crud"}, dependsOnMethods = "testCreateTeacherAccount_Success",
          description = "TC_UI_CRUD_05: Read & Update - Sửa thông tin tài khoản và xác nhận dữ liệu mới trên bảng")
    public void testUpdateTeacherAccount_Success() {
        AdminTeacherListPage listPage = loginAsAdminAndOpenTeachers();
        assertTrue(listPage.containsUsername(testUsername));

        AdminTeacherFormPage editForm = listPage.clickEditByUsername(testUsername);
        editForm.fillEditForm(updatedName, testUsername, "0988111222", "", "ROLE_TEACHER");
        AdminTeacherListPage afterUpdate = editForm.submit();

        assertTrue(afterUpdate.getSuccessAlert().contains("Cập nhật tài khoản '" + updatedName + "' thành công!"),
                "Phải hiển thị thông báo cập nhật thành công!");
        assertTrue(afterUpdate.getTeacherNameByUsername(testUsername).contains(updatedName),
                "Tên mới sau cập nhật phải hiển thị đúng trong bảng!");
    }

    @Test(priority = 6, groups = {"smoke", "crud"}, dependsOnMethods = "testUpdateTeacherAccount_Success",
          description = "TC_UI_CRUD_06: Delete - Xóa tài khoản test và xác nhận biến mất khỏi danh sách")
    public void testDeleteTeacherAccount_Success() {
        AdminTeacherListPage listPage = loginAsAdminAndOpenTeachers();
        assertTrue(listPage.containsUsername(testUsername));

        AdminTeacherListPage afterDelete = listPage.deleteByUsername(testUsername);

        assertTrue(afterDelete.getSuccessAlert().contains("Xóa tài khoản thành công!"),
                "Phải hiển thị thông báo xóa tài khoản thành công!");
        assertFalse(afterDelete.containsUsername(testUsername),
                "Tài khoản sau khi xóa không được còn xuất hiện trong bảng!");
    }

    @AfterClass(alwaysRun = true)
    public void cleanupIfLeftover() {
        try {
            if (driver != null && testUsername != null) {
                AdminTeacherListPage listPage = loginAsAdminAndOpenTeachers();
                if (listPage.containsUsername(testUsername)) {
                    listPage.deleteByUsername(testUsername);
                }
            }
        } catch (Exception ignored) {
        }
    }
}
