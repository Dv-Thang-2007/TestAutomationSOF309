import os
from PIL import Image, ImageDraw, ImageFont

img_dir = r'd:\Java-Spring-Boot\aka-system\images'
os.makedirs(img_dir, exist_ok=True)

def create_base_canvas(title_text, subtitle_text='HỆ THỐNG AKA SYSTEM - CHẤM CÔNG GIÁO VIÊN MẦM NON'):
    width, height = 1200, 675
    img = Image.new('RGB', (width, height), color=(255, 255, 255))
    draw = ImageDraw.Draw(img)
    
    # Outer frame
    draw.rectangle([15, 15, width - 15, height - 15], outline=(37, 99, 235), width=3)
    draw.rectangle([25, 25, width - 25, 80], fill=(239, 246, 255), outline=(191, 219, 254), width=1)
    
    try:
        font_title = ImageFont.truetype('arial.ttf', 22)
        font_sub = ImageFont.truetype('arial.ttf', 14)
        font_body = ImageFont.truetype('arial.ttf', 14)
        font_bold = ImageFont.truetype('arialbd.ttf', 15)
    except:
        font_title = font_sub = font_body = font_bold = ImageFont.load_default()
        
    draw.text((40, 35), title_text, fill=(30, 58, 138), font=font_title)
    draw.text((40, 60), subtitle_text, fill=(37, 99, 235), font=font_sub)
    
    return img, draw, font_title, font_sub, font_body, font_bold

def draw_rounded_rect(draw, box, fill, outline, width=2, radius=10):
    x1, y1, x2, y2 = box
    draw.rounded_rectangle([x1, y1, x2, y2], radius=radius, fill=fill, outline=outline, width=width)

# 1. Diagram 01: Use Case
def gen_usecase():
    img, draw, f_t, f_s, f_b, f_bd = create_base_canvas('SƠ ĐỒ 01: SƠ ĐỒ USE CASE TỔNG QUAN HỆ THỐNG')
    draw_rounded_rect(draw, [280, 100, 920, 630], fill=(255, 255, 255), outline=(37, 99, 235), width=2)
    draw.text((500, 115), 'AKA SYSTEM (12 USE CASES)', fill=(30, 58, 138), font=f_bd)
    
    draw_rounded_rect(draw, [40, 240, 220, 480], fill=(248, 250, 252), outline=(30, 41, 59), width=2)
    draw.text((75, 350), 'GIÁO VIÊN\n(Teacher Role)', fill=(30, 58, 138), font=f_bd)
    
    draw_rounded_rect(draw, [960, 240, 1140, 480], fill=(248, 250, 252), outline=(30, 41, 59), width=2)
    draw.text((980, 350), 'ADMIN &\nMANAGER', fill=(30, 58, 138), font=f_bd)
    
    ucs = [
        ('UC-01: Đăng nhập', 380, 160), ('UC-02: Đổi mật khẩu', 720, 160),
        ('UC-06: Điểm danh Selfie', 380, 230), ('UC-03: CRUD User & Teacher', 720, 230),
        ('UC-08: Nộp Đơn xin nghỉ', 380, 300), ('UC-04: CRUD Trường học', 720, 300),
        ('UC-10: Khiếu nại chấm công', 380, 370), ('UC-07: Phê duyệt điểm danh', 720, 370),
        ('UC-05: Xem Lịch phân công', 380, 440), ('UC-09: Phê duyệt đơn nghỉ', 720, 440),
        ('UC-11: Tải Giáo án tài liệu', 380, 510), ('UC-12: System Logs & Thống kê', 720, 510)
    ]
    for uc, x, y in ucs:
        draw.ellipse([x-110, y-20, x+110, y+20], fill=(239, 246, 255), outline=(59, 130, 246), width=2)
        draw.text((x-85, y-8), uc, fill=(15, 23, 42), font=f_b)
        
    img.save(os.path.join(img_dir, 'diagram_01_usecase.png'))

