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

import aka.model.School;
import aka.model.SchoolClass;
import aka.service.SchoolClassService;
import aka.service.SchoolService;

@ExtendWith(MockitoExtension.class)
@DisplayName("CN4 - AdminSchoolController Unit Tests")
class AdminSchoolControllerTest {

    @Mock
    private SchoolService schoolService;

    @Mock
    private SchoolClassService schoolClassService;

    @InjectMocks
    private AdminSchoolController controller;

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
    @DisplayName("TC_CN4_01: GET /admin/schools -> trả về view danh sách trường và lớp")
    void testList_ReturnsViewWithSchoolsAndClasses() throws Exception {
        when(schoolService.findAll()).thenReturn(List.of(School.builder().id(1).name("Mầm Non Hoa Mai").build()));
        when(schoolClassService.findAll()).thenReturn(List.of(SchoolClass.builder().id(1).name("Lớp Chồi 1").build()));

        mockMvc.perform(get("/admin/schools"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/school/list"))
                .andExpect(model().attributeExists("schools", "classes"));
    }

    @Test
    @DisplayName("TC_CN4_02: POST /admin/schools/new để trống tên trường -> lỗi validation")
    void testCreateSchool_BlankName_ReturnsError() throws Exception {
        mockMvc.perform(post("/admin/schools/new")
                        .param("name", "  ")
                        .param("address", "Quận 1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schools"))
                .andExpect(flash().attribute("error", "Tên Trường Mầm Non không được để trống!"));

        verify(schoolService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN4_03: POST /admin/schools/new hợp lệ -> lưu trường mới thành công")
    void testCreateSchool_Valid_SavesSchool() throws Exception {
        mockMvc.perform(post("/admin/schools/new")
                        .param("name", "Mầm Non Ánh Dương")
                        .param("address", "Quận 7, TP.HCM")
                        .param("contactPerson", "Cô Lan")
                        .param("phone", "0911222333"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schools"))
                .andExpect(flash().attribute("success", "Thêm trường mầm non mới thành công!"));

        ArgumentCaptor<School> captor = ArgumentCaptor.forClass(School.class);
        verify(schoolService).save(captor.capture());
        assertEquals("Mầm Non Ánh Dương", captor.getValue().getName());
    }

    @Test
    @DisplayName("TC_CN4_04: POST /admin/classes/new studentCount=0 (Boundary) -> lỗi validation")
    void testCreateClass_StudentCountZero_ReturnsValidationError() throws Exception {
        mockMvc.perform(post("/admin/classes/new")
                        .param("schoolId", "1")
                        .param("name", "Lớp Mầm 1")
                        .param("studentCount", "0")
                        .param("standardPeriods", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schools"))
                .andExpect(flash().attribute("error", "Sĩ số học sinh phải lớn hơn 0!"));

        verify(schoolClassService, never()).save(any());
    }

    @Test
    @DisplayName("TC_CN4_05: POST /admin/classes/new với schoolId không tồn tại -> flash error")
    void testCreateClass_SchoolNotFound_ReturnsError() throws Exception {
        when(schoolService.findById(99)).thenReturn(Optional.empty());

        mockMvc.perform(post("/admin/classes/new")
                        .param("schoolId", "99")
                        .param("name", "Lớp Mầm 1")
                        .param("studentCount", "25")
                        .param("standardPeriods", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schools"))
                .andExpect(flash().attribute("error", "Không tìm thấy Trường mầm non đã chọn!"));
    }

    @Test
    @DisplayName("TC_CN4_06: POST /admin/classes/new hợp lệ -> lưu lớp học mới thành công")
    void testCreateClass_Valid_SavesClass() throws Exception {
        School school = School.builder().id(1).name("Mầm Non Hoa Mai").build();
        when(schoolService.findById(1)).thenReturn(Optional.of(school));

        mockMvc.perform(post("/admin/classes/new")
                        .param("schoolId", "1")
                        .param("name", "Lớp Lá 2")
                        .param("studentCount", "30")
                        .param("standardPeriods", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/admin/schools"))
                .andExpect(flash().attribute("success", "Thêm lớp học mới thành công!"));

        ArgumentCaptor<SchoolClass> captor = ArgumentCaptor.forClass(SchoolClass.class);
        verify(schoolClassService).save(captor.capture());
        assertEquals("Lớp Lá 2", captor.getValue().getName());
        assertEquals(30, captor.getValue().getStudentCount());
    }
}
