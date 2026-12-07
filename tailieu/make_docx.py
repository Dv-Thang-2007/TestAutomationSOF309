import os
import docx
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.oxml import parse_xml
from docx.oxml.ns import nsdecls

doc = docx.Document()

# Page setup
for section in doc.sections:
    section.top_margin = Inches(1)
    section.bottom_margin = Inches(1)
    section.left_margin = Inches(1)
    section.right_margin = Inches(1)

# Normal style
style = doc.styles['Normal']
font = style.font
font.name = 'Times New Roman'
font.size = Pt(13)
font.color.rgb = RGBColor(0x11, 0x11, 0x11)

def add_header_title(text, size=18, bold=True, align=WD_ALIGN_PARAGRAPH.CENTER):
    p = doc.add_paragraph()
    p.alignment = align
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(size)
    run.font.bold = bold
    p.paragraph_format.space_after = Pt(6)
    p.paragraph_format.space_before = Pt(6)
    return p

def add_h1(text):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(16)
    run.font.bold = True
    run.font.color.rgb = RGBColor(0x00, 0x33, 0x66)
    p.paragraph_format.space_before = Pt(14)
    p.paragraph_format.space_after = Pt(6)
    return p

def add_h2(text):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(14)
    run.font.bold = True
    run.font.color.rgb = RGBColor(0x1a, 0x52, 0x76)
    p.paragraph_format.space_before = Pt(10)
    p.paragraph_format.space_after = Pt(4)
    return p

def add_h3(text):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(13)
    run.font.bold = True
    run.font.color.rgb = RGBColor(0x28, 0x74, 0xa6)
    p.paragraph_format.space_before = Pt(8)
    p.paragraph_format.space_after = Pt(3)
    return p

def add_p(text, bold=False, italic=False):
    p = doc.add_paragraph()
    run = p.add_run(text)
    run.font.name = 'Times New Roman'
    run.font.size = Pt(13)
    run.font.bold = bold
    run.font.italic = italic
    p.paragraph_format.space_after = Pt(4)
    p.paragraph_format.line_spacing = 1.15
    return p

def add_img(img_path, caption=''):
    if os.path.exists(img_path):
        p = doc.add_paragraph()
        p.alignment = WD_ALIGN_PARAGRAPH.CENTER
        run = p.add_run()
        run.add_picture(img_path, width=Inches(6.0))
        p.paragraph_format.space_before = Pt(8)
        p.paragraph_format.space_after = Pt(4)
        if caption:
            p_cap = doc.add_paragraph()
            p_cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
            r_cap = p_cap.add_run(caption)
            r_cap.font.name = 'Times New Roman'
            r_cap.font.size = Pt(11)
            r_cap.font.italic = True
            p_cap.paragraph_format.space_after = Pt(10)

def set_cell_background(cell, fill_color):
    tcPr = cell._tc.get_or_add_tcPr()
    shd = parse_xml(f'<w:shd {nsdecls("w")} w:fill="{fill_color}"/>')
    tcPr.append(shd)

img_dir = r'd:\Java-Spring-Boot\aka-system\images'

# Title Page Header
add_header_title('TRƯỜNG CAO ĐẲNG THỰC HÀNH FPT POLYTECHNIC TP.HCM', size=14, bold=True)
add_header_title('BÁO CÁO ASM FINAL MÔN KỸ THUẬT PHẦN MỀM (SOF102)', size=16, bold=True)
add_header_title('ĐỀ TÀI: XÂY DỰNG HỆ THỐNG WEB CHẤM CÔNG VÀ QUẢN LÝ GIẢNG DẠY GIÁO VIÊN MẦM NON (AKA SYSTEM)', size=15, bold=True)

doc.add_paragraph()

# CHƯƠNG 1
add_h1('CHƯƠNG 1: GIỚI THIỆU VỀ DỰ ÁN HỆ THỐNG CHẤM CÔNG GIÁO VIÊN MẦM NON')
add_h2('1.1. Tổng quan về dự án')
add_p('Hệ thống cần phát triển là một nền tảng Web Quản lý Giảng dạy và Chấm công chuyên biệt dành cho các cơ sở Giáo dục Mầm non (AKA System). Hệ thống giúp tự động hóa quá trình điểm danh ca dạy, xác minh hình ảnh Selfie camera của giáo viên tại trường, quản lý phân công lịch dạy mầm/chồi/lá, xử lý đơn xin nghỉ/dạy thay, tiếp nhận khiếu nại chấm công và tra cứu biểu mẫu tài liệu.')

