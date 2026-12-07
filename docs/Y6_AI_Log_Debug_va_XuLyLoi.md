# Minh chứng AI hỗ trợ Xử lý lỗi & Debug (Y6 - Giai đoạn 3)

> **Mục tiêu**: Ghi lại các lỗi thực tế (stack trace) phát sinh trong quá trình chạy JUnit 5 MockMvc và Selenium WebDriver, cách đưa log lỗi cho AI phân tích và giải pháp khắc phục đã áp dụng.

---

## Case 1: Lỗi `Circular view path` khi chạy JUnit 5 MockMvc (`AuthControllerTest`)

### 1. Stack trace / Log lỗi thực tế
```text
jakarta.servlet.ServletException: Circular view path [auth/login]: would dispatch back to the current handler URL [/auth/login] again. Check your ViewResolver setup! (Hint: This may be the result of an unspecified view, due to default view name generation.)
	at org.springframework.web.servlet.view.InternalResourceView.prepareForRendering(InternalResourceView.java:210)
	at org.springframework.web.servlet.view.InternalResourceView.renderMergedOutputModel(InternalResourceView.java:148)
	at org.springframework.test.web.servlet.MockMvc.perform(MockMvc.java:201)
	at aka.controller.AuthControllerTest.testLogin_WithRememberedCookie_ReturnsLoginView(AuthControllerTest.java:99)
```

### 2. Prompt gửi cho AI & Phân tích của AI
- **Prompt**: *"Khi chạy `MockMvcBuilders.standaloneSetup(new AuthController()).build()` cho endpoint `GET /auth/login` trả về `"auth/login"`, JUnit báo lỗi `Circular view path [auth/login]`. Nguyên nhân và cách sửa?"*
- **Phân tích từ AI**:
  - `MockMvcBuilders.standaloneSetup(...)` mặc định không nạp cấu hình Thymeleaf ViewResolver của Spring Boot.
  - Khi controller trả về view name `"auth/login"` trùng với request URL `/auth/login`, `InternalResourceViewResolver` mặc định (prefix rỗng, suffix rỗng) hiểu nhầm là forward vòng lặp tới chính URL `/auth/login`.
- **Cách khắc phục đã áp dụng**:
  - Khai báo `InternalResourceViewResolver` với `prefix = "/templates/"` và `suffix = ".html"` trong `@BeforeEach setUp()` của các lớp test Controller (`AuthControllerTest`, `PasswordResetControllerTest`, `AdminTeacherControllerTest`, v.v.).

---

## Case 2: Lỗi Race Condition & Chrome Autofill trong Selenium (`LoginSeleniumTest`)

### 1. Stack trace / Log lỗi thực tế
```text
java.lang.AssertionError: URL sau đăng xuất phải là /auth/login?logout! expected [true] but found [false]
	at org.testng.Assert.fail(Assert.java:111)
	at aka.selenium.tests.LoginSeleniumTest.testLogoutSuccess(LoginSeleniumTest.java:70)
```
Và lỗi ngẫu nhiên khi nhập dữ liệu form đăng nhập:
```text
java.lang.AssertionError: URL phải giữ ở /auth/login?error! expected [true] but found [false]
```

### 2. Prompt gửi cho AI & Phân tích của AI
- **Prompt**: *"Selenium TestNG chạy `testLogoutSuccess` và `testLoginInvalidPassword` bị fail ngẫu nhiên khi assert `driver.getCurrentUrl().contains("/auth/login?logout")` ngay sau khi click nút Đăng xuất / Đăng nhập. Ngoài ra đôi lúc `sendKeys` vào ô username bị Chrome autofill ghi đè. Hãy phân tích và đề xuất fix."*
- **Phân tích từ AI**:
  1. `click(SUBMIT_BUTTON)` hoặc `logout()` kích hoạt điều hướng bất đồng bộ phía server (Spring Security redirect). Lệnh `driver.getCurrentUrl()` chạy ngay lập tức trước khi trình duyệt nhận HTTP 302 từ server.
  2. Trình duyệt Chrome lưu trạng thái mật khẩu/session giữa các test nếu không bật chế độ ẩn danh (`--incognito`) và tắt popup lưu mật khẩu (`--disable-save-password-bubble`).
- **Cách khắc phục đã áp dụng**:
  - Trong `BaseSeleniumTest.java`: thêm `--incognito` và `--disable-save-password-bubble` vào `ChromeOptions`.
  - Trong `BasePage.java`: kiểm tra `document.readyState == "complete"` khi điều hướng và kiểm tra lại `element.getDomProperty("value")` sau `sendKeys()` trong `type()`.
  - Trong `LoginPage.java`: bổ sung `loginExpectingError()` chờ `ExpectedConditions.urlContains("error")` và `waitVisible(ERROR_ALERT)`; bổ sung `waitForLogoutRedirect()` chờ `ExpectedConditions.urlContains("logout")`.

---

## Case 3: Lỗi Port Conflict (`8081` đã được sử dụng) khi chạy Selenium tự động

### 1. Stack trace / Log lỗi thực tế
```text
org.springframework.boot.web.server.PortInUseException: Port 8081 is already in use
	at org.springframework.boot.web.embedded.tomcat.TomcatWebServer.checkThatConnectorsHaveStarted(TomcatWebServer.java:240)
	at org.springframework.boot.web.context.WebServerApplicationContext.refresh(WebServerApplicationContext.java:138)
```

### 2. Phân tích từ AI & Cách khắc phục
- **Phân tích từ AI**: Khi ứng dụng `aka-system` đang chạy sẵn ở cổng `8081` hoặc trên môi trường CI/CD có tiến trình khác chiếm cổng, việc chạy TestNG với `@SpringBootTest` mặc định sẽ xung đột cổng `8081` trong `application.properties`.
- **Cách khắc phục đã áp dụng**:
  - Cấu hình `BaseSeleniumTest.java` kế thừa `AbstractTestNGSpringContextTests` với `@SpringBootTest(classes = Application.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)`.
  - Inject `@LocalServerPort protected int port;` và gán `baseUrl = "http://localhost:" + port;` trong `@BeforeClass setUpDriver()`. Nhờ đó test luôn tự khởi động server trên cổng trống ngẫu nhiên và tự đóng sau khi chạy xong.
