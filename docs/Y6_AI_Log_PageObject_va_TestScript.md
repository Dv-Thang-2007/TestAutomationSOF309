# Minh chứng sử dụng AI viết Page Object & Test Script (Y6 - Giai đoạn 2)

> **Công cụ AI sử dụng**: Cursor AI / Gen AI  
> **Phạm vi**: Sinh mã nguồn JUnit 5 + MockMvc Controller Tests (Y3) và Selenium WebDriver + TestNG Page Object Model (Y4).

---

## Phần A: Viết JUnit 5 + MockMvc Test Script (`AuthControllerTest`, `AdminTeacherControllerTest`)

### 1. Prompt gửi cho AI
```text
Vai trò: Bạn là Java QA Automation Engineer.
Dựa vào mã nguồn AuthController.java, AdminTeacherController.java và bộ Test Case trong docs/Y2_TestPlan_va_TestCase_ChiTiet.md:
1. Viết lớp test JUnit 5 + Mockito + Spring MockMvc cho AuthController (CN1) và AdminTeacherController (CN3).
2. Kiểm tra đầy đủ redirect URL, view name, model attributes, flash attributes và verify service calls.
3. Gắn @DisplayName rõ ràng theo mã TC (TC_CN1_01..08, TC_CN3_01..10) và hỗ trợ tag "smoke" cho các luồng chính.
```

### 2. Code do AI sinh ra ban đầu (Raw Output)
```java
// Phiên bản thô AI sinh ra cho AuthControllerTest
@WebMvcTest(AuthController.class)
class AuthControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Test
    void testHomeUnauthenticated() throws Exception {
        mockMvc.perform(get("/"))
               .andExpect(status().is3xxRedirection())
               .andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void testLoginPage() throws Exception {
        mockMvc.perform(get("/auth/login"))
               .andExpect(status().isOk())
               .andExpect(view().name("auth/login"));
    }
}
```

### 3. Phân tích hạn chế & Code cuối cùng sau khi sinh viên chỉnh sửa
- **Hạn chế của bản AI thô**:
  1. Dùng `@WebMvcTest(AuthController.class)` kéo theo toàn bộ `SecurityConfig` và các bean phụ thuộc (`UserService`, `CustomUserDetailsService`), gây chậm và dễ lỗi `NoSuchBeanDefinitionException` khi mock chưa đủ.
  2. Thiếu `InternalResourceViewResolver` nên khi test view `auth/login` trong `standaloneSetup` bị lỗi `Circular view path`.
  3. Thiếu `SecurityContextHolder.clearContext()` ở `@BeforeEach`/`@AfterEach` khiến trạng thái đăng nhập rò rỉ giữa các test case.
  4. Chưa có `@Tag("smoke")` để lọc chạy nhóm smoke trong CI/CD.
- **Code cuối cùng** (tại [AuthControllerTest.java](../src/test/java/aka/controller/AuthControllerTest.java)):
```java
@DisplayName("CN1 - AuthController Unit Tests")
class AuthControllerTest {
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");

        mockMvc = MockMvcBuilders.standaloneSetup(new AuthController())
                .setViewResolvers(viewResolver)
                .build();
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @Tag("smoke")
    @DisplayName("TC_CN1_01: GET / khi chưa đăng nhập -> redirect /auth/login")
    void testHome_Unauthenticated_RedirectsToLogin() throws Exception {
        SecurityContextHolder.getContext().setAuthentication(
                new AnonymousAuthenticationToken("key", "anonymousUser",
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_ANONYMOUS")))
        );

        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login"));
    }
}
```

---

## Phần B: Viết Page Object & Selenium Test Script (`LoginPage`, `LoginSeleniumTest`, `TeacherAccountCrudSeleniumTest`)

### 1. Prompt gửi cho AI
```text
Vai trò: Bạn là Senior SDET (Selenium WebDriver + TestNG + Java).
Dựa vào các file HTML Thymeleaf:
- src/main/resources/templates/auth/login.html
- src/main/resources/templates/admin/teacher/list.html
- src/main/resources/templates/admin/teacher/form.html

Hãy tạo:
1. BasePage.java và LoginPage.java theo mô hình Page Object Model (POM).
2. LoginSeleniumTest.java và TeacherAccountCrudSeleniumTest.java dùng TestNG, phân nhóm @Test(groups = {"smoke", "login"}) và @Test(groups = {"smoke", "crud"}).
```

### 2. Code do AI sinh ra ban đầu (Raw Output)
```java
// Phiên bản thô AI sinh ra cho LoginPage
public class LoginPage {
    private WebDriver driver;

    public LoginPage(WebDriver driver) {
        this.driver = driver;
    }

    public void open() {
        driver.get("http://localhost:8081/auth/login");
    }

    public void login(String user, String pass) {
        driver.findElement(By.id("username")).sendKeys(user);
        driver.findElement(By.id("password")).sendKeys(pass);
        driver.findElement(By.cssSelector("button[type='submit']")).click();
    }

    public String getError() {
        return driver.findElement(By.className("alert-danger")).getText();
    }
}
```

### 3. So sánh & Chỉnh sửa của sinh viên trong Code cuối cùng
| Điểm khác biệt | Code AI sinh ban đầu | Code cuối cùng của sinh viên |
| :--- | :--- | :--- |
| **Locator thực tế** | AI đoán `By.id("username")`, `.alert-danger` | Đối chiếu `login.html`: dùng `By.name("username")`, `By.cssSelector("button.btn-submit")`, `.alert-box.alert-error`, `.alert-box.alert-success`. |
| **Đồng bộ hóa (Wait)** | Không có `WebDriverWait`, dễ lỗi `NoSuchElementException` | Kế thừa [BasePage.java](../src/test/java/aka/selenium/pages/BasePage.java) dùng `WebDriverWait(10s)`, kiểm tra `document.readyState`, `wait.until(urlContains("error" / "logout"))` trong [LoginPage.java](../src/test/java/aka/selenium/pages/LoginPage.java). |
| **Base URL & Server** | Hardcode `http://localhost:8081` | [BaseSeleniumTest.java](../src/test/java/aka/selenium/tests/BaseSeleniumTest.java) dùng `@SpringBootTest(webEnvironment = RANDOM_PORT)` và `@LocalServerPort` để tự khởi động Tomcat khi test. |
| **Dữ liệu CRUD động** | Hardcode username cố định (chạy lần 2 bị trùng) | [TeacherAccountCrudSeleniumTest.java](../src/test/java/aka/selenium/tests/TeacherAccountCrudSeleniumTest.java) sinh `selenium.gv<timestamp>@gmail.com` và tự dọn dẹp ở bước Delete (`TC_UI_CRUD_06`). |