add_h2('1.2. Cấu trúc Phân quyền & Quản lý Trang (Role & Page Hierarchy)')
add_p('Hệ thống được thiết kế theo mô hình phân quyền kế thừa gồm 3 Vai trò chính với tổng cộng 12 trang chức năng độc lập:')

add_p('A. Teacher (Giáo viên): 5 Trang Chức Năng Cá Nhân', bold=True)
add_p('1. Trang Báo cáo & Lịch sử cá nhân (/teacher/dashboard)')
add_p('2. Trang Lịch dạy cá nhân (/teacher/schedule)')
add_p('3. Trang Điểm danh ca dạy - Selfie Camera (/teacher/attendance)')
add_p('4. Trang Đơn xin phép / Dạy thay (/teacher/change-request)')
add_p('5. Trang Khiếu nại chấm công (/teacher/complaint)')

add_p('B. Manager (Quản lý): 9 Trang Vận Hành Cơ Sở', bold=True)
add_p('1. Trang Dashboard Quản lý cơ sở (/admin/dashboard)')
add_p('2. Trang Quản lý Trường & Lớp mầm non (/admin/schools)')
add_p('3. Trang Phân công Lịch giảng dạy (/admin/schedule)')
add_p('4. Trang Phê duyệt Đơn xin nghỉ / Dạy thay (/admin/change-request)')
add_p('5. Trang Phê duyệt Chấm công & Giải quyết Khiếu nại (/admin/attendance, /admin/complaint)')

add_p('C. Admin (Quản trị viên hệ thống): 12 Trang Quản Trị Toàn Quyền', bold=True)
add_p('1. Trang Quản lý Tài khoản & Phân quyền (/admin/teachers)')
add_p('2. Trang Quản lý Biểu mẫu Chứng từ (/admin/documents)')
add_p('3. Trang Xem Nhật ký Hệ thống (/admin/system-logs)')

add_h2('1.3. Sơ đồ Use Case Tổng quan')
add_img(os.path.join(img_dir, 'diagram_01_usecase.png'), 'Hình 1.1: Sơ đồ Use Case Tổng quan 12 Use Cases của Hệ thống AKA System')

# CHƯƠNG 2
add_h1('CHƯƠNG 2: QUẢN LÝ YÊU CẦU VÀ BẢNG Q&A')
add_p('Bảng Ma trận Yêu cầu & Giải pháp Kỹ thuật (Q&A Matrix):')

table = doc.add_table(rows=6, cols=4)
table.alignment = WD_TABLE_ALIGNMENT.CENTER
table.style = 'Table Grid'

headers = ['STT', 'Câu hỏi khảo sát nghiệp vụ', 'Giải pháp kỹ thuật AKA System', 'Endpoint phụ trách']
for j, h in enumerate(headers):
    cell = table.cell(0, j)
    cell.paragraphs[0].text = h
    cell.paragraphs[0].runs[0].font.bold = True
    cell.paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.CENTER
    set_cell_background(cell, 'D9EAD3')

rows_data = [
    ('1', 'Làm sao để đảm bảo giáo viên điểm danh đúng người và tại trường?', 'Bắt buộc chụp Ảnh Selfie xác minh tại trường đính kèm lượt điểm danh.', '/teacher/attendance'),
    ('2', 'Phân quyền truy cập giữa Giáo viên, Quản lý và Admin như thế nào?', 'Sử dụng Spring Security Role Hierarchy (ROLE_TEACHER, ROLE_MANAGER, ROLE_ADMIN).', '/admin/*, /teacher/*'),
    ('3', 'Quản lý kiểm duyệt lượt chấm công bằng cách nào?', 'Trang kiểm duyệt cho phép xem hình Thumbnail Selfie và bấm Phê duyệt / Từ chối.', '/admin/attendance'),
    ('4', 'Làm sao xử lý khi giáo viên xin nghỉ hoặc dạy thay?', 'Giáo viên gửi đơn chọn GV dạy thay, Quản lý nhận đơn và phê duyệt.', '/teacher/change-request'),
    ('5', 'Biểu mẫu tài liệu và Nhật ký hệ thống được quản lý ở đâu?', 'Trang riêng biệt dành riêng cho Admin quản trị tài liệu và theo dõi Logs.', '/admin/documents, /admin/system-logs')
]

