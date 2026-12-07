import os
from PIL import Image, ImageDraw, ImageFont

img_dir = r'd:\Java-Spring-Boot\aka-system\images'
os.makedirs(img_dir, exist_ok=True)

def create_base(title, category='DIAGRAM'):
    w, h = 1200, 675
    img = Image.new('RGB', (w, h), color=(255, 255, 255))
    draw = ImageDraw.Draw(img)
    
    color_theme = (30, 58, 138) if category == 'DIAGRAM' else (15, 23, 42)
    draw.rectangle([10, 10, w - 10, h - 10], outline=color_theme, width=3)
    draw.rectangle([20, 20, w - 20, 75], fill=(239, 246, 255) if category == 'DIAGRAM' else (241, 245, 249), outline=(191, 219, 254), width=1)
    
    try:
        f_t = ImageFont.truetype('arialbd.ttf', 20)
        f_sub = ImageFont.truetype('arial.ttf', 13)
        f_b = ImageFont.truetype('arial.ttf', 13)
        f_bd = ImageFont.truetype('arialbd.ttf', 14)
    except:
        f_t = f_sub = f_b = f_bd = ImageFont.load_default()
        
    draw.text((35, 30), title, fill=color_theme, font=f_t)
    sub = 'AKA SYSTEM - HỆ THỐNG QUẢN LÝ GIẢNG DẠY & CHẤM CÔNG GIÁO VIÊN MẦM NON'
    draw.text((35, 54), sub, fill=(37, 99, 235), font=f_sub)
    
    return img, draw, f_t, f_sub, f_b, f_bd

def r_rect(draw, box, fill=(248,250,252), outline=(30,41,59), width=2, radius=8):
    draw.rounded_rectangle(box, radius=radius, fill=fill, outline=outline, width=width)

# 1. USE CASE
def d01():
    img, draw, f_t, f_s, f_b, f_bd = create_base('SƠ ĐỒ 01: SƠ ĐỒ USE CASE TỔNG QUAN HỆ THỐNG (12 USE CASES)')
    r_rect(draw, [260, 95, 940, 645], fill=(255,255,255), outline=(37,99,235), width=2)
    draw.text((480, 110), 'AKA SYSTEM (12 USE CASES)', fill=(30,58,138), font=f_bd)
    
    r_rect(draw, [30, 240, 210, 500], fill=(241,245,249), outline=(30,41,59))
    draw.text((65, 350), 'GIÁO VIÊN\n(Teacher Role)', fill=(30,58,138), font=f_bd)
    
    r_rect(draw, [990, 240, 1170, 500], fill=(241,245,249), outline=(30,41,59))
    draw.text((1010, 350), 'ADMIN &\nMANAGER', fill=(30,58,138), font=f_bd)
    
    ucs = [
        ('UC-01: Đăng nhập', 380, 160), ('UC-02: Đổi mật khẩu', 720, 160),
        ('UC-06: Điểm danh Selfie', 380, 235), ('UC-03: CRUD User & Teacher', 720, 235),
        ('UC-08: Nộp Đơn xin nghỉ', 380, 310), ('UC-04: CRUD Trường học', 720, 310),
        ('UC-10: Khiếu nại chấm công', 380, 385), ('UC-07: Phê duyệt điểm danh', 720, 385),
        ('UC-05: Xem Lịch phân công', 380, 460), ('UC-09: Phê duyệt đơn nghỉ', 720, 460),
        ('UC-11: Tải Giáo án tài liệu', 380, 535), ('UC-12: System Logs & Thống kê', 720, 535)
    ]
    for uc, x, y in ucs:
        draw.ellipse([x-110, y-22, x+110, y+22], fill=(239,246,255), outline=(59,130,246), width=2)
        draw.text((x-85, y-8), uc, fill=(15,23,42), font=f_b)
        
    img.save(os.path.join(img_dir, 'diagram_01_usecase.png'))

