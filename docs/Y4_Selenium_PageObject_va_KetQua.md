# Báo cáo Kiểm thử Giao diện Tự động Selenium WebDriver (Y4)

## 1. Kiến trúc Page Object Model (POM) & Cấu hình
- **Công cụ & Thư viện** (khai báo trong [pom.xml](../pom.xml)):
  - `selenium-java` (`4.27.0`)
  - `testng` (`7.10.2`)
  - `webdrivermanager` (`5.9.2`)
  - `extentreports` (`5.1.2`)
- **Tổ chức mã nguồn kiểm thử UI** (`src/test/java/aka/selenium/`):
  - `pages/BasePage.java`: Lớp cơ sở đóng gói `WebDriverWait`, kiểm tra `document.readyState`, thao tác `type`, `click`, `selectByValue`.
  - `pages/LoginPage.java`: Page Object cho `/auth/login` (đăng nhập, chờ điều hướng lỗi `?error` và thông báo đăng xuất `?logout`).
  - `pages/AdminDashboardPage.java`: Page Object cho `/admin/dashboard` (kiểm tra tiêu đề, điều hướng `/admin/teachers`, đăng xuất).
  - `pages/TeacherDashboardPage.java`: Page Object cho `/teacher/dashboard` (kiểm tra đăng nhập giáo viên và đăng xuất).
  - `pages/AdminTeacherListPage.java`: Page Object cho `/admin/teachers` (đọc bảng tài khoản, mở form thêm/sửa theo `username`, xóa tài khoản, đọc alert).
  - `pages/AdminTeacherFormPage.java`: Page Object cho `/admin/teachers/new` & `/admin/teachers/edit/{id}`.
  - `utils/ExtentReportListener.java`: TestNG Listener xuất báo cáo HTML tại `target/extent-report/ExtentReport.html` và tự động chụp ảnh màn hình nếu có test lỗi.
  - `tests/BaseSeleniumTest.java`: Khởi tạo `ChromeDriver` với `--incognito`, `--disable-save-password-bubble`, hỗ trợ `-Dheadless=true` và `-DbaseUrl=http://localhost:8081`.
  - `tests/LoginSeleniumTest.java`: Kiểm thử đăng nhập Admin/Teacher, sai mật khẩu, bỏ trống thông tin và đăng xuất.
  - `tests/TeacherAccountCrudSeleniumTest.java`: Kiểm thử **Cấp tài khoản mới (thay thế chức năng tự đăng ký theo `business-rules.txt`)**, xác minh đăng nhập bằng tài khoản vừa cấp và **CRUD đầy đủ** trên `/admin/teachers`.
- **Cấu hình Suite**: [testng.xml](../testng.xml), chạy qua Maven profile `-Pselenium`.

---

## 2. Bộ Test Case Giao diện Selenium (11 Test Cases)