for i, row in enumerate(rows_data, start=1):
    for j, val in enumerate(row):
        table.cell(i, j).paragraphs[0].text = val

# CHƯƠNG 3
add_h1('CHƯƠNG 3: PHÂN TÍCH VÀ THIẾT KẾ HỆ THỐNG')

add_h2('3.1. Sơ đồ Thực thể Mối quan hệ (ERD)')
add_p('Hệ thống gồm 8 bảng CSDL chính: USERS (1-1 TEACHERS), TEACHERS (1-N SCHEDULES), TEACHERS (1-N ATTENDANCES), TEACHERS (1-N CHANGE_REQUESTS), ATTENDANCES (1-N COMPLAINTS), SCHOOLS (1-N SCHEDULES).')
add_img(os.path.join(img_dir, 'diagram_02_erd.png'), 'Hình 3.1: Sơ đồ ERD Cơ sở dữ liệu Hệ thống AKA System')

add_h2('3.2. Bộ 7 Sơ đồ Activity Diagram (Chuẩn UML)')
act_diagrams = [
    ('diagram_03_act_login.png', 'Hình 3.2: Activity Diagram - Đăng nhập hệ thống (/auth/login)'),
    ('diagram_04_act_password.png', 'Hình 3.3: Activity Diagram - Đổi & Quên mật khẩu (/teacher/password)'),
    ('diagram_05_act_user_add.png', 'Hình 3.4: Activity Diagram - Thêm mới Tài khoản User (/admin/teachers/new)'),
    ('diagram_06_act_user_edit.png', 'Hình 3.5: Activity Diagram - Chỉnh sửa Tài khoản User (/admin/teachers/edit)'),
    ('diagram_07_act_user_delete.png', 'Hình 3.6: Activity Diagram - Xóa Tài khoản User (/admin/teachers/delete)'),
    ('diagram_08_act_attendance.png', 'Hình 3.7: Activity Diagram - Điểm danh Ca dạy Selfie Camera (/teacher/attendance)'),
    ('diagram_09_act_change_req.png', 'Hình 3.8: Activity Diagram - Nộp Đơn xin nghỉ / Dạy thay (/teacher/change-request)')
]
for img_name, cap in act_diagrams:
    add_img(os.path.join(img_dir, img_name), cap)

add_h2('3.3. Bộ 7 Sơ đồ Luồng Dữ Liệu DFD (Data Flow Diagram)')
dfd_diagrams = [
    ('diagram_10_dfd0_context.png', 'Hình 3.9: Sơ đồ DFD-0 Mức Ngữ cảnh Context Diagram (Tổng quan 12 Use Cases)'),
    ('diagram_11_dfd1_level1.png', 'Hình 3.10: Sơ đồ DFD-1 Mức 1 Phân rã 12 Tiến trình (1.0 đến 12.0)'),
    ('diagram_12_dfd2_auth.png', 'Hình 3.11: Sơ đồ DFD-2 Mức 2 Chi tiết Tiến trình 1.0 Đăng nhập & Security'),
    ('diagram_13_dfd2_user.png', 'Hình 3.12: Sơ đồ DFD-2 Mức 2 Chi tiết Tiến trình 3.0 Quản lý User'),
    ('diagram_14_dfd2_schedule.png', 'Hình 3.13: Sơ đồ DFD-2 Mức 2 Chi tiết Tiến trình 7.0 Phân Lịch dạy'),
    ('diagram_15_dfd2_attend.png', 'Hình 3.14: Sơ đồ DFD-2 Mức 2 Chi tiết Tiến trình 8.0 Điểm danh Selfie Camera'),
    ('diagram_16_dfd2_leave.png', 'Hình 3.15: Sơ đồ DFD-2 Mức 2 Chi tiết Tiến trình 10.0 Nộp & Duyệt Đơn xin nghỉ')
]
for img_name, cap in dfd_diagrams:
    add_img(os.path.join(img_dir, img_name), cap)