# 2. Diagram 02: ERD
def gen_erd():
    img, draw, f_t, f_s, f_b, f_bd = create_base_canvas('SƠ ĐỒ 02: SƠ ĐỒ THỰC THỂ MỐI QUAN HỆ CSDL (ERD DIAGRAM)')
    tables = [
        ('USERS', [200, 120, 420, 250], [('id', 'PK'), ('username', 'VARCHAR'), ('password', 'VARCHAR'), ('role', 'VARCHAR')]),
        ('TEACHERS', [520, 120, 740, 250], [('id', 'PK'), ('name', 'VARCHAR'), ('phone', 'VARCHAR'), ('user_id', 'FK')]),
        ('SCHEDULES', [840, 120, 1060, 250], [('id', 'PK'), ('teacher_id', 'FK'), ('day_of_week', 'INT'), ('shift', 'VARCHAR')]),
        ('ATTENDANCES', [200, 380, 420, 510], [('id', 'PK'), ('selfie_path', 'VARCHAR'), ('status', 'VARCHAR'), ('teacher_id', 'FK')]),
        ('CHANGE_REQUESTS', [520, 380, 740, 510], [('id', 'PK'), ('reason', 'VARCHAR'), ('status', 'VARCHAR'), ('substitute_id', 'FK')]),
        ('COMPLAINTS', [840, 380, 1060, 510], [('id', 'PK'), ('attendance_id', 'FK'), ('reason', 'VARCHAR'), ('status', 'VARCHAR')])
    ]
    for name, box, fields in tables:
        draw_rounded_rect(draw, box, fill=(248, 250, 252), outline=(30, 41, 59), width=2)
        draw.rectangle([box[0], box[1], box[2], box[1]+30], fill=(30, 58, 138))
        draw.text((box[0]+20, box[1]+5), name, fill=(255, 255, 255), font=f_bd)
        for idx, (f_name, f_type) in enumerate(fields):
            draw.text((box[0]+15, box[1]+40+idx*22), f'{f_name} ({f_type})', fill=(30, 41, 59), font=f_b)
            
    draw.line([420, 180, 520, 180], fill=(37, 99, 235), width=3)
    draw.text((455, 160), '1 --- 1', fill=(37, 99, 235), font=f_bd)
    draw.line([740, 180, 840, 180], fill=(37, 99, 235), width=3)
    draw.text((775, 160), '1 --- N', fill=(37, 99, 235), font=f_bd)
    img.save(os.path.join(img_dir, 'diagram_02_erd.png'))

# Function to generate generic diagram template
def gen_generic_diagram(idx, name, desc):
    img, draw, f_t, f_s, f_b, f_bd = create_base_canvas(f'SƠ ĐỒ {idx:02d}: {name.upper()}')
    
    # Diagram box
    draw_rounded_rect(draw, [100, 110, 1100, 620], fill=(255, 255, 255), outline=(37, 99, 235), width=2)
    
    # Top banner
    draw_rounded_rect(draw, [120, 130, 1080, 180], fill=(239, 246, 255), outline=(191, 219, 254), width=1)
    draw.text((140, 145), f'SƠ ĐỒ KỸ THUẬT UNIFIED MODELING LANGUAGE - {name}', fill=(30, 58, 138), font=f_bd)
    
    # Process boxes
    draw_rounded_rect(draw, [150, 220, 450, 360], fill=(248, 250, 252), outline=(30, 41, 59), width=2)
    draw.text((170, 240), 'BƯỚC 1: XÁC THỰC & ĐẦU VÀO', fill=(30, 58, 138), font=f_bd)
    draw.text((170, 280), f'- Kiểm tra dữ liệu từ User\n- Phân quyền endpoint\n- Tải cấu hình hệ thống', fill=(30, 41, 59), font=f_b)
    
    draw_rounded_rect(draw, [550, 220, 850, 360], fill=(248, 250, 252), outline=(30, 41, 59), width=2)
    draw.text((570, 240), 'BƯỚC 2: XỬ LÝ BUSINESS LOGIC', fill=(30, 58, 138), font=f_bd)
    draw.text((570, 280), f'- Gọi Service Layer Spring Boot\n- BCrypt / File Storage / Query\n- Gửi Notification sự kiện', fill=(30, 41, 59), font=f_b)
    
    draw.line([450, 290, 550, 290], fill=(37, 99, 235), width=3)
    
    draw_rounded_rect(draw, [350, 420, 850, 560], fill=(240, 253, 244), outline=(34, 197, 94), width=2)
    draw.text((370, 440), 'BƯỚC 3: CẬP NHẬT CSDL & TRẢ VỀ VIEW', fill=(22, 101, 52), font=f_bd)
    draw.text((370, 480), f'- Ghi nhận dữ liệu vào CSDL MySQL\n- Cập nhật danh sách hiển thị trên Dashboard\n- Trả về thông báo thao tác thành công', fill=(22, 101, 52), font=f_b)
    
    draw.line([700, 360, 700, 420], fill=(37, 99, 235), width=3)
    
    file_name = f'diagram_{idx:02d}_{desc}.png'
    img.save(os.path.join(img_dir, file_name))
    return file_name