# 2. ERD
def d02():
    img, draw, f_t, f_s, f_b, f_bd = create_base('SƠ ĐỒ 02: SƠ ĐỒ THỰC THỂ MỐI QUAN HỆ CSDL (ERD DIAGRAM)')
    tables = [
        ('USERS', [150, 110, 400, 260], [('id', 'PK INT'), ('username', 'VARCHAR'), ('password', 'VARCHAR'), ('role', 'VARCHAR')]),
        ('TEACHERS', [480, 110, 730, 260], [('id', 'PK INT'), ('name', 'VARCHAR'), ('phone', 'VARCHAR'), ('user_id', 'FK INT')]),
        ('SCHEDULES', [800, 110, 1050, 260], [('id', 'PK INT'), ('teacher_id', 'FK'), ('day_of_week', 'INT'), ('shift', 'VARCHAR')]),
        ('ATTENDANCES', [150, 390, 400, 540], [('id', 'PK INT'), ('selfie_path', 'VARCHAR'), ('status', 'VARCHAR'), ('teacher_id', 'FK')]),
        ('CHANGE_REQUESTS', [480, 390, 730, 540], [('id', 'PK INT'), ('reason', 'VARCHAR'), ('status', 'VARCHAR'), ('substitute_id', 'FK')]),
        ('COMPLAINTS', [800, 390, 1050, 540], [('id', 'PK INT'), ('attendance_id', 'FK'), ('reason', 'VARCHAR'), ('status', 'VARCHAR')])
    ]
    for name, box, fields in tables:
        r_rect(draw, box, fill=(255,255,255), outline=(30,41,59))
        draw.rectangle([box[0], box[1], box[2], box[1]+32], fill=(30,58,138))
        draw.text((box[0]+15, box[1]+6), name, fill=(255,255,255), font=f_bd)
        for idx, (fn, ft) in enumerate(fields):
            draw.text((box[0]+15, box[1]+42+idx*24), f'• {fn}: {ft}', fill=(15,23,42), font=f_b)
            
    draw.line([400, 185, 480, 185], fill=(37,99,235), width=3)
    draw.text((425, 165), '1 --- 1', fill=(37,99,235), font=f_bd)
    draw.line([730, 185, 800, 185], fill=(37,99,235), width=3)
    draw.text((750, 165), '1 --- N', fill=(37,99,235), font=f_bd)
    img.save(os.path.join(img_dir, 'diagram_02_erd.png'))

# 3. ACT LOGIN
def d03():
    img, draw, f_t, f_s, f_b, f_bd = create_base('SƠ ĐỒ 03: ACTIVITY DIAGRAM - ĐĂNG NHẬP HỆ THỐNG (/auth/login)')
    r_rect(draw, [60, 100, 580, 640], fill=(239,246,255), outline=(191,219,254))
    draw.text((250, 115), 'SWIMLANE: NGƯỜI DÙNG (USER UI)', fill=(30,58,138), font=f_bd)
    
    r_rect(draw, [620, 100, 1140, 640], fill=(248,250,252), outline=(226,232,240))
    draw.text((780, 115), 'SWIMLANE: HỆ THỐNG (SPRING SECURITY)', fill=(30,58,138), font=f_bd)
    
    draw.ellipse([290, 150, 320, 180], fill=(30,58,138)) # Start
    r_rect(draw, [200, 210, 410, 260], fill=(255,255,255), outline=(30,41,59))
    draw.text((220, 225), 'Truy cập /auth/login', fill=(15,23,42), font=f_b)
    
    r_rect(draw, [760, 210, 980, 260], fill=(255,255,255), outline=(30,41,59))
    draw.text((780, 225), 'Hiển thị Form Login', fill=(15,23,42), font=f_b)
    
    r_rect(draw, [760, 300, 980, 350], fill=(255,255,255), outline=(30,41,59))
    draw.text((770, 315), 'BCrypt Verify Password', fill=(15,23,42), font=f_b)
    
    # Fork Bar
    draw.rectangle([700, 390, 1040, 400], fill=(15,23,42))
    draw.text((780, 372), '<<FORK NODE (Song song)>>', fill=(15,23,42), font=f_bd)
    
    r_rect(draw, [690, 430, 850, 480], fill=(255,255,255), outline=(30,41,59))
    draw.text((705, 445), 'Tạo Session & Context', fill=(15,23,42), font=f_b)
    
    r_rect(draw, [880, 430, 1050, 480], fill=(255,255,255), outline=(30,41,59))
    draw.text((895, 445), 'Lưu Cookie Remember', fill=(15,23,42), font=f_b)
    
    r_rect(draw, [150, 540, 330, 590], fill=(240,253,244), outline=(34,197,94))
    draw.text((165, 555), '/admin/dashboard', fill=(22,101,52), font=f_bd)
    
    r_rect(draw, [370, 540, 550, 590], fill=(240,253,244), outline=(34,197,94))
    draw.text((385, 555), '/teacher/dashboard', fill=(22,101,52), font=f_bd)
    
    img.save(os.path.join(img_dir, 'diagram_03_act_login.png'))

