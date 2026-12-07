package aka.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import aka.model.PasswordResetToken;
import aka.model.RoleName;
import aka.model.Teacher;
import aka.model.User;
import aka.service.EmailService;
import aka.service.PasswordResetTokenService;
import aka.service.UserService;

@ExtendWith(MockitoExtension.class)
@DisplayName("CN2 - PasswordResetController Unit Tests")
class PasswordResetControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private PasswordResetTokenService passwordResetTokenService;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private PasswordResetController controller;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setViewResolvers(viewResolver)
                .build();
    }

    @Test
    @DisplayName("TC_CN2_01: GET /auth/forgot-password -> trả về view auth/forgot-password")
    void testForgot_ReturnsView() throws Exception {
        mockMvc.perform(get("/auth/forgot-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"));
    }

    @Test
    @DisplayName("TC_CN2_02: POST /auth/forgot-password với identifier rỗng -> báo lỗi nhập thông tin")
    void testSend_BlankIdentifier_ReturnsError() throws Exception {
        mockMvc.perform(post("/auth/forgot-password").param("identifier", "   "))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attribute("error", "Vui lòng nhập tên đăng nhập hoặc email!"));
    }

    @Test
    @DisplayName("TC_CN2_03: POST /auth/forgot-password không tìm thấy tài khoản -> báo lỗi")
    void testSend_UserNotFound_ReturnsError() throws Exception {
        when(userService.findByUsernameOrEmail("unknown@gmail.com")).thenReturn(Optional.empty());

        mockMvc.perform(post("/auth/forgot-password").param("identifier", "unknown@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attribute("error", "Không tìm thấy tài khoản tương ứng với thông tin bạn cung cấp."));
    }

    @Test
    @DisplayName("TC_CN2_04: POST /auth/forgot-password tài khoản không có email khôi phục -> báo lỗi")
    void testSend_NoRecoveryEmail_ReturnsError() throws Exception {
        User user = User.builder().id(10).username("teacher_no_email").role(RoleName.ROLE_TEACHER).build();
        when(userService.findByUsernameOrEmail("teacher_no_email")).thenReturn(Optional.of(user));

        mockMvc.perform(post("/auth/forgot-password").param("identifier", "teacher_no_email"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attribute("error",
                        "Tài khoản của bạn chưa đăng ký email khôi phục. Vui lòng liên hệ Quản trị viên."));
    }

    @Test
    @DisplayName("TC_CN2_05: POST /auth/forgot-password đang trong cooldown 60s -> chặn gửi lại")
    void testSend_CooldownActive_ReturnsCooldownError() throws Exception {
        Teacher teacher = Teacher.builder().id(1).name("Nguyễn Thị Mai").email("mainguyen@gmail.com").build();
        User user = User.builder().id(1).username("teacher.mai@gmail.com").teacher(teacher).build();

        when(userService.findByUsernameOrEmail("teacher.mai@gmail.com")).thenReturn(Optional.of(user));
        when(passwordResetTokenService.getCooldownSecondsRemaining(user, 60)).thenReturn(45L);

        mockMvc.perform(post("/auth/forgot-password").param("identifier", "teacher.mai@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attribute("error",
                        "Bạn thao tác quá nhanh. Vui lòng chờ 45 giây trước khi gửi lại yêu cầu!"));

        verify(emailService, never()).sendPasswordResetEmail(any(), any());
    }

    @Test
    @DisplayName("TC_CN2_06: POST /auth/forgot-password hợp lệ -> tạo token và gửi email thành công")
    void testSend_ValidUser_SendsResetEmail() throws Exception {
        Teacher teacher = Teacher.builder().id(1).name("Nguyễn Thị Mai").email("mainguyen@gmail.com").build();
        User user = User.builder().id(1).username("teacher.mai@gmail.com").teacher(teacher).build();
        PasswordResetToken token = PasswordResetToken.builder()
                .id(1)
                .token("valid-uuid-token")
                .user(user)
                .expiryDate(LocalDateTime.now().plusMinutes(15))
                .build();

        when(userService.findByUsernameOrEmail("teacher.mai@gmail.com")).thenReturn(Optional.of(user));
        when(passwordResetTokenService.getCooldownSecondsRemaining(user, 60)).thenReturn(0L);
        when(passwordResetTokenService.createTokenForUser(user)).thenReturn(token);

        mockMvc.perform(post("/auth/forgot-password").param("identifier", "teacher.mai@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/forgot-password"))
                .andExpect(model().attributeExists("success"));

        verify(emailService).sendPasswordResetEmail(eq("mainguyen@gmail.com"), contains("valid-uuid-token"));
    }

    @Test
    @DisplayName("TC_CN2_07: GET /auth/reset-password với token rỗng hoặc hết hạn -> báo lỗi")
    void testReset_InvalidOrExpiredToken_ReturnsError() throws Exception {
        mockMvc.perform(get("/auth/reset-password"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attribute("error", "Đường dẫn không hợp lệ hoặc thiếu mã xác thực."));

        PasswordResetToken expiredToken = PasswordResetToken.builder()
                .token("expired-token")
                .expiryDate(LocalDateTime.now().minusMinutes(5))
                .build();
        when(passwordResetTokenService.findByToken("expired-token")).thenReturn(Optional.of(expiredToken));
        when(passwordResetTokenService.isValidToken(expiredToken)).thenReturn(false);

        mockMvc.perform(get("/auth/reset-password").param("token", "expired-token"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attribute("error",
                        "Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn (sau 15 phút). Vui lòng yêu cầu lại."));
    }

    @Test
    @DisplayName("TC_CN2_08: GET /auth/reset-password với token hợp lệ -> mở form đặt lại mật khẩu")
    void testReset_ValidToken_ReturnsViewWithToken() throws Exception {
        PasswordResetToken validToken = PasswordResetToken.builder()
                .token("good-token")
                .expiryDate(LocalDateTime.now().plusMinutes(10))
                .build();
        when(passwordResetTokenService.findByToken("good-token")).thenReturn(Optional.of(validToken));
        when(passwordResetTokenService.isValidToken(validToken)).thenReturn(true);

        mockMvc.perform(get("/auth/reset-password").param("token", "good-token"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attribute("token", "good-token"));
    }

    @Test
    @DisplayName("TC_CN2_09: POST /auth/reset-password mật khẩu < 6 ký tự (Boundary=5) -> báo lỗi")
    void testUpdate_PasswordTooShort_ReturnsError() throws Exception {
        PasswordResetToken validToken = PasswordResetToken.builder().token("good-token").build();
        when(passwordResetTokenService.findByToken("good-token")).thenReturn(Optional.of(validToken));
        when(passwordResetTokenService.isValidToken(validToken)).thenReturn(true);

        mockMvc.perform(post("/auth/reset-password")
                        .param("token", "good-token")
                        .param("password", "12345")
                        .param("confirmPassword", "12345"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attribute("error", "Mật khẩu mới phải có tối thiểu 6 ký tự."));
    }

    @Test
    @DisplayName("TC_CN2_10: POST /auth/reset-password confirmPassword không khớp -> báo lỗi")
    void testUpdate_PasswordMismatch_ReturnsError() throws Exception {
        PasswordResetToken validToken = PasswordResetToken.builder().token("good-token").build();
        when(passwordResetTokenService.findByToken("good-token")).thenReturn(Optional.of(validToken));
        when(passwordResetTokenService.isValidToken(validToken)).thenReturn(true);

        mockMvc.perform(post("/auth/reset-password")
                        .param("token", "good-token")
                        .param("password", "123456")
                        .param("confirmPassword", "654321"))
                .andExpect(status().isOk())
                .andExpect(view().name("auth/reset-password"))
                .andExpect(model().attribute("error", "Xác nhận mật khẩu mới không trùng khớp."));
    }

    @Test
    @DisplayName("TC_CN2_11: POST /auth/reset-password hợp lệ -> cập nhật mật khẩu, xóa token và redirect login")
    void testUpdate_Valid_UpdatesPasswordAndRedirects() throws Exception {
        User user = User.builder().id(1).username("teacher.mai@gmail.com").build();
        PasswordResetToken validToken = PasswordResetToken.builder().token("good-token").user(user).build();
        when(passwordResetTokenService.findByToken("good-token")).thenReturn(Optional.of(validToken));
        when(passwordResetTokenService.isValidToken(validToken)).thenReturn(true);

        mockMvc.perform(post("/auth/reset-password")
                        .param("token", "good-token")
                        .param("password", "newpass123")
                        .param("confirmPassword", "newpass123"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/auth/login?resetSuccess"))
                .andExpect(flash().attributeExists("resetSuccessMessage"));

        verify(userService).updatePassword(user, "newpass123");
        verify(passwordResetTokenService).deleteToken(validToken);
    }
}