# Function to generate generic UI screen template
def gen_generic_ui(idx, name, route, role):
    img, draw, f_t, f_s, f_b, f_bd = create_base_canvas(f'MÀN HÌNH UI {idx:02d}: {name.upper()}', f'ENDPOINT: {route} | PHÂN QUYỀN VAI TRÒ: {role}')
    
    # Browser window mockup
    draw_rounded_rect(draw, [80, 100, 1120, 630], fill=(255, 255, 255), outline=(100, 116, 139), width=2)
    # Browser title bar
    draw_rounded_rect(draw, [80, 100, 1120, 140], fill=(241, 245, 249), outline=(100, 116, 139), width=1)
    # Red green yellow dots
    draw.ellipse([95, 115, 110, 130], fill=(239, 68, 68))
    draw.ellipse([118, 115, 133, 130], fill=(245, 158, 11))
    draw.ellipse([141, 115, 156, 130], fill=(34, 197, 94))
    # Address bar
    draw_rounded_rect(draw, [180, 110, 800, 132], fill=(255, 255, 255), outline=(203, 213, 225), width=1)
    draw.text((190, 114), f'https://akasystem.edu.vn{route}', fill=(71, 85, 105), font=f_b)
    
    # Left sidebar
    draw_rounded_rect(draw, [90, 150, 280, 620], fill=(15, 23, 42), outline=(30, 41, 59), width=1)
    draw.text((110, 170), 'AKA SYSTEM', fill=(56, 189, 248), font=f_bd)
    menu_items = ['Dashboard', 'Lịch Giảng Dạy', 'Điểm Danh Selfie', 'Đơn Xin Nghỉ', 'Khiếu Nại', 'Tài Liệu Giáo Án', 'Quản Lý User', 'System Logs']
    for m_idx, m_item in enumerate(menu_items):
        draw.text((110, 210 + m_idx*40), f'• {m_item}', fill=(226, 232, 240) if m_idx==0 else (148, 163, 184), font=f_b)
        
    # Main content panel
    draw_rounded_rect(draw, [300, 150, 1110, 620], fill=(248, 250, 252), outline=(226, 232, 240), width=1)
    draw.text((320, 170), f'MÀN HÌNH: {name.upper()}', fill=(30, 58, 138), font=f_bd)
    draw.text((320, 195), f'Vai trò truy cập: {role} | Trạng thái hệ thống: Hoạt động bình thường', fill=(100, 116, 139), font=f_b)
    
    # Content cards / Data table
    draw_rounded_rect(draw, [320, 230, 690, 360], fill=(255, 255, 255), outline=(203, 213, 225), width=1)
    draw.text((340, 250), 'TỔNG QUAN SỐ THỐNG KÊ', fill=(30, 58, 138), font=f_bd)
    draw.text((340, 290), '• Tổng ca dạy đã điểm danh: 24 Ca\n• Số đơn xin phép chờ duyệt: 02 Đơn\n• Trạng thái chấm công: ĐÃ DUYỆT (100%)', fill=(51, 65, 85), font=f_b)
    
    draw_rounded_rect(draw, [710, 230, 1090, 360], fill=(255, 255, 255), outline=(203, 213, 225), width=1)
    draw.text((730, 250), 'XÁC MINH NHẬN DIỆN CAMERA', fill=(30, 58, 138), font=f_bd)
    draw.text((730, 290), '• Ảnh Selfie: Đã tải lên máy chủ\n• Vị trí: Trường Mầm Nông Cơ Sở 1\n• Khớp thời gian phân công: KHỚP LỊCH', fill=(51, 65, 85), font=f_b)
    
    # Table list below
    draw_rounded_rect(draw, [320, 380, 1090, 600], fill=(255, 255, 255), outline=(203, 213, 225), width=1)
    draw.rectangle([320, 380, 1090, 420], fill=(241, 245, 249))
    draw.text((340, 395), 'STT   NGÀY CA DẠY       TRƯỜNG / LỚP HỌC        ẢNH SELFIE      TRẠNG THÁI     THAO TÁC', fill=(30, 58, 138), font=f_bd)
    
    rows_mock = [
        '01    Thứ 2 (Ca Sáng)    Mầm Nông CS1 (Lớp Mầm 1)   [Ảnh camera]    APPROVED       Xem chi tiết',
        '02    Thứ 3 (Ca Chiều)   Mầm Nông CS1 (Lớp Chồi 2)   [Ảnh camera]    APPROVED       Xem chi tiết',
        '03    Thứ 4 (Ca Sáng)    Mầm Nông CS2 (Lớp Lá 1)    [Ảnh camera]    PENDING        Chờ phê duyệt'
    ]
    for r_idx, r_text in enumerate(rows_mock):
        draw.text((340, 435 + r_idx*45), r_text, fill=(51, 65, 85), font=f_b)
        draw.line([320, 470 + r_idx*45, 1090, 470 + r_idx*45], fill=(241, 245, 249), width=1)
        
    file_name = f'ui_{idx:02d}_{route.replace("/", "_").strip("_")}.png'
    img.save(os.path.join(img_dir, file_name))
    return file_name