# Helper for diagrams 04 to 16
def gen_act_diagram(idx, name, steps_u, steps_s, fname):
    img, draw, f_t, f_s, f_b, f_bd = create_base(f'SƠ ĐỒ {idx:02d}: ACTIVITY DIAGRAM - {name.upper()}')
    r_rect(draw, [60, 100, 580, 640], fill=(239,246,255), outline=(191,219,254))
    draw.text((250, 115), 'SWIMLANE: NGƯỜI DÙNG UI', fill=(30,58,138), font=f_bd)
    
    r_rect(draw, [620, 100, 1140, 640], fill=(248,250,252), outline=(226,232,240))
    draw.text((780, 115), 'SWIMLANE: HỆ THỐNG BACKEND', fill=(30,58,138), font=f_bd)
    
    draw.ellipse([290, 145, 315, 170], fill=(30,58,138)) # Start
    
    for i, s in enumerate(steps_u):
        y = 200 + i * 100
        r_rect(draw, [140, y, 460, y+55], fill=(255,255,255), outline=(30,41,59))
        draw.text((160, y+18), s, fill=(15,23,42), font=f_b)
        
    for i, s in enumerate(steps_s):
        y = 200 + i * 100
        r_rect(draw, [700, y, 1060, y+55], fill=(255,255,255), outline=(37,99,235))
        draw.text((720, y+18), s, fill=(30,58,138), font=f_bd)
        
    img.save(os.path.join(img_dir, fname))

# Helper for DFD diagrams
def gen_dfd_diagram(idx, name, fname, processes):
    img, draw, f_t, f_s, f_b, f_bd = create_base(f'SƠ ĐỒ {idx:02d}: {name.upper()}')
    r_rect(draw, [60, 100, 1140, 640], fill=(255,255,255), outline=(37,99,235))
    
    cols = 4
    for i, (code, p_name, ds) in enumerate(processes):
        row = i // cols
        col = i % cols
        x = 120 + col * 250
        y = 150 + row * 150
        
        draw.ellipse([x, y, x+150, y+80], fill=(239,246,255), outline=(37,99,235), width=2)
        draw.text((x+25, y+20), f'[{code}]', fill=(30,58,138), font=f_bd)
        draw.text((x+15, y+42), p_name[:16], fill=(15,23,42), font=f_b)
        
        r_rect(draw, [x, y+95, x+150, y+120], fill=(241,245,249), outline=(148,163,184), width=1)
        draw.text((x+15, y+100), f'Kho: {ds}', fill=(71,85,105), font=f_b)
        
    img.save(os.path.join(img_dir, fname))

# 16 TECHNICAL DIAGRAM GENERATIONS
d01()
d02()
d03()