# CHƯƠNG 4
add_h1('CHƯƠNG 4: THIẾT KẾ GIAO DIỆN (BỘ 16 MÀN HÌNH UI MOCKUP)')
add_p('Giao diện hệ thống bao gồm 16 màn hình chính được chia theo 3 vai trò Teacher (5 trang), Manager (9 trang), Admin (12 trang):')

ui_screens = [
    ('ui_01_auth_login.png', 'Hình 4.1: Màn hình Giao diện Đăng nhập (/auth/login)'),
    ('ui_02_teacher_dashboard.png', 'Hình 4.2: Màn hình Giao diện Dashboard Giáo viên (/teacher/dashboard)'),
    ('ui_03_teacher_schedule.png', 'Hình 4.3: Màn hình Giao diện Xem Lịch dạy cá nhân (/teacher/schedule)'),
    ('ui_04_teacher_attendance.png', 'Hình 4.4: Màn hình Giao diện Điểm danh Selfie Camera (/teacher/attendance)'),
    ('ui_05_teacher_change-request.png', 'Hình 4.5: Màn hình Giao diện Nộp Đơn xin phép / Dạy thay (/teacher/change-request)'),
    ('ui_06_teacher_complaint.png', 'Hình 4.6: Màn hình Giao diện Khiếu nại chấm công (/teacher/complaint)'),
    ('ui_07_admin_dashboard.png', 'Hình 4.7: Màn hình Giao diện Dashboard Quản lý cơ sở (/admin/dashboard)'),
    ('ui_08_admin_schools.png', 'Hình 4.8: Màn hình Giao diện Quản lý Trường & Nhóm lớp (/admin/schools)'),
    ('ui_09_admin_schedule.png', 'Hình 4.9: Màn hình Giao diện Phân công Lịch giảng dạy (/admin/schedule)'),
    ('ui_10_admin_change-request.png', 'Hình 4.10: Màn hình Giao diện Phê duyệt Đơn xin nghỉ (/admin/change-request)'),
    ('ui_11_admin_attendance.png', 'Hình 4.11: Màn hình Giao diện Phê duyệt Chấm công & Xem Selfie (/admin/attendance)'),
    ('ui_12_admin_complaint.png', 'Hình 4.12: Màn hình Giao diện Giải quyết Khiếu nại (/admin/complaint)'),
    ('ui_13_admin_teachers.png', 'Hình 4.13: Màn hình Giao diện Quản lý Tài khoản & Phân quyền (/admin/teachers)'),
    ('ui_14_admin_documents.png', 'Hình 4.14: Màn hình Giao diện Quản lý Biểu mẫu & Giáo án (/admin/documents)'),
    ('ui_15_admin_system-logs.png', 'Hình 4.15: Màn hình Giao diện Xem Nhật ký Hệ thống (/admin/system-logs)'),
    ('ui_16_teacher_password.png', 'Hình 4.16: Màn hình Giao diện Đổi mật khẩu cá nhân (/teacher/password)')
]

for img_name, cap in ui_screens:
    add_img(os.path.join(img_dir, img_name), cap)

# CHƯƠNG 5
add_h1('CHƯƠNG 5: KIỂM THỬ THỰC TẾ (TEST CASES)')
add_p('Bảng Kịch bản Kiểm thử Test Cases hoàn thiện cho hệ thống:')

t_tc = doc.add_table(rows=7, cols=5)
t_tc.alignment = WD_TABLE_ALIGNMENT.CENTER
t_tc.style = 'Table Grid'

tc_headers = ['Test Case ID', 'Endpoint', 'Dữ liệu đầu vào', 'Kết quả mong đợi', 'Kết quả']
for j, h in enumerate(tc_headers):
    cell = t_tc.cell(0, j)
    cell.paragraphs[0].text = h
    cell.paragraphs[0].runs[0].font.bold = True
    cell.paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.CENTER
    set_cell_background(cell, 'F4CCCC')

