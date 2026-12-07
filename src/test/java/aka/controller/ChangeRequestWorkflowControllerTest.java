package aka.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import aka.admin.controller.AdminChangeRequestController;
import aka.config.CustomUserDetails;
import aka.model.ChangeRequest;
import aka.model.RoleName;
import aka.model.Schedule;
import aka.model.Teacher;
import aka.model.User;
import aka.service.ChangeRequestService;
import aka.service.NotificationService;
import aka.service.ScheduleService;
import aka.service.SchoolService;
import aka.service.TeacherService;

@ExtendWith(MockitoExtension.class)
@DisplayName("CN7 - TeacherChangeRequest & AdminChangeRequest Unit Tests")
class ChangeRequestWorkflowControllerTest {

    @Mock
    private ChangeRequestService changeRequestService;

    @Mock
    private SchoolService schoolService;

    @Mock
    private TeacherService teacherService;

    @Mock
    private ScheduleService scheduleService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TeacherChangeRequestController teacherController;

    @InjectMocks
    private AdminChangeRequestController adminController;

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
    @DisplayName("TC_CN7_01: POST /teacher/change-requests/new chưa liên kết Giáo viên -> flash error")
    void testSubmit_NoTeacher_RedirectsWithError() throws Exception {
        loginAs(null);

        teacherMockMvc.perform(post("/teacher/change-requests/new")
                        .param("requestType", "LEAVE")
                        .param("session", "Ca 1")
                        .param("reason", "Nghỉ ốm"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/change-requests"))
                .andExpect(flash().attribute("error", "Tài khoản chưa liên kết với hồ sơ Giáo viên!"));
    }

    @Test
    @DisplayName("TC_CN7_02: POST /teacher/change-requests/new để trống lý do -> lỗi validation")
    void testSubmit_BlankReason_ReturnsValidationError() throws Exception {
        loginAs(teacherMai);

        teacherMockMvc.perform(post("/teacher/change-requests/new")
                        .param("requestType", "LEAVE")
                        .param("session", "Ca 1")
                        .param("reason", ""))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/change-requests/new"))
                .andExpect(flash().attribute("error", "Vui lòng nhập lý do chi tiết!"));

        verify(changeRequestService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN7_03: POST /teacher/change-requests/new vào ngày/ca không có lịch phân công -> báo lỗi KHÔNG CÓ LỊCH DẠY")
    void testSubmit_NoAssignedSchedule_ReturnsError() throws Exception {
        loginAs(teacherMai);
        // 2026-11-25 là Thứ 4 (dayOfWeek = 4)
        when(scheduleService.existsByTeacherIdAndSchoolIdAndDayOfWeekAndSession(1, 1, 4, "Ca 1")).thenReturn(false);

        teacherMockMvc.perform(post("/teacher/change-requests/new")
                        .param("requestType", "LEAVE")
                        .param("schoolId", "1")
                        .param("date", "2026-11-25")
                        .param("session", "Ca 1")
                        .param("reason", "Xin nghỉ phép cá nhân"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/change-requests"))
                .andExpect(flash().attribute("error",
                        "KHÔNG CÓ LỊCH DẠY: Bạn không có ca dạy nào được phân công vào Thứ 4 (Ca 1)! Không thể gửi yêu cầu xin nghỉ."));

        verify(changeRequestService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN7_04: POST /teacher/change-requests/new hợp lệ -> lưu trạng thái pending & bắn thông báo Admin")
    void testSubmit_Valid_SavesPendingRequestAndNotifiesAdmin() throws Exception {
        loginAs(teacherMai);
        Schedule matched = Schedule.builder().id(10).dayOfWeek(4).session("Ca 1").teacher(teacherMai).build();

        when(scheduleService.existsByTeacherIdAndSchoolIdAndDayOfWeekAndSession(1, 1, 4, "Ca 1")).thenReturn(true);
        when(scheduleService.findByTeacherIdOrderByDayOfWeekAsc(1)).thenReturn(List.of(matched));

        teacherMockMvc.perform(post("/teacher/change-requests/new")
                        .param("requestType", "LEAVE")
                        .param("schoolId", "1")
                        .param("date", "2026-11-25")
                        .param("session", "Ca 1")
                        .param("reason", "Xin nghỉ có việc gia đình"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/change-requests"))
                .andExpect(flash().attribute("success",
                        "Gửi đơn xin nghỉ / đổi ca thành công! Vui lòng chờ Admin phê duyệt."));

        ArgumentCaptor<ChangeRequest> captor = ArgumentCaptor.forClass(ChangeRequest.class);
        verify(changeRequestService).save(captor.capture());
        assertEquals("pending", captor.getValue().getStatus());
        assertEquals(matched, captor.getValue().getSchedule());
        verify(notificationService).notifyAdmin(contains("Nguyễn Thị Mai"), eq("/admin/change-requests"));
    }

    @Test
    @DisplayName("TC_CN7_05: POST /admin/change-requests/approve/{id} -> đổi status approved và thông báo GV")
    void testAdminApprove_UpdatesStatusAndNotifiesTeacher() throws Exception {
        ChangeRequest cr = ChangeRequest.builder()
                .id(5)
                .teacher(teacherMai)
                .date(LocalDate.of(2026, 11, 25))
                .status("pending")
                .build();
        when(changeRequestService.findById(5)).thenReturn(Optional.of(cr));

        adminMockMvc.perform(post("/admin/change-requests/approve/5"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/change-requests"));

        assertEquals("approved", cr.getStatus());
        verify(changeRequestService).save(cr);
        verify(notificationService).notifyTeacher(eq(teacherMai), contains("PHÊ DUYỆT"), eq("/teacher/change-requests"));
    }

    @Test
    @DisplayName("TC_CN7_06: POST /admin/change-requests/reject/{id} -> đổi status rejected và thông báo GV")
    void testAdminReject_UpdatesStatusAndNotifiesTeacher() throws Exception {
        ChangeRequest cr = ChangeRequest.builder()
                .id(6)
                .teacher(teacherMai)
                .date(LocalDate.of(2026, 11, 25))
                .status("pending")
                .build();
        when(changeRequestService.findById(6)).thenReturn(Optional.of(cr));

        adminMockMvc.perform(post("/admin/change-requests/reject/6"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/change-requests"));

        assertEquals("rejected", cr.getStatus());
        verify(changeRequestService).save(cr);
        verify(notificationService).notifyTeacher(eq(teacherMai), contains("TỪ CHỐI"), eq("/teacher/change-requests"));
    }
}
