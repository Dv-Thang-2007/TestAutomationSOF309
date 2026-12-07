# Minh chứng sử dụng Gen AI + Kỹ thuật RAG thiết kế Test Plan & Test Case (Y2)

## 1. Tài liệu tri thức RAG đã cung cấp cho AI
- Nguồn gốc ban đầu: [tailieu/business-rules.txt](../tailieu/business-rules.txt)
- Nguồn bổ sung từ mã nguồn controller & DTO thực tế của dự án: [docs/rag-business-rules.md](./rag-business-rules.md)
- Kỹ thuật RAG áp dụng: Cung cấp ngữ cảnh đặc tả nghiệp vụ (`SecurityConfig`, `AuthController`, `PasswordResetController`, `AdminTeacherController`, `AdminSchoolController`, `AdminScheduleController`, `TeacherAttendanceController`, `AdminAttendanceController`, `TeacherChangeRequestController`, `AdminChangeRequestController`, `TeacherComplaintController`, `AdminComplaintController`, các DTO Validation và seed data `aka.sql`) trực tiếp vào ngữ cảnh của mô hình AI trước khi yêu cầu sinh Test Plan và Test Case.

---

## 2. Prompt gửi cho Gen AI (Kèm ngữ cảnh RAG)

```text
Vai trò: Bạn là Senior QA Engineer chuyên kiểm thử ứng dụng Java Spring Boot MVC + Thymeleaf + Spring Security.

Ngữ cảnh RAG (Business Rules & Controller Specs):
[Đính kèm nội dung docs/rag-business-rules.md và mã nguồn 12 Controller + DTO của dự án aka-system]

Yêu cầu:
Hãy chọn 8 chức năng chính cốt lõi của dự án aka-system và thực hiện:
1. Lập Test Plan ngắn gọn (Mục tiêu, Phạm vi 8 chức năng, Kỹ thuật thiết kế Test Case áp dụng, Môi trường kiểm thử, Tiêu chí Entry/Exit).
2. Thiết kế bộ Test Case chi tiết cho các phương thức trong Controller của 8 chức năng đó, áp dụng rõ các kỹ thuật:
   - Phân vùng tương đương (Equivalence Partitioning - EP)
   - Phân tích giá trị biên (Boundary Value Analysis - BVA)
   - Bảng quyết định (Decision Table - DT)
   - Chuyển đổi trạng thái (State Transition - ST)
   - Đoán lỗi (Error Guessing - EG)
3. Mỗi Test Case phải có đầy đủ: Mã TC, Chức năng/Method, Kỹ thuật thiết kế, Tiền điều kiện, Dữ liệu đầu vào, Các bước thực hiện, Kết quả mong đợi.
4. Định dạng thành bảng Markdown rõ ràng, dễ ánh xạ sang JUnit 5 (Y3) và Selenium WebDriver (Y4).
```

---

## 3. Phiên bản thô do Gen AI sinh ra (Bản gốc chưa chỉnh sửa)

> Dưới đây là bản nháp đầu tiên do Gen AI sinh ra dựa trên RAG ban đầu (`business-rules.txt`) trước khi đối chiếu chi tiết với code từng Controller và chạy thực nghiệm:

```markdown
### Test Plan (AI Draft)
- Mục tiêu: Kiểm thử chức năng đăng nhập và quản lý giáo viên, lịch dạy, điểm danh của AKA System.
- Phạm vi: 8 chức năng (Login, Quên mật khẩu, Quản lý GV, Quản lý Trường, Lịch dạy, Điểm danh, Xin nghỉ, Khiếu nại).
- Kỹ thuật: Phân vùng tương đương, Giá trị biên, Đoán lỗi.

### Một số Test Case mẫu AI sinh ra ban đầu (Raw Output):
1. TC_LOGIN_01 | Đăng nhập đúng -> Chuyển vào trang /dashboard
2. TC_LOGIN_02 | Đăng nhập sai -> Hiển thị thông báo lỗi "Sai mật khẩu"
3. TC_REG_01   | Đăng ký tài khoản mới tại /register -> Tạo tài khoản thành công
4. TC_TEACHER_01 | Thêm giáo viên -> Hiện thông báo "[copy thông báo thật]"
5. TC_TEACHER_02 | Sửa giáo viên với trạng thái Khóa -> Không đăng nhập được
6. TC_SCH_01   | Tạo lịch dạy trùng giờ -> Hệ thống báo lỗi trùng
7. TC_ATT_01   | Giáo viên điểm danh -> Trạng thái mặc định là Chờ duyệt
8. TC_COMP_01  | Gửi khiếu nại với số tiết = 0 -> Báo lỗi
```