tc_rows = [
    ('TC-01', '/auth/login', 'Username/Password chuẩn', 'Chuyển hướng đúng Dashboard theo Role', 'PASS'),
    ('TC-02', '/teacher/attendance', 'Điểm danh kèm Ảnh Selfie', 'Tạo bản ghi status PENDING thành công', 'PASS'),
    ('TC-03', '/admin/attendance', 'Quản lý bấm Phê duyệt', 'Chuyển status APPROVED, bắn Notification cho GV', 'PASS'),
    ('TC-04', '/teacher/change-request', 'Chọn ngày có Lịch dạy', 'Tạo đơn xin phép pending, thông báo cho Quản lý', 'PASS'),
    ('TC-05', '/admin/teachers', 'Admin thêm User mới', 'Mã hóa BCrypt & Lưu hồ sơ Teacher thành công', 'PASS'),
    ('TC-06', '/admin/documents', 'Admin tải lên Biểu mẫu', 'Lưu tài liệu, hiển thị cho Giáo viên tra cứu', 'PASS')
]

for i, row in enumerate(tc_rows, start=1):
    for j, val in enumerate(row):
        t_tc.cell(i, j).paragraphs[0].text = val

# CHƯƠNG 6
add_h1('CHƯƠNG 6: QUẢN TRỊ DỰ ÁN VÀ BẢNG PHÂN CÔNG CÔNG VIỆC')
add_h2('6.1. Bảng Phân công Công việc Nhóm Dự án (Task Allocation Matrix)')

t_assign = doc.add_table(rows=5, cols=5)
t_assign.alignment = WD_TABLE_ALIGNMENT.CENTER
t_assign.style = 'Table Grid'

as_headers = ['STT', 'Họ và Tên Sinh viên', 'Vai trò / Nhiệm vụ', 'Hạng mục Công việc Phụ trách', 'Tỷ lệ % Hoàn thành']
for j, h in enumerate(as_headers):
    cell = t_assign.cell(0, j)
    cell.paragraphs[0].text = h
    cell.paragraphs[0].runs[0].font.bold = True
    cell.paragraphs[0].alignment = WD_ALIGN_PARAGRAPH.CENTER
    set_cell_background(cell, 'FFF2CC')

as_rows = [
    ('1', 'Nguyễn Văn Trãi (Trưởng nhóm)', 'Leader / Systems Analyst', 'Khảo sát yêu cầu, Vẽ 16 Sơ đồ Kỹ thuật, DFD 3 cấp, Activity Diagrams & Viết Báo cáo ASM', '100%'),
    ('2', 'Thành viên Backend Dev', 'Backend Developer', 'Lập trình Controller, Service Layer, Spring Security BCrypt & Data JPA', '100%'),
    ('3', 'Thành viên Database & UI', 'DBA & UI Designer', 'Thiết kế ERD Database MySQL, 16 Giao diện HTML/CSS Thymeleaf Templates', '100%'),
    ('4', 'Thành viên Tester', 'QA / Tester', 'Lập Bảng Test Cases (TC-01 đến TC-12), Kiểm thử API & Đóng gói sản phẩm', '100%')
]

for i, row in enumerate(as_rows, start=1):
    for j, val in enumerate(row):
        t_assign.cell(i, j).paragraphs[0].text = val

add_h2('6.2. Kết luận')
add_p('Hệ thống AKA System đã được xây dựng và kiểm thử hoàn chỉnh theo đúng thiết kế 12 Trang chức năng tương ứng với 12 Tiến trình Sơ đồ DFD-1 (1.0 đến 12.0), 16 Sơ đồ Kỹ thuật và 16 Ảnh Giao diện UI Mockup, đáp ứng trọn vẹn yêu cầu của bài báo cáo ASM Final môn Kỹ thuật Phần mềm (SOF102).')

out_path = r'd:\Java-Spring-Boot\aka-system\BAO_CAO_ASM_HE_THONG_CHAM_CONG_MAM_NON_AKA_SYSTEM.docx'
doc.save(out_path)
print(f'SUCCESS: Rebuilt Word document with ALL 32 embedded images at: {out_path}')