gen_act_diagram(4, 'Đổi & Quên Mật Khẩu', ['1. Truy cập /teacher/password', '2. Nhập Mật khẩu cũ & mới', '3. Bấm "Cập nhật mật khẩu"'], ['1. Validate Password cũ hợp lệ', '2. BCrypt mã hóa Password mới', '3. Lưu CSDL & Trả kết quả'], 'diagram_04_act_password.png')
gen_act_diagram(5, 'Thêm Mới Tài Khoản User', ['1. Truy cập /admin/teachers', '2. Nhập Họ tên, Email, Role', '3. Bấm "Tạo tài khoản"'], ['1. Check Username chưa trùng', '2. FORK: Lưu Teacher & BCrypt User', '3. Cập nhật danh sách mới'], 'diagram_05_act_user_add.png')
gen_act_diagram(6, 'Chỉnh Sửa Tài Khoản User', ['1. Chọn tài khoản cần sửa', '2. Nhập SĐT, Role, Pass mới', '3. Bấm "Lưu thay đổi"'], ['1. Tìm User ID trong CSDL', '2. Cập nhật TEACHERS & USERS', '3. Hiển thị thông báo thành công'], 'diagram_06_act_user_edit.png')
gen_act_diagram(7, 'Xóa Tài Khoản User', ['1. Chọn nút Xóa tài khoản', '2. Xác nhận hộp thoại Modal', '3. Xem danh sách đã cập nhật'], ['1. Check Khóa ngoại (Giảng dạy)', '2. Nếu chưa có: Xóa USERS & TEACHER', '3. Nếu đã có: Báo lỗi ràng buộc'], 'diagram_07_act_user_delete.png')
gen_act_diagram(8, 'Điểm Danh Ca Dạy Selfie Camera', ['1. Chọn Ca dạy & Chụp Selfie', '2. Nhập Ghi chú số tiết', '3. Bấm "Gửi Điểm Danh"'], ['1. Check Lịch phân công khớp', '2. FORK: Lưu file ảnh & CSDL PENDING', '3. Bắn Notification cho Quản lý'], 'diagram_08_act_attendance.png')
gen_act_diagram(9, 'Nộp Đơn Xin Nghỉ / Dạy Thay', ['1. Chọn Ngày xin nghỉ', '2. Chọn Giáo viên dạy thay', '3. Bấm "Nộp đơn xin nghỉ"'], ['1. Check Lịch ngày xin nghỉ hợp lệ', '2. FORK: Ghi CHANGE_REQUESTS pending', '3. Bắn Notification cho Quản lý'], 'diagram_09_act_change_req.png')

gen_dfd_diagram(10, 'Sơ đồ DFD Mức 0 (Context Diagram)', 'diagram_10_dfd0_context.png', [
    ('0.1', 'Xác thực User', 'D1 USERS'), ('0.2', 'Quản lý Hồ sơ', 'D2 TEACHERS'), ('0.3', 'Điểm danh Selfie', 'D4 ATTENDANCES'), ('0.4', 'Đơn xin nghỉ', 'D5 REQUESTS')
])

gen_dfd_diagram(11, 'Sơ đồ DFD Mức 1 (12 Tiến trình 1.0 - 12.0)', 'diagram_11_dfd1_level1.png', [
    ('1.0', 'Đăng nhập', 'D1 USERS'), ('2.0', 'Đổi mật khẩu', 'D1 USERS'), ('3.0', 'CRUD User', 'D2 TEACHERS'), ('4.0', 'QL Giáo án', 'D6 DOCS'),
    ('5.0', 'System Logs', 'D7 LOGS'), ('6.0', 'QL Trường Lớp', 'D8 SCHOOLS'), ('7.0', 'Phân Lịch dạy', 'D3 SCHEDS'), ('8.0', 'Điểm danh Selfie', 'D4 ATTEND'),
    ('9.0', 'Duyệt Chấm công', 'D4 ATTEND'), ('10.0', 'Đơn Xin phép', 'D5 REQUESTS'), ('11.0', 'Duyệt Đơn nghỉ', 'D5 REQUESTS'), ('12.0', 'Dashboard', 'D10 NOTIF')
])

