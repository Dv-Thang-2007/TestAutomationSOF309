package aka.admin.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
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

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import aka.model.RoleName;
import aka.model.Teacher;
import aka.model.User;
import aka.service.TeacherService;
import aka.service.UserService;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
@DisplayName("CN3 - AdminTeacherController Unit Tests")
class AdminTeacherControllerTest {

    @Mock
    private UserService userService;

    @Mock
    private TeacherService teacherService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminTeacherController controller;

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
    @Tag("smoke")
    @DisplayName("TC_CN3_01: GET /admin/teachers với showAdd=true và editId=1 -> hiển thị danh sách và thông tin edit")
    void testList_WithParams_ReturnsListView() throws Exception {
        User u = User.builder().id(1).username("teacher.mai@gmail.com").role(RoleName.ROLE_TEACHER).build();
        when(userService.findAll()).thenReturn(List.of(u));
        when(userService.findById(1)).thenReturn(Optional.of(u));

        mockMvc.perform(get("/admin/teachers")
                        .param("showAdd", "true")
                        .param("editId", "1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/teacher/list"))
                .andExpect(model().attributeExists("users"))
                .andExpect(model().attribute("showAdd", true))
                .andExpect(model().attribute("editUser", u));
    }

    @Test
    @DisplayName("TC_CN3_02: GET /admin/teachers/edit/{id} -> tìm thấy trả form, không thấy redirect")
    void testShowEditForm_FoundAndNotFound() throws Exception {
        when(userService.findById(99)).thenReturn(Optional.empty());
        mockMvc.perform(get("/admin/teachers/edit/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/teachers"));

        User u = User.builder().id(1).username("teacher.mai@gmail.com").build();
        when(userService.findById(1)).thenReturn(Optional.of(u));
        mockMvc.perform(get("/admin/teachers/edit/1"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/teacher/form"))
                .andExpect(model().attribute("editUser", u));
    }

    @Test
    @DisplayName("TC_CN3_03: POST /admin/teachers/new để trống Họ tên -> lỗi validation")
    void testCreate_BlankName_ReturnsValidationError() throws Exception {
        mockMvc.perform(post("/admin/teachers/new")
                        .param("username", "newuser@gmail.com")
                        .param("name", "")
                        .param("email", "newuser@gmail.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/teachers"))
                .andExpect(flash().attribute("error", "Họ và tên Giáo viên không được để trống!"));

        verify(userService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN3_04: POST /admin/teachers/new email sai định dạng -> lỗi validation")
    void testCreate_InvalidEmail_ReturnsValidationError() throws Exception {
        mockMvc.perform(post("/admin/teachers/new")
                        .param("username", "newuser")
                        .param("name", "Nguyễn Văn Test")
                        .param("email", "invalid-email-format"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/teachers"))
                .andExpect(flash().attribute("error", "Email không đúng định dạng!"));

        verify(userService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN3_05: POST /admin/teachers/new trùng username -> báo lỗi trùng tài khoản")
    void testCreate_DuplicateUsername_ReturnsError() throws Exception {
        when(userService.existsByUsername("teacher.mai@gmail.com")).thenReturn(true);

        mockMvc.perform(post("/admin/teachers/new")
                        .param("username", "teacher.mai@gmail.com")
                        .param("name", "Nguyễn Thị Mai")
                        .param("email", "teacher.mai@gmail.com"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/teachers"))
                .andExpect(flash().attribute("error",
                        "Email / Tên đăng nhập 'teacher.mai@gmail.com' đã tồn tại trong hệ thống!"));
    }

    @Test
    @DisplayName("TC_CN3_06: POST /admin/teachers/new hợp lệ với password rỗng -> mặc định 123456 & tạo thành công")
    void testCreate_ValidWithDefaultPassword_SavesTeacherAndUser() throws Exception {
        when(userService.existsByUsername("gv.moi@gmail.com")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("encoded_123456");
        when(teacherService.save(any(Teacher.class))).thenAnswer(inv -> {
            Teacher t = inv.getArgument(0);
            t.setId(10);
            return t;
        });

        mockMvc.perform(post("/admin/teachers/new")
                        .param("username", "gv.moi@gmail.com")
                        .param("name", "Giáo Viên Mới")
                        .param("email", "gv.moi@gmail.com")
                        .param("phone", "0901234567")
                        .param("password", "")
                        .param("role", "ROLE_TEACHER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/teachers"))
                .andExpect(flash().attribute("success",
                        "Tạo tài khoản và hồ sơ mới cho 'Giáo Viên Mới' thành công!"));

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userService).save(userCaptor.capture());
        assertEquals("gv.moi@gmail.com", userCaptor.getValue().getUsername());
        assertEquals("encoded_123456", userCaptor.getValue().getPassword());
        assertEquals(RoleName.ROLE_TEACHER, userCaptor.getValue().getRole());
    }

    @Test
    @DisplayName("TC_CN3_07: POST /admin/teachers/edit/{id} hợp lệ -> cập nhật thông tin, mật khẩu mới và role")
    void testEdit_Valid_UpdatesTeacherAndUser() throws Exception {
        Teacher teacher = Teacher.builder().id(1).name("Tên Cũ").email("cu@gmail.com").phone("0900000000").build();
        User user = User.builder().id(1).username("teacher.mai@gmail.com").role(RoleName.ROLE_TEACHER).teacher(teacher).build();

        when(userService.findById(1)).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("newpass")).thenReturn("encoded_newpass");

        mockMvc.perform(post("/admin/teachers/edit/1")
                        .param("name", "Tên Mới")
                        .param("email", "moi@gmail.com")
                        .param("phone", "0988777666")
                        .param("password", "newpass")
                        .param("role", "ROLE_MANAGER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/teachers"))
                .andExpect(flash().attribute("success", "Cập nhật tài khoản 'Tên Mới' thành công!"));

        assertEquals("Tên Mới", teacher.getName());
        assertEquals("moi@gmail.com", teacher.getEmail());
        assertEquals(RoleName.ROLE_MANAGER, user.getRole());
        assertEquals("encoded_newpass", user.getPassword());
        verify(teacherService).save(teacher);
        verify(userService).save(user);
    }

    @Test
    @DisplayName("TC_CN3_08: POST /admin/teachers/edit/{id} với id không tồn tại -> flash error")
    void testEdit_NotFound_ReturnsError() throws Exception {
        when(userService.findById(999)).thenReturn(Optional.empty());

        mockMvc.perform(post("/admin/teachers/edit/999")
                        .param("name", "Tên Bất Kỳ")
                        .param("role", "ROLE_TEACHER"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/teachers"))
                .andExpect(flash().attribute("error", "Không tìm thấy tài khoản!"));
    }

    @Test
    @DisplayName("TC_CN3_09: POST /admin/teachers/delete/{id} thành công -> xóa cả User và Teacher")
    void testDelete_Success_DeletesUserAndTeacher() throws Exception {
        Teacher teacher = Teacher.builder().id(5).name("GV Test").build();
        User user = User.builder().id(5).username("gv.test@gmail.com").teacher(teacher).build();
        when(userService.findById(5)).thenReturn(Optional.of(user));

        mockMvc.perform(post("/admin/teachers/delete/5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/teachers"))
                .andExpect(flash().attribute("success", "Xóa tài khoản thành công!"));

        verify(userService).deleteById(5);
        verify(teacherService).deleteById(5);
    }

    @Test
    @DisplayName("TC_CN3_10: POST /admin/teachers/delete/{id} vướng ràng buộc khóa ngoại -> báo lỗi thân thiện")
    void testDelete_ConstraintViolation_ReturnsError() throws Exception {
        Teacher teacher = Teacher.builder().id(1).name("GV Mai").build();
        User user = User.builder().id(1).username("teacher.mai@gmail.com").teacher(teacher).build();
        when(userService.findById(1)).thenReturn(Optional.of(user));
        doThrow(new RuntimeException("FK constraint")).when(teacherService).deleteById(1);

        mockMvc.perform(post("/admin/teachers/delete/1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/teachers"))
                .andExpect(flash().attribute("error",
                        "Không thể xóa tài khoản này vì đã có dữ liệu giảng dạy/chấm công liên quan!"));
    }
}
