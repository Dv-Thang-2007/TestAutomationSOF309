package aka.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import aka.admin.controller.AdminAttendanceController;
import aka.config.CustomUserDetails;
import aka.model.Attendance;
import aka.model.RoleName;
import aka.model.Schedule;
import aka.model.School;
import aka.model.SchoolClass;
import aka.model.Teacher;
import aka.model.User;
import aka.service.AttendanceService;
import aka.service.CloudinaryService;
import aka.service.NotificationService;
import aka.service.ScheduleService;
import aka.service.SchoolClassService;
import aka.service.SchoolService;

@ExtendWith(MockitoExtension.class)
@DisplayName("CN6 - TeacherAttendance & AdminAttendance Unit Tests")
class AttendanceWorkflowControllerTest {

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private SchoolService schoolService;

    @Mock
    private SchoolClassService schoolClassService;

    @Mock
    private ScheduleService scheduleService;

    @Mock
    private CloudinaryService cloudinaryService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TeacherAttendanceController teacherController;

    @InjectMocks
    private AdminAttendanceController adminController;

    private MockMvc teacherMockMvc;
    private MockMvc adminMockMvc;

    private Teacher teacherMai;

    private InternalResourceViewResolver createViewResolver() {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/templates/");
        viewResolver.setSuffix(".html");
        return viewResolver;
    }

    @BeforeEach
    void setUp() {
        teacherMockMvc = MockMvcBuilders.standaloneSetup(teacherController)
                .setViewResolvers(createViewResolver())
                .build();
        adminMockMvc = MockMvcBuilders.standaloneSetup(adminController)
                .setViewResolvers(createViewResolver())
                .build();

        teacherMai = Teacher.builder().id(1).name("Nguyễn Thị Mai").email("mainguyen@gmail.com").build();
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private void loginAs(Teacher teacher) {
        User user = User.builder()
                .id(1)
                .username("teacher.mai@gmail.com")
                .password("123456")
                .role(RoleName.ROLE_TEACHER)
                .enabled(true)
                .teacher(teacher)
                .build();
        CustomUserDetails details = new CustomUserDetails(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities())
        );
    }

