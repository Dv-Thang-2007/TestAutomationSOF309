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

import aka.admin.controller.AdminComplaintController;
import aka.config.CustomUserDetails;
import aka.model.Attendance;
import aka.model.Complaint;
import aka.model.RoleName;
import aka.model.Teacher;
import aka.model.User;
import aka.service.AttendanceService;
import aka.service.ComplaintService;
import aka.service.NotificationService;

@ExtendWith(MockitoExtension.class)
@DisplayName("CN8 - TeacherComplaint & AdminComplaint Unit Tests")
class ComplaintWorkflowControllerTest {

    @Mock
    private ComplaintService complaintService;

    @Mock
    private AttendanceService attendanceService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TeacherComplaintController teacherController;

    @InjectMocks
    private AdminComplaintController adminController;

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
    @DisplayName("TC_CN8_01: POST /teacher/complaints/new chưa liên kết Giáo viên -> flash error")
    void testSubmit_NoTeacher_RedirectsWithError() throws Exception {
        loginAs(null);

        teacherMockMvc.perform(post("/teacher/complaints/new")
                        .param("attendanceId", "10")
                        .param("content", "Thiếu tiết")
                        .param("expectedPeriods", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/complaints"))
                .andExpect(flash().attribute("error", "Tài khoản chưa liên kết với hồ sơ Giáo viên!"));
    }

    @Test
    @DisplayName("TC_CN8_02: POST /teacher/complaints/new expectedPeriods=11 (ngoài biên 1..10) -> lỗi validation")
    void testSubmit_ExpectedPeriodsOutOfRange_ReturnsValidationError() throws Exception {
        loginAs(teacherMai);

        teacherMockMvc.perform(post("/teacher/complaints/new")
                        .param("attendanceId", "10")
                        .param("content", "Cập nhật lại số tiết")
                        .param("expectedPeriods", "11"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/complaints/new"))
                .andExpect(flash().attribute("error", "Số tiết tối đa là 10!"));

        verify(complaintService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN8_03: POST /teacher/complaints/new buổi dạy đã khiếu nại trước đó -> chống trùng khiếu nại")
    void testSubmit_DuplicateComplaint_ReturnsError() throws Exception {
        loginAs(teacherMai);
        when(complaintService.existsByAttendanceId(10L)).thenReturn(true);

        teacherMockMvc.perform(post("/teacher/complaints/new")
                        .param("attendanceId", "10")
                        .param("content", "Tôi dạy 3 tiết nhưng hệ thống ghi 2 tiết")
                        .param("expectedPeriods", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/complaints"))
                .andExpect(flash().attribute("error",
                        "TRÙNG LỊCH KHIẾU NẠI: Buổi dạy này đã được gửi khiếu nại trước đó! Vui lòng không gửi lặp lại."));

        verify(complaintService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN8_04: POST /teacher/complaints/new hợp lệ -> lưu Complaint status=0 và thông báo Admin")
    void testSubmit_Valid_SavesComplaintAndNotifiesAdmin() throws Exception {
        loginAs(teacherMai);
        Attendance att = Attendance.builder()
                .id(10L)
                .date(LocalDate.of(2026, 11, 25))
                .teacher(teacherMai)
                .periods(2)
                .build();

        when(complaintService.existsByAttendanceId(10L)).thenReturn(false);
        when(attendanceService.findById(10L)).thenReturn(Optional.of(att));

        teacherMockMvc.perform(post("/teacher/complaints/new")
                        .param("attendanceId", "10")
                        .param("content", "Thực tế dạy 4 tiết tăng cường")
                        .param("expectedPeriods", "4"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/teacher/complaints"))
                .andExpect(flash().attribute("success", "Gửi khiếu nại thành công! Vui lòng chờ Admin xử lý."));

        ArgumentCaptor<Complaint> captor = ArgumentCaptor.forClass(Complaint.class);
        verify(complaintService).save(captor.capture());
        assertEquals(0, captor.getValue().getStatus());
        assertEquals(4, captor.getValue().getExpectedPeriods());
        verify(notificationService).notifyAdmin(contains("Nguyễn Thị Mai"), eq("/admin/complaints"));
    }

    @Test
    @DisplayName("TC_CN8_05: POST /admin/complaints/approve/{id} -> status=1, cập nhật periods & APPROVED cho Attendance")
    void testAdminApprove_UpdatesComplaintAndAttendance() throws Exception {
        Attendance att = Attendance.builder()
                .id(10L)
                .date(LocalDate.of(2026, 11, 25))
                .teacher(teacherMai)
                .periods(2)
                .status("PENDING")
                .build();
        Complaint complaint = Complaint.builder()
                .id(7)
                .attendance(att)
                .expectedPeriods(4)
                .status(0)
                .build();
        when(complaintService.findById(7)).thenReturn(Optional.of(complaint));

        adminMockMvc.perform(post("/admin/complaints/approve/7"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/complaints"));

        assertEquals(1, complaint.getStatus());
        assertEquals(4, att.getPeriods());
        assertEquals("APPROVED", att.getStatus());
        verify(complaintService).save(complaint);
        verify(attendanceService).save(att);
        verify(notificationService).notifyTeacher(eq(teacherMai), contains("PHÊ DUYỆT"), eq("/teacher/complaints"));
    }

    @Test
    @DisplayName("TC_CN8_06: POST /admin/complaints/reject/{id} -> status=2, giữ nguyên Attendance và thông báo GV")
    void testAdminReject_UpdatesComplaintStatusAndNotifiesTeacher() throws Exception {
        Attendance att = Attendance.builder()
                .id(10L)
                .date(LocalDate.of(2026, 11, 25))
                .teacher(teacherMai)
                .periods(2)
                .status("PENDING")
                .build();
        Complaint complaint = Complaint.builder()
                .id(8)
                .attendance(att)
                .expectedPeriods(4)
                .status(0)
                .build();
        when(complaintService.findById(8)).thenReturn(Optional.of(complaint));

        adminMockMvc.perform(post("/admin/complaints/reject/8"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/complaints"));

        assertEquals(2, complaint.getStatus());
        assertEquals(2, att.getPeriods());
        verify(complaintService).save(complaint);
        verify(attendanceService, never()).save(any());
        verify(notificationService).notifyTeacher(eq(teacherMai), contains("TỪ CHỐI"), eq("/teacher/complaints"));
    }
}
