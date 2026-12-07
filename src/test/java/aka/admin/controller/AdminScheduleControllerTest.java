package aka.admin.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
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

import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import aka.model.Schedule;
import aka.model.School;
import aka.model.SchoolClass;
import aka.model.Teacher;
import aka.service.NotificationService;
import aka.service.ScheduleService;
import aka.service.SchoolClassService;
import aka.service.SchoolService;
import aka.service.TeacherService;

@ExtendWith(MockitoExtension.class)
@DisplayName("CN5 - AdminScheduleController Unit Tests")
class AdminScheduleControllerTest {

    @Mock
    private ScheduleService scheduleService;

    @Mock
    private TeacherService teacherService;

    @Mock
    private SchoolService schoolService;

    @Mock
    private SchoolClassService schoolClassService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private AdminScheduleController controller;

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
    @DisplayName("TC_CN5_01: GET /admin/schedules -> trả về danh sách lịch dạy và dữ liệu dropdown")
    void testList_ReturnsScheduleListView() throws Exception {
        when(scheduleService.findAllByOrderByIdDesc()).thenReturn(List.of());
        when(teacherService.findAll()).thenReturn(List.of());
        when(schoolService.findAll()).thenReturn(List.of());
        when(schoolClassService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/admin/schedules"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/schedule/list"))
                .andExpect(model().attributeExists("schedules", "teachers", "schools", "classes"));
    }

    @Test
    @DisplayName("TC_CN5_02: POST /admin/schedules/new với periods ngoài biên [1..10] -> lỗi validation")
    void testCreate_PeriodsOutOfRange_ReturnsValidationError() throws Exception {
        mockMvc.perform(post("/admin/schedules/new")
                        .param("teacherId", "1")
                        .param("schoolId", "1")
                        .param("classId", "1")
                        .param("dayOfWeek", "2")
                        .param("session", "Ca 1")
                        .param("periods", "11"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schedules"))
                .andExpect(flash().attribute("error", "Số tiết chuẩn tối đa là 10!"));

        verify(scheduleService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN5_03: POST /admin/schedules/new trùng lịch Giáo viên -> báo lỗi TRÙNG LỊCH GIÁO VIÊN")
    void testCreate_TeacherConflict_ReturnsError() throws Exception {
        Teacher t = Teacher.builder().id(1).name("Nguyễn Thị Mai").build();
        when(scheduleService.existsByTeacherIdAndDayOfWeekAndSession(1, 2, "Ca 1")).thenReturn(true);
        when(teacherService.findById(1)).thenReturn(Optional.of(t));

        mockMvc.perform(post("/admin/schedules/new")
                        .param("teacherId", "1")
                        .param("schoolId", "1")
                        .param("classId", "2")
                        .param("dayOfWeek", "2")
                        .param("session", "Ca 1")
                        .param("periods", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schedules"))
                .andExpect(flash().attribute("error",
                        "TRÙNG LỊCH GIÁO VIÊN: Giáo viên 'Nguyễn Thị Mai' đã có ca dạy vào Thứ 2 (Ca 1)! Vui lòng chọn ca khác."));

        verify(scheduleService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN5_04: POST /admin/schedules/new trùng lịch Lớp học -> báo lỗi TRÙNG LỊCH LỚP HỌC")
    void testCreate_ClassConflict_ReturnsError() throws Exception {
        SchoolClass c = SchoolClass.builder().id(2).name("Lớp Chồi 1").build();
        when(scheduleService.existsByTeacherIdAndDayOfWeekAndSession(1, 3, "Ca 2")).thenReturn(false);
        when(scheduleService.existsBySchoolClassIdAndDayOfWeekAndSession(2, 3, "Ca 2")).thenReturn(true);
        when(schoolClassService.findById(2)).thenReturn(Optional.of(c));

        mockMvc.perform(post("/admin/schedules/new")
                        .param("teacherId", "1")
                        .param("schoolId", "1")
                        .param("classId", "2")
                        .param("dayOfWeek", "3")
                        .param("session", "Ca 2")
                        .param("periods", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schedules"))
                .andExpect(flash().attribute("error",
                        "TRÙNG LỊCH LỚP HỌC: Lớp 'Lớp Chồi 1' đã được xếp lịch dạy vào Thứ 3 (Ca 2)! Vui lòng chọn ca khác."));

        verify(scheduleService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN5_05: POST /admin/schedules/new hợp lệ với Ca 1 -> lưu thành công với giờ 08:00-09:30")
    void testCreate_Valid_SavesScheduleWithCorrectTime() throws Exception {
        Teacher t = Teacher.builder().id(1).name("Nguyễn Thị Mai").build();
        School s = School.builder().id(1).name("Mầm Non Hoa Mai").build();
        SchoolClass c = SchoolClass.builder().id(1).name("Lớp Chồi 1").build();

        when(scheduleService.existsByTeacherIdAndDayOfWeekAndSession(1, 2, "Ca 1")).thenReturn(false);
        when(scheduleService.existsBySchoolClassIdAndDayOfWeekAndSession(1, 2, "Ca 1")).thenReturn(false);
        when(teacherService.findById(1)).thenReturn(Optional.of(t));
        when(schoolService.findById(1)).thenReturn(Optional.of(s));
        when(schoolClassService.findById(1)).thenReturn(Optional.of(c));

        mockMvc.perform(post("/admin/schedules/new")
                        .param("teacherId", "1")
                        .param("schoolId", "1")
                        .param("classId", "1")
                        .param("dayOfWeek", "2")
                        .param("session", "Ca 1")
                        .param("periods", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schedules"))
                .andExpect(flash().attribute("success", "Tạo phân công lịch dạy mới thành công!"));

        ArgumentCaptor<Schedule> captor = ArgumentCaptor.forClass(Schedule.class);
        verify(scheduleService).save(captor.capture());
        assertEquals(LocalTime.of(8, 0), captor.getValue().getStartTime());
        assertEquals(LocalTime.of(9, 30), captor.getValue().getEndTime());
        assertEquals(2, captor.getValue().getPeriods());
    }

    @Test
    @DisplayName("TC_CN5_06: POST /admin/schedules/edit/{id} hợp lệ sang Ca 3 -> cập nhật giờ 14:00-15:30")
    void testUpdate_Valid_UpdatesSchedule() throws Exception {
        Teacher t = Teacher.builder().id(1).name("Nguyễn Thị Mai").build();
        School s = School.builder().id(1).name("Mầm Non Hoa Mai").build();
        SchoolClass c = SchoolClass.builder().id(1).name("Lớp Chồi 1").build();
        Schedule existing = Schedule.builder().id(10).teacher(t).school(s).schoolClass(c).dayOfWeek(2).session("Ca 1").periods(2).build();

        when(scheduleService.findById(10)).thenReturn(Optional.of(existing));
        when(scheduleService.existsByTeacherIdAndDayOfWeekAndSessionAndIdNot(1, 4, "Ca 3", 10)).thenReturn(false);
        when(scheduleService.existsBySchoolClassIdAndDayOfWeekAndSessionAndIdNot(1, 4, "Ca 3", 10)).thenReturn(false);
        when(teacherService.findById(1)).thenReturn(Optional.of(t));
        when(schoolService.findById(1)).thenReturn(Optional.of(s));
        when(schoolClassService.findById(1)).thenReturn(Optional.of(c));

        mockMvc.perform(post("/admin/schedules/edit/10")
                        .param("teacherId", "1")
                        .param("schoolId", "1")
                        .param("classId", "1")
                        .param("dayOfWeek", "4")
                        .param("session", "Ca 3")
                        .param("periods", "3"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schedules"))
                .andExpect(flash().attribute("success", "Cập nhật phân công lịch dạy thành công!"));

        assertEquals(4, existing.getDayOfWeek());
        assertEquals("Ca 3", existing.getSession());
        assertEquals(LocalTime.of(14, 0), existing.getStartTime());
        assertEquals(LocalTime.of(15, 30), existing.getEndTime());
        verify(scheduleService).save(existing);
    }

    @Test
    @DisplayName("TC_CN5_07: POST /admin/schedules/edit/{id} trùng lịch giáo viên với lịch khác -> báo lỗi")
    void testUpdate_TeacherConflict_ReturnsError() throws Exception {
        Teacher t = Teacher.builder().id(1).name("Nguyễn Thị Mai").build();
        Schedule existing = Schedule.builder().id(10).build();

        when(scheduleService.findById(10)).thenReturn(Optional.of(existing));
        when(scheduleService.existsByTeacherIdAndDayOfWeekAndSessionAndIdNot(1, 5, "Ca 4", 10)).thenReturn(true);
        when(teacherService.findById(1)).thenReturn(Optional.of(t));

        mockMvc.perform(post("/admin/schedules/edit/10")
                        .param("teacherId", "1")
                        .param("schoolId", "1")
                        .param("classId", "1")
                        .param("dayOfWeek", "5")
                        .param("session", "Ca 4")
                        .param("periods", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schedules"))
                .andExpect(flash().attribute("error",
                        "TRÙNG LỊCH GIÁO VIÊN: Giáo viên 'Nguyễn Thị Mai' đã có ca dạy vào Thứ 5 (Ca 4)!"));
    }

    @Test
    @DisplayName("TC_CN5_08: POST /admin/schedules/delete/{id} -> tồn tại xóa thành công, không tồn tại báo lỗi")
    void testDelete_FoundAndNotFound() throws Exception {
        when(scheduleService.existsById(10)).thenReturn(true);
        mockMvc.perform(post("/admin/schedules/delete/10"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schedules"))
                .andExpect(flash().attribute("success", "Xóa phân công lịch dạy thành công!"));
        verify(scheduleService).deleteById(10);

        when(scheduleService.existsById(99)).thenReturn(false);
        mockMvc.perform(post("/admin/schedules/delete/99"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schedules"))
                .andExpect(flash().attribute("error", "Không tìm thấy lịch dạy!"));
    }
}
