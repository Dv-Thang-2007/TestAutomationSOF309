package aka.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.Collections;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import jakarta.servlet.http.Cookie;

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

    private void authenticateAs(String username, String role) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                username,
                "123456",
                Collections.singletonList(new SimpleGrantedAuthority(role))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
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

    @Test
    @Tag("smoke")
    @DisplayName("TC_CN1_02: GET / khi đăng nhập ROLE_ADMIN -> redirect /admin/dashboard")
    void testHome_AdminRole_RedirectsToAdminDashboard() throws Exception {
        authenticateAs("admin.trungtam@gmail.com", "ROLE_ADMIN");

        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @DisplayName("TC_CN1_03: GET / khi đăng nhập ROLE_MANAGER -> redirect /admin/dashboard")
    void testHome_ManagerRole_RedirectsToAdminDashboard() throws Exception {
        authenticateAs("manager.long@gmail.com", "ROLE_MANAGER");

        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @DisplayName("TC_CN1_04: GET / khi đăng nhập ROLE_TEACHER -> redirect /teacher/dashboard")
    void testHome_TeacherRole_RedirectsToTeacherDashboard() throws Exception {
        authenticateAs("teacher.mai@gmail.com", "ROLE_TEACHER");

        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/dashboard"));
    }

    @Test
    @DisplayName("TC_CN1_05: GET /auth/login với cookie remembered_username -> hiển thị view auth/login kèm username")
    void testLogin_WithRememberedCookie_ReturnsLoginViewWithModel() throws Exception {
        mockMvc.perform(get("/auth/login").cookie(new Cookie("remembered_username", "teacher.mai@gmail.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attribute("rememberedUsername", "teacher.mai@gmail.com"));
    }

    @Test
    @DisplayName("TC_CN1_06: GET /auth/login?logout -> luôn hiển thị lại auth/login dù còn auth")
    void testLogin_WithLogoutParam_ReturnsLoginView() throws Exception {
        authenticateAs("teacher.mai@gmail.com", "ROLE_TEACHER");

        mockMvc.perform(get("/auth/login").param("logout", "")
                        .cookie(new Cookie("remembered_username", "teacher.mai@gmail.com")))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/login"))
                .andExpect(model().attribute("rememberedUsername", "teacher.mai@gmail.com"));
    }

    @Test
    @DisplayName("TC_CN1_07: GET /auth/login khi đã đăng nhập -> redirect về dashboard theo role")
    void testLogin_AlreadyAuthenticated_RedirectsHome() throws Exception {
        authenticateAs("admin.trungtam@gmail.com", "ROLE_ADMIN");

        mockMvc.perform(get("/auth/login"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/dashboard"));
    }

    @Test
    @DisplayName("TC_CN1_08: GET /auth/access-denied -> trả về view auth/access-denied")
    void testDenied_ReturnsAccessDeniedView() throws Exception {
        mockMvc.perform(get("/auth/access-denied"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/access-denied"));
    }
}