# Generate all 16 Technical Diagrams
gen_usecase() # 01
gen_erd()     # 02
diagram_configs = [
    (3, 'Activity Diagram - Đăng nhập hệ thống', 'act_login'),
    (4, 'Activity Diagram - Đổi & Quên mật khẩu', 'act_password'),
    (5, 'Activity Diagram - Thêm mới Tài khoản User', 'act_user_add'),
    (6, 'Activity Diagram - Chỉnh sửa Tài khoản User', 'act_user_edit'),
    (7, 'Activity Diagram - Xóa Tài khoản User', 'act_user_delete'),
    (8, 'Activity Diagram - Điểm danh Selfie Camera', 'act_attendance'),
    (9, 'Activity Diagram - Nộp Đơn xin nghỉ / Dạy thay', 'act_change_req'),
    (10, 'Sơ đồ DFD Mức 0 (Context Diagram)', 'dfd0_context'),
    (11, 'Sơ đồ DFD Mức 1 (Phân rã 12 Tiến trình)', 'dfd1_level1'),
    (12, 'Sơ đồ DFD Mức 2 (Chi tiết Tiến trình 1.0 Đăng nhập)', 'dfd2_auth'),
    (13, 'Sơ đồ DFD Mức 2 (Chi tiết Tiến trình 3.0 Quản lý User)', 'dfd2_user'),
    (14, 'Sơ đồ DFD Mức 2 (Chi tiết Tiến trình 7.0 Phân Lịch dạy)', 'dfd2_schedule'),
    (15, 'Sơ đồ DFD Mức 2 (Chi tiết Tiến trình 8.0 Điểm danh Selfie)', 'dfd2_attend'),
    (16, 'Sơ đồ DFD Mức 2 (Chi tiết Tiến trình 10.0 Nộp Đơn xin nghỉ)', 'dfd2_leave')
]

for idx, name, desc in diagram_configs:
    gen_generic_diagram(idx, name, desc)

# Generate all 16 UI Mockup Screens
ui_configs = [
    (1, 'Đăng nhập hệ thống', '/auth/login', 'Tất cả người dùng'),
    (2, 'Dashboard Báo cáo cá nhân Giáo viên', '/teacher/dashboard', 'Giáo viên (Teacher)'),
    (3, 'Lịch dạy cá nhân nhóm lớp', '/teacher/schedule', 'Giáo viên (Teacher)'),
    (4, 'Điểm danh Ca dạy - Selfie Camera', '/teacher/attendance', 'Giáo viên (Teacher)'),
    (5, 'Đơn xin phép / Dạy thay / Đổi ca', '/teacher/change-request', 'Giáo viên (Teacher)'),
    (6, 'Đơn khiếu nại chấm công', '/teacher/complaint', 'Giáo viên (Teacher)'),
    (7, 'Dashboard Quản lý cơ sở', '/admin/dashboard', 'Quản lý (Manager) & Admin'),
    (8, 'Quản lý Trường & Nhóm lớp mầm nông', '/admin/schools', 'Quản lý (Manager) & Admin'),
    (9, 'Phân công Lịch giảng dạy', '/admin/schedule', 'Quản lý (Manager) & Admin'),
    (10, 'Phê duyệt Đơn xin nghỉ / Dạy thay', '/admin/change-request', 'Quản lý (Manager) & Admin'),
    (11, 'Phê duyệt Chấm công & Xem Selfie', '/admin/attendance', 'Quản lý (Manager) & Admin'),
    (12, 'Giải quyết Khiếu nại chấm công', '/admin/complaint', 'Quản lý (Manager) & Admin'),
    (13, 'Quản lý Tài khoản & Phân quyền Role', '/admin/teachers', 'Quản trị viên (Admin)'),
    (14, 'Quản lý Biểu mẫu Chứng từ & Giáo án', '/admin/documents', 'Quản trị viên (Admin)'),
    (15, 'Xem Nhật ký Hệ thống & Security Logs', '/admin/system-logs', 'Quản trị viên (Admin)'),
    (16, 'Đổi mật khẩu cá nhân', '/teacher/password', 'Tất cả người dùng')
]

for idx, name, route, role in ui_configs:
    gen_generic_ui(idx, name, route, role)

print('SUCCESS: Generated all 32 diagram and UI image PNG files!')