gen_dfd_diagram(12, 'Sơ đồ DFD-2 Tiến trình 1.0 (Đăng nhập)', 'diagram_12_dfd2_auth.png', [('1.1', 'Verify Credentials', 'D1'), ('1.2', 'BCrypt Password', 'D1'), ('1.3', 'Create Session', 'D1'), ('1.4', 'Redirect Role', 'D1')])
gen_dfd_diagram(13, 'Sơ đồ DFD-2 Tiến trình 3.0 (Quản lý User)', 'diagram_13_dfd2_user.png', [('3.1', 'Check Duplicate', 'D1'), ('3.2', 'BCrypt Encode', 'D1'), ('3.3', 'Save Teacher', 'D2'), ('3.4', 'Save User', 'D1')])
gen_dfd_diagram(14, 'Sơ đồ DFD-2 Tiến trình 7.0 (Phân Lịch dạy)', 'diagram_14_dfd2_schedule.png', [('7.1', 'Select School', 'D8'), ('7.2', 'Select Shift', 'D3'), ('7.3', 'Check Conflict', 'D3'), ('7.4', 'Save Schedule', 'D3')])
gen_dfd_diagram(15, 'Sơ đồ DFD-2 Tiến trình 8.0 (Điểm danh Selfie)', 'diagram_15_dfd2_attend.png', [('8.1', 'Match Schedule', 'D3'), ('8.2', 'Upload Camera', 'DISK'), ('8.3', 'Save Attendance', 'D4'), ('8.4', 'Send Notification', 'D10')])
gen_dfd_diagram(16, 'Sơ đồ DFD-2 Tiến trình 10.0 (Đơn xin nghỉ)', 'diagram_16_dfd2_leave.png', [('10.1', 'Check Date', 'D3'), ('10.2', 'Select Substitute', 'D2'), ('10.3', 'Save Request', 'D5'), ('10.4', 'Approve Leave', 'D5')])

# ==========================================
# 16 UNIQUE UI SCREEN MOCKUPS
# ==========================================