| Mã TC | Lớp Test & Method | Nhóm (TestNG) | Kịch bản kiểm thử | Kết quả mong đợi | Kết quả thực tế | Trạng thái |
| :--- | :--- | :---: | :--- | :--- | :--- | :---: |
| `TC_UI_LOGIN_01` | `LoginSeleniumTest.testAdminLoginSuccess` | `smoke`, `login` | Đăng nhập với `admin.trungtam@gmail.com` / `123456` | Chuyển hướng `/admin/dashboard`, hiện `"Bảng Quản Trị Cơ Sở"` | Chuyển hướng đúng và hiển thị tiêu đề | **PASS** |
| `TC_UI_LOGIN_02` | `LoginSeleniumTest.testTeacherLoginSuccess` | `smoke`, `login` | Đăng nhập với `teacher.mai@gmail.com` / `123456` | Chuyển hướng `/teacher/dashboard`, hiện `"Báo Cáo & Lịch Sử Cá Nhân"` | Chuyển hướng đúng và hiển thị tiêu đề | **PASS** |
| `TC_UI_LOGIN_03` | `LoginSeleniumTest.testLoginInvalidPassword` | `login` | Đăng nhập với mật khẩu sai (`sai_mat_khau`) | Giữ ở `/auth/login?error`, alert `"Tên đăng nhập hoặc mật khẩu không chính xác..."` | Redirect `/auth/login?error`, alert khớp | **PASS** |
| `TC_UI_LOGIN_04` | `LoginSeleniumTest.testLoginEmptyCredentials` | `login` | Để trống `username` và `password` rồi bấm Đăng nhập | Giữ ở `/auth/login?error`, alert lỗi đăng nhập | Redirect `/auth/login?error`, alert khớp | **PASS** |
| `TC_UI_LOGOUT_01` | `LoginSeleniumTest.testLogoutSuccess` | `smoke`, `login` | Đăng nhập Admin sau đó nhấn nút `"Đăng xuất"` | Quay về `/auth/login?logout`, alert `"Đã đăng xuất khỏi hệ thống thành công"` | Quay về `/auth/login?logout`, alert khớp | **PASS** |
| `TC_UI_CRUD_01` | `TeacherAccountCrudSeleniumTest.testCreateTeacherAccount_Success` | `smoke`, `crud` | Admin tạo mới tài khoản giáo viên (thay thế tự đăng ký) | Alert `"Tạo tài khoản và hồ sơ mới cho '...' thành công!"`, hiện trong bảng | Tạo thành công và có trong bảng | **PASS** |
| `TC_UI_CRUD_02` | `TeacherAccountCrudSeleniumTest.testLoginWithNewlyProvisionedAccount` | `smoke`, `crud` | Đăng nhập bằng tài khoản vừa được Admin cấp ở `TC_UI_CRUD_01` | Đăng nhập thành công vào `/teacher/dashboard` | Vào được `/teacher/dashboard` | **PASS** |
| `TC_UI_CRUD_03` | `TeacherAccountCrudSeleniumTest.testCreateTeacherAccount_DuplicateUsername` | `crud` | Tạo tài khoản trùng `username` vừa tạo | Alert lỗi `"đã tồn tại trong hệ thống!"` | Alert lỗi trùng hiển thị đúng | **PASS** |
| `TC_UI_CRUD_04` | `TeacherAccountCrudSeleniumTest.testCreateTeacherAccount_BlankName` | `crud` | Tạo tài khoản với Họ tên giáo viên để trống | Alert lỗi `"Họ và tên Giáo viên không được để trống!"` | Alert lỗi validation hiển thị đúng | **PASS** |
| `TC_UI_CRUD_05` | `TeacherAccountCrudSeleniumTest.testUpdateTeacherAccount_Success` | `smoke`, `crud` | Read & Update: Mở form Sửa tài khoản test, đổi Họ tên và SĐT | Alert `"Cập nhật tài khoản '...' thành công!"`, tên mới hiện trong bảng | Cập nhật thành công và bảng hiển thị tên mới | **PASS** |
| `TC_UI_CRUD_06` | `TeacherAccountCrudSeleniumTest.testDeleteTeacherAccount_Success` | `smoke`, `crud` | Delete: Nhấn nút Xóa tại dòng tài khoản test vừa tạo | Alert `"Xóa tài khoản thành công!"`, tài khoản biến mất khỏi bảng | Xóa thành công, không còn trong bảng | **PASS** |

---

## 3. Minh chứng AI hỗ trợ viết Page Object & Debug Selenium
- **Prompt AI viết Page Object**: Yêu cầu sinh các Page Object (`LoginPage`, `AdminDashboardPage`, `AdminTeacherListPage`, `AdminTeacherFormPage`) dựa trên HTML thực tế trong `templates/auth/login.html`, `templates/admin/teacher/list.html`, `templates/admin/teacher/form.html`.
- **Debug thực tế khi chạy Selenium**:
  1. Lần chạy đầu gặp race condition do form submit bất đồng bộ trước khi assert URL và do trình duyệt Chrome lưu autofill/password state giữa các test trong `LoginSeleniumTest` làm `sendKeys` bị nhiễu.
  2. Bản chỉnh sửa cuối: Bổ sung `wait.until(ExpectedConditions.urlContains("error" / "logout"))` trong `LoginPage`, kiểm tra `document.readyState` và verify giá trị input sau `sendKeys` trong `BasePage.type()`, đồng thời bật `--incognito` và `--disable-save-password-bubble` trong `BaseSeleniumTest`. Kết quả chạy đạt **11/11 PASS**.