    @Test
    @DisplayName("TC_CN6_01: POST /teacher/attendance/new khi chưa liên kết hồ sơ Giáo viên -> báo lỗi")
    void testSubmit_NoTeacherProfile_ReturnsError() throws Exception {
        loginAs(null);
        MockMultipartFile file = new MockMultipartFile("selfieFile", "selfie.jpg", "image/jpeg", "img".getBytes());

        teacherMockMvc.perform(multipart("/teacher/attendance/new")
                        .file(file)
                        .param("schoolId", "1")
                        .param("classId", "1")
                        .param("session", "Ca 1")
                        .param("periods", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher/attendance/form"))
                .andExpect(model().attribute("error", "Tài khoản của bạn chưa liên kết với hồ sơ Giáo viên!"));
    }

    @Test
    @DisplayName("TC_CN6_02: POST /teacher/attendance/new thiếu ảnh selfie (file rỗng) -> báo lỗi")
    void testSubmit_EmptySelfieFile_ReturnsError() throws Exception {
        loginAs(teacherMai);
        when(scheduleService.findByTeacherIdOrderByDayOfWeekAsc(1)).thenReturn(List.of());
        MockMultipartFile emptyFile = new MockMultipartFile("selfieFile", "", "application/octet-stream", new byte[0]);

        teacherMockMvc.perform(multipart("/teacher/attendance/new")
                        .file(emptyFile)
                        .param("schoolId", "1")
                        .param("classId", "1")
                        .param("session", "Ca 1")
                        .param("periods", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher/attendance/form"))
                .andExpect(model().attribute("error", "Vui lòng đính kèm ảnh xác minh điểm danh!"));
    }

    @Test
    @DisplayName("TC_CN6_03: POST /teacher/attendance/new không có lịch phân công khớp -> báo lỗi")
    void testSubmit_NoMatchingSchedule_ReturnsError() throws Exception {
        loginAs(teacherMai);
        when(scheduleService.findByTeacherIdOrderByDayOfWeekAsc(1)).thenReturn(List.of());
        MockMultipartFile file = new MockMultipartFile("selfieFile", "selfie.jpg", "image/jpeg", "img".getBytes());

        teacherMockMvc.perform(multipart("/teacher/attendance/new")
                        .file(file)
                        .param("schoolId", "1")
                        .param("classId", "1")
                        .param("session", "Ca 1")
                        .param("periods", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher/attendance/form"))
                .andExpect(model().attribute("error",
                        "Bạn không có lịch giảng dạy được phân công cho Trường, Lớp và Ca dạy này!"));
    }

    @Test
    @DisplayName("TC_CN6_04: POST /teacher/attendance/new ca dạy đã điểm danh hôm nay -> chống điểm danh trùng")
    void testSubmit_AlreadyAttendedToday_ReturnsError() throws Exception {
        loginAs(teacherMai);
        School school = School.builder().id(1).name("Hoa Mai").build();
        SchoolClass schoolClass = SchoolClass.builder().id(1).name("Chồi 1").build();
        Schedule matched = Schedule.builder().id(10).teacher(teacherMai).school(school).schoolClass(schoolClass).session("Ca 1").build();

        when(scheduleService.findByTeacherIdOrderByDayOfWeekAsc(1)).thenReturn(List.of(matched));
        when(attendanceService.existsByTeacherIdAndSchoolIdAndSchoolClassIdAndSessionAndDate(
                1, 1, 1, "Ca 1", LocalDate.now())).thenReturn(true);

        MockMultipartFile file = new MockMultipartFile("selfieFile", "selfie.jpg", "image/jpeg", "img".getBytes());

        teacherMockMvc.perform(multipart("/teacher/attendance/new")
                        .file(file)
                        .param("schoolId", "1")
                        .param("classId", "1")
                        .param("session", "Ca 1")
                        .param("periods", "2"))
                .andExpect(status().isOk())
                .andExpect(view().name("teacher/attendance/form"))
                .andExpect(model().attribute("error", "Ca dạy này đã được điểm danh trong ngày hôm nay rồi!"));

        verify(attendanceService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN6_05: POST /teacher/attendance/new hợp lệ -> upload ảnh và lưu trạng thái PENDING")
    void testSubmit_Valid_SavesPendingAttendance() throws Exception {
        loginAs(teacherMai);
        School school = School.builder().id(1).name("Hoa Mai").build();
        SchoolClass schoolClass = SchoolClass.builder().id(1).name("Chồi 1").build();
        Schedule matched = Schedule.builder().id(10).teacher(teacherMai).school(school).schoolClass(schoolClass).session("Ca 1").build();

        when(scheduleService.findByTeacherIdOrderByDayOfWeekAsc(1)).thenReturn(List.of(matched));
        when(attendanceService.existsByTeacherIdAndSchoolIdAndSchoolClassIdAndSessionAndDate(
                1, 1, 1, "Ca 1", LocalDate.now())).thenReturn(false);
        when(cloudinaryService.uploadImage(any(), eq("attendance"))).thenReturn("https://cdn.example.com/selfie.jpg");
        when(schoolService.findById(1)).thenReturn(Optional.of(school));
        when(schoolClassService.findById(1)).thenReturn(Optional.of(schoolClass));

        MockMultipartFile file = new MockMultipartFile("selfieFile", "selfie.jpg", "image/jpeg", "img".getBytes());

        teacherMockMvc.perform(multipart("/teacher/attendance/new")
                        .file(file)
                        .param("schoolId", "1")
                        .param("classId", "1")
                        .param("session", "Ca 1")
                        .param("periods", "2")
                        .param("notes", "Dạy đủ sĩ số"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/attendance"));

        ArgumentCaptor<Attendance> captor = ArgumentCaptor.forClass(Attendance.class);
        verify(attendanceService).save(captor.capture());
        assertEquals("PENDING", captor.getValue().getStatus());
        assertEquals("https://cdn.example.com/selfie.jpg", captor.getValue().getSelfieImage());
        assertEquals(2, captor.getValue().getPeriods());
    }

    @Test
    @DisplayName("TC_CN6_06: POST /admin/attendances/approve/{id} -> chuyển status APPROVED và thông báo GV")
    void testAdminApprove_UpdatesStatusAndNotifiesTeacher() throws Exception {
        Attendance att = Attendance.builder()
                .id(100L)
                .date(LocalDate.of(2026, 11, 25))
                .session("Ca 1")
                .teacher(teacherMai)
                .status("PENDING")
                .build();
        when(attendanceService.findById(100L)).thenReturn(Optional.of(att));

        adminMockMvc.perform(post("/admin/attendances/approve/100"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/attendances"));

        assertEquals("APPROVED", att.getStatus());
        verify(attendanceService).save(att);
        verify(notificationService).notifyTeacher(eq(teacherMai), contains("PHÊ DUYỆT"), eq("/teacher/dashboard"));
    }

    @Test
    @DisplayName("TC_CN6_07: POST /admin/attendances/reject/{id} -> chuyển status REJECTED và thông báo GV")
    void testAdminReject_UpdatesStatusAndNotifiesTeacher() throws Exception {
        Attendance att = Attendance.builder()
                .id(101L)
                .date(LocalDate.of(2026, 11, 25))
                .session("Ca 2")
                .teacher(teacherMai)
                .status("PENDING")
                .build();
        when(attendanceService.findById(101L)).thenReturn(Optional.of(att));

        adminMockMvc.perform(post("/admin/attendances/reject/101"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/attendances"));

        assertEquals("REJECTED", att.getStatus());
        verify(attendanceService).save(att);
        verify(notificationService).notifyTeacher(eq(teacherMai), contains("TỪ CHỐI"), eq("/teacher/dashboard"));
    }
}