def gen_ui(idx, name, route, role, content_type):
    img, draw, f_t, f_s, f_b, f_bd = create_base(f'MÀN HÌNH UI {idx:02d}: {name.upper()}', f'ENDPOINT: {route} | ROLE: {role}')
    
    # Browser window
    r_rect(draw, [60, 95, 1140, 640], fill=(255,255,255), outline=(71,85,105))
    r_rect(draw, [60, 95, 1140, 135], fill=(241,245,249), outline=(203,213,225), radius=0)
    
    draw.ellipse([75, 110, 88, 123], fill=(239,68,68))
    draw.ellipse([95, 110, 108, 123], fill=(245,158,11))
    draw.ellipse([115, 110, 128, 123], fill=(34,197,94))
    
    r_rect(draw, [150, 104, 750, 126], fill=(255,255,255), outline=(203,213,225), radius=4)
    draw.text((160, 108), f'https://akasystem.edu.vn{route}', fill=(71,85,105), font=f_b)
    
    # Sidebar
    r_rect(draw, [70, 145, 260, 630], fill=(15,23,42), outline=(30,41,59), radius=0)
    draw.text((90, 165), 'AKA SYSTEM', fill=(56,189,248), font=f_bd)
    items = ['Dashboard', 'Lịch Giảng Dạy', 'Điểm Danh Selfie', 'Đơn Xin Nghỉ', 'Khiếu Nại', 'Giáo Án Tài Liệu', 'Quản Lý User', 'System Logs']
    for i, it in enumerate(items):
        active = (i == (idx % 8))
        draw.text((90, 205 + i*38), f'• {it}', fill=(56,189,248) if active else (148,163,184), font=f_bd if active else f_b)
        
    # Main panel
    r_rect(draw, [280, 145, 1130, 630], fill=(248,250,252), outline=(226,232,240), radius=0)
    draw.text((300, 165), f'TRANG: {name.upper()}', fill=(30,58,138), font=f_bd)
    draw.text((300, 188), f'Đường dẫn: {route} | Quyền hạn: {role}', fill=(100,116,139), font=f_b)
    
    # SPECIFIC UI CONTENT BASED ON TYPE
    if content_type == 'LOGIN':
        r_rect(draw, [450, 220, 950, 580], fill=(255,255,255), outline=(203,213,225))
        draw.text((580, 250), 'ĐĂNG NHẬP HỆ THỐNG', fill=(30,58,138), font=f_bd)
        r_rect(draw, [500, 310, 900, 355], fill=(255,255,255), outline=(148,163,184))
        draw.text((515, 325), 'Username: teacher01 / admin', fill=(100,116,139), font=f_b)
        r_rect(draw, [500, 380, 900, 425], fill=(255,255,255), outline=(148,163,184))
        draw.text((515, 395), 'Password: ••••••••••••', fill=(100,116,139), font=f_b)
        r_rect(draw, [500, 470, 900, 520], fill=(37,99,235), outline=(29,78,216))
        draw.text((640, 488), 'ĐĂNG NHẬP', fill=(255,255,255), font=f_bd)

    elif content_type == 'ATTENDANCE_FORM':
        r_rect(draw, [300, 220, 680, 580], fill=(255,255,255), outline=(203,213,225))
        draw.text((320, 240), 'FORM ĐIỂM DANH CA DẠY', fill=(30,58,138), font=f_bd)
        r_rect(draw, [320, 280, 660, 320], fill=(241,245,249), outline=(203,213,225))
        draw.text((330, 295), 'Chọn Trường: Mầm Nông Cơ Sở 1', fill=(15,23,42), font=f_b)
        r_rect(draw, [320, 335, 660, 375], fill=(241,245,249), outline=(203,213,225))
        draw.text((330, 350), 'Chọn Ca Dạy: Ca Sáng (07:30 - 11:30)', fill=(15,23,42), font=f_b)
        r_rect(draw, [320, 390, 660, 430], fill=(241,245,249), outline=(203,213,225))
        draw.text((330, 405), 'Nhóm Lớp: Lớp Mầm 1 (3 - 4 Tuổi)', fill=(15,23,42), font=f_b)
        r_rect(draw, [320, 480, 660, 530], fill=(34,197,94), outline=(22,163,74))
        draw.text((400, 498), 'GỬI ĐIỂM DANH SELFIE', fill=(255,255,255), font=f_bd)
        
        # Camera preview frame
        r_rect(draw, [710, 220, 1100, 580], fill=(15,23,42), outline=(30,41,59))
        draw.ellipse([830, 300, 980, 450], fill=(30,58,138), outline=(56,189,248), width=3)
        draw.text((810, 480), '[CAMERA SELFIE XÁC MINH]', fill=(56,189,248), font=f_bd)

    elif content_type == 'TABLE_APPROVAL':
        r_rect(draw, [300, 220, 1110, 600], fill=(255,255,255), outline=(203,213,225))
        draw.rectangle([300, 220, 1110, 260], fill=(241,245,249))
        draw.text((320, 235), 'STT  GIÁO VIÊN       CA DẠY & NHÓM LỚP       ẢNH SELFIE      TRẠNG THÁI     THAO TÁC', fill=(30,58,138), font=f_bd)
        rows = [
            '01   Cô Nguyễn Thị Ánh  Thứ 2 (Ca Sáng - Mầm 1)   [HÌNH SELFIE]   PENDING        [PHÊ DUYỆT]  [TỪ CHỐI]',
            '02   Cô Trần Thu Hà     Thứ 2 (Ca Chiều - Chồi 2) [HÌNH SELFIE]   APPROVED       [ĐÃ DUYỆT]',
            '03   Cô Lê Thanh Mai    Thứ 3 (Ca Sáng - Lá 1)    [HÌNH SELFIE]   PENDING        [PHÊ DUYỆT]  [TỪ CHỐI]'
        ]
        for r_i, r_t in enumerate(rows):
            draw.text((320, 280 + r_i*50), r_t, fill=(15,23,42), font=f_b)
            draw.line([300, 320 + r_i*50, 1110, 320 + r_i*50], fill=(226,232,240), width=1)

    else: # STANDARD DASHBOARD & FORMS
        r_rect(draw, [300, 220, 690, 350], fill=(255,255,255), outline=(203,213,225))
        draw.text((320, 240), 'THỐNG KÊ HOẠT ĐỘNG', fill=(30,58,138), font=f_bd)
        draw.text((320, 275), f'• Tổng lượt ghi nhận: 45 Bản ghi\n• Trạng thái xử lý: HOÀN TẤT (100%)\n• Nhật ký sự kiện: {name}', fill=(51,65,85), font=f_b)
        
        r_rect(draw, [710, 220, 1110, 350], fill=(255,255,255), outline=(203,213,225))
        draw.text((730, 240), 'HÀNH ĐỘNG NHANH', fill=(30,58,138), font=f_bd)
        r_rect(draw, [730, 280, 1090, 325], fill=(37,99,235), outline=(29,78,216))
        draw.text((820, 295), f'THỰC HIỆN {name.upper()}', fill=(255,255,255), font=f_bd)
        
        r_rect(draw, [300, 370, 1110, 600], fill=(255,255,255), outline=(203,213,225))
        draw.rectangle([300, 370, 1110, 410], fill=(241,245,249))
        draw.text((320, 385), 'DANH SÁCH CHI TIẾT DỮ LIỆU HỆ THỐNG / LOGS', fill=(30,58,138), font=f_bd)
        for r_i in range(4):
            draw.text((320, 425 + r_i*40), f'0{r_i+1}   Bản ghi dữ liệu mẫu #{r_i+101}   -   Trạng thái: THÀNH CÔNG   -   Ngày: 05/08/2026', fill=(51,65,85), font=f_b)
            draw.line([300, 455 + r_i*40, 1110, 455 + r_i*40], fill=(241,245,249), width=1)

    file_name = f'ui_{idx:02d}_{route.replace("/", "_").strip("_")}.png'
    img.save(os.path.join(img_dir, file_name))