---

## 4. Phân tích sai sót của bản AI thô & Phiên bản sinh viên chỉnh sửa (Final)

Sau khi đối chiếu bản nháp AI với mã nguồn thực tế trong `aka-system` và kết quả thực thi JUnit 5 (Y3) + Selenium (Y4), sinh viên đã rà soát và chỉnh sửa các điểm sau:

| Hạng mục | Vấn đề ở bản AI sinh ra ban đầu | Chỉnh sửa của sinh viên trong bản hoàn thiện |
| :--- | :--- | :--- |
| **Điều hướng sau Login (CN1)** | AI ghi chung chung là chuyển vào `/dashboard` | Chỉnh chính xác theo `AuthController.home()`: `ROLE_ADMIN`/`ROLE_MANAGER` -> `/admin/dashboard`, `ROLE_TEACHER` -> `/teacher/dashboard`, chưa đăng nhập -> `/auth/login`. Bổ sung case `?logout` và cookie `remembered_username`. |
| **Thông báo lỗi Login** | AI đoán `"Sai mật khẩu"` | Chuẩn hóa đúng chuỗi trong `login.html`: `"Tên đăng nhập hoặc mật khẩu không chính xác. Vui lòng thử lại!"`. |
| **Nghiệp vụ Đăng ký (CN3)** | AI tự bịa đường dẫn `/register` | Loại bỏ `/register` vì `aka-system` không có đăng ký tự do; thay bằng luồng **Admin cấp tài khoản tại `/admin/teachers/new`** (có kiểm tra đăng nhập lại bằng tài khoản mới cấp ở Y4). |
| **Placeholder & Field name** | Bản AI giữ nguyên placeholder `"[copy thông báo thật]"` từ `business-rules.txt` và ghi nhầm tính năng khóa `status` trên form edit | Đối chiếu `AdminTeacherController.java`: cập nhật đúng message (`"Tạo tài khoản và hồ sơ mới cho '...' thành công!"`, `"Email / Tên đăng nhập '...' đã tồn tại trong hệ thống!"`), bỏ case khóa `enabled` trên form edit vì form chỉ sửa `name, email, phone, password, role`. |
| **Quên mật khẩu (CN2)** | AI bỏ sót cơ chế cooldown và thời hạn token | Bổ sung kiểm tra `cooldown 60 giây`, kiểm tra user không có email, token hết hạn sau `15 phút`, biên độ dài mật khẩu `5 ký tự` vs `6 ký tự`. |
| **Phân công lịch dạy (CN5)** | AI chỉ ghi chung "trùng giờ" | Tách rõ 2 luật kiểm tra độc lập trong `AdminScheduleController`: **TRÙNG LỊCH GIÁO VIÊN** vs **TRÙNG LỊCH LỚP HỌC**, kiểm tra ánh xạ giờ `Ca 1..Ca 4`, biên `periods` trong `[1..10]`, và kiểm tra `IdNot` khi sửa. |
| **Điểm danh, Xin nghỉ, Khiếu nại (CN6-CN8)** | AI thiếu bước kiểm tra liên kết `Teacher`, file `selfieFile` và chống trùng khiếu nại | Bổ sung đầy đủ: kiểm tra `SecurityUtils.getTeacher() == null`, file rỗng, không có lịch khớp, chống điểm danh trùng trong ngày, chuyển đổi ngày sang `dayOfWeek` khi xin nghỉ, và cập nhật `Attendance.periods` + `APPROVED` khi Admin duyệt khiếu nại. |
| **Kết quả thực tế (Y3 & Y4)** | Chưa có trạng thái chạy test | Cập nhật đầy đủ `Actual Result` và `Status = PASS` sau khi chạy 62 JUnit Controller Test Cases (Y3) và 11 Selenium UI Test Cases (Y4). |

> Phiên bản hoàn thiện cuối cùng được lưu tại: [docs/Y2_TestPlan_va_TestCase_ChiTiet.md](./Y2_TestPlan_va_TestCase_ChiTiet.md) và [docs/AKA_System_TestCases.csv](./AKA_System_TestCases.csv).