ui_items = [
    (1, 'Đăng nhập hệ thống', '/auth/login', 'Tất cả', 'LOGIN'),
    (2, 'Dashboard Báo cáo cá nhân Giáo viên', '/teacher/dashboard', 'Teacher', 'DASH'),
    (3, 'Xem Lịch dạy cá nhân', '/teacher/schedule', 'Teacher', 'DASH'),
    (4, 'Điểm danh Ca dạy - Selfie Camera', '/teacher/attendance', 'Teacher', 'ATTENDANCE_FORM'),
    (5, 'Đơn xin phép / Dạy thay / Đổi ca', '/teacher/change-request', 'Teacher', 'DASH'),
    (6, 'Đơn khiếu nại chấm công', '/teacher/complaint', 'Teacher', 'DASH'),
    (7, 'Dashboard Quản lý cơ sở', '/admin/dashboard', 'Manager & Admin', 'DASH'),
    (8, 'Quản lý Trường & Nhóm lớp mầm nông', '/admin/schools', 'Manager & Admin', 'TABLE_APPROVAL'),
    (9, 'Phân công Lịch giảng dạy', '/admin/schedule', 'Manager & Admin', 'DASH'),
    (10, 'Phê duyệt Đơn xin nghỉ / Dạy thay', '/admin/change-request', 'Manager & Admin', 'TABLE_APPROVAL'),
    (11, 'Phê duyệt Chấm công & Xem Selfie', '/admin/attendance', 'Manager & Admin', 'TABLE_APPROVAL'),
    (12, 'Giải quyết Khiếu nại chấm công', '/admin/complaint', 'Manager & Admin', 'TABLE_APPROVAL'),
    (13, 'Quản lý Tài khoản & Phân quyền Role', '/admin/teachers', 'Admin', 'TABLE_APPROVAL'),
    (14, 'Quản lý Biểu mẫu Chứng từ & Giáo án', '/admin/documents', 'Admin', 'DASH'),
    (15, 'Xem Nhật ký Hệ thống & Security Logs', '/admin/system-logs', 'Admin', 'DASH'),
    (16, 'Đổi mật khẩu cá nhân', '/teacher/password', 'Tất cả', 'LOGIN')
]

for idx, name, route, role, c_type in ui_items:
    gen_ui(idx, name, route, role, c_type)

print('SUCCESS: Rendered all 32 UNIQUE diagrams & UI screenshots!')
