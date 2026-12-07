# Cơ sở tri thức nghiệp vụ (RAG Knowledge Base) - Dự án AKA System

> Tài liệu này tổng hợp đặc tả nghiệp vụ (`tailieu/business-rules.txt`) và mã nguồn thực tế (`SecurityConfig`, Controllers, DTOs, Entities) của dự án **AKA System - Kindergarten Attendance Manager**, đóng vai trò nguồn tri thức đầu vào (Retrieval-Augmented Generation - RAG) để sinh Test Plan và bộ Test Case cho **8 chức năng chính**.

---

## 1. Thông tin chung & Phân quyền (Security & Test Data)
- **Base URL**: `http://localhost:8081`
- **Tài khoản mẫu (seed trong `aka.sql`)**:
  - `ROLE_ADMIN`: `admin.trungtam@gmail.com` / `123456`
  - `ROLE_MANAGER`: `manager.long@gmail.com` / `123456`
  - `ROLE_TEACHER`: `teacher.mai@gmail.com` / `123456`
- **Ma trận phân quyền (`SecurityConfig.java`)**:
  - Public: `/`, `/auth/**`, `/css/**`, `/js/**`, `/images/**`, `/uploads/**`, `/favicon.ico`, `/error`.
  - Chỉ `ROLE_ADMIN`: `/admin/teachers/**`, `/admin/documents/**`, `/admin/system-logs/**`.
  - `ROLE_ADMIN` hoặc `ROLE_MANAGER`: `/admin/**`, `/manager/**`.
  - Chỉ `ROLE_TEACHER`: `/teacher/**`.
  - Truy cập trái quyền chuyển hướng tới `/auth/access-denied`.

---

## 2. Đặc tả 8 chức năng chính được lựa chọn

### CN1: Xác thực & Điều hướng phân quyền (`AuthController`)
- `GET /`:
  - Chưa đăng nhập hoặc `anonymousUser` -> `redirect:/auth/login`.
  - Có quyền `ROLE_ADMIN` hoặc `ROLE_MANAGER` -> `redirect:/admin/dashboard`.
  - Có quyền `ROLE_TEACHER` -> `redirect:/teacher/dashboard`.
- `GET /auth/login`:
  - Đọc cookie `remembered_username` đưa vào model `rememberedUsername`.
  - Nếu có param `?logout` -> luôn hiển thị `auth/login`.
  - Nếu đã đăng nhập (không có `?logout`) -> điều hướng theo `home()`.
- `POST /auth/login` (Spring Security `formLogin`):
  - Sai username/password hoặc bỏ trống -> quay lại `/auth/login?error`, hiển thị: `"Tên đăng nhập hoặc mật khẩu không chính xác. Vui lòng thử lại!"`.
  - Tick `remember-me` -> lưu cookie `remembered_username` (30 ngày).
- `GET /auth/access-denied` -> trả về view `auth/access-denied`.

### CN2: Quên mật khẩu & Đặt lại mật khẩu (`PasswordResetController`)
- `GET /auth/forgot-password` -> view `auth/forgot-password`.
- `POST /auth/forgot-password` (`identifier`):
  - `identifier` rỗng/trống -> `"Vui lòng nhập tên đăng nhập hoặc email!"`.
  - Không tìm thấy user (`findByUsernameOrEmail`) -> `"Không tìm thấy tài khoản tương ứng với thông tin bạn cung cấp."`.
  - User chưa có email (`teacher.email` trống và `username` không chứa `@`) -> `"Tài khoản của bạn chưa đăng ký email khôi phục. Vui lòng liên hệ Quản trị viên."`.
  - Cooldown 60 giây giữa các lần yêu cầu (`getCooldownSecondsRemaining(user, 60) > 0`) -> `"Bạn thao tác quá nhanh. Vui lòng chờ <N> giây trước khi gửi lại yêu cầu!"`.
  - Hợp lệ -> tạo token hết hạn sau **15 phút**, gửi email chứa `/auth/reset-password?token=...`.
- `GET /auth/reset-password` (`token`):
  - Thiếu/rỗng token -> `"Đường dẫn không hợp lệ hoặc thiếu mã xác thực."`.
  - Token không tồn tại hoặc hết hạn -> `"Liên kết đặt lại mật khẩu không hợp lệ hoặc đã hết hạn (sau 15 phút). Vui lòng yêu cầu lại."`.
- `POST /auth/reset-password` (`token`, `password`, `confirmPassword`):
  - `password` < 6 ký tự -> `"Mật khẩu mới phải có tối thiểu 6 ký tự."`.
  - `password != confirmPassword` -> `"Xác nhận mật khẩu mới không trùng khớp."`.
  - Hợp lệ -> cập nhật mật khẩu, xóa token đã dùng, `redirect:/auth/login?resetSuccess`.

### CN3: Quản lý Tài khoản & Hồ sơ Giáo viên — CRUD (`AdminTeacherController`)
*(Đặc thù: Hệ thống không mở `/register` công khai; Admin cấp tài khoản mới trực tiếp qua `/admin/teachers/new`)*
- `GET /admin/teachers`: Danh sách `users`, hỗ trợ param `showAdd`, `editId`.
- `GET /admin/teachers/new`, `GET /admin/teachers/edit/{id}`: Form thêm/sửa; nếu `id` không tồn tại -> `redirect:/admin/teachers`.
- `POST /admin/teachers/new` (`TeacherForm`):
  - `name` (`@NotBlank`): `"Họ và tên Giáo viên không được để trống!"`.
  - `email` (`@Email`): `"Email không đúng định dạng!"`.
  - Nếu `username` trống -> tự lấy `email` hoặc `"user" + timestamp`.
  - Trùng `username` (`existsByUsername`) -> `"Email / Tên đăng nhập '<username>' đã tồn tại trong hệ thống!"`.
  - Mật khẩu bỏ trống -> mặc định `"123456"`, mã hóa BCrypt. Role mặc định `ROLE_TEACHER`.
  - Thành công -> lưu `Teacher` (`status="active"`) và `User` (`enabled=true`), flash `"Tạo tài khoản và hồ sơ mới cho '<name>' thành công!"`.
- `POST /admin/teachers/edit/{id}`:
  - Không tìm thấy user -> `"Không tìm thấy tài khoản!"`.
  - Cập nhật `Teacher` (tạo mới nếu user chưa liên kết), đổi `password` nếu không rỗng, đổi `RoleName`.
  - Thành công -> flash `"Cập nhật tài khoản '<name>' thành công!"`.
- `POST /admin/teachers/delete/{id}`:
  - Thành công -> xóa `User` và `Teacher`, flash `"Xóa tài khoản thành công!"`.
  - Lỗi ràng buộc khóa ngoại -> `"Không thể xóa tài khoản này vì đã có dữ liệu giảng dạy/chấm công liên quan!"`.

### CN4: Quản lý Trường Mầm Non & Lớp học (`AdminSchoolController`)
- `GET /admin/schools` -> trả về danh sách `schools` và `classes`.
- `POST /admin/schools/new` (`SchoolForm`): `name` (`@NotBlank`: `"Tên Trường Mầm Non không được để trống!"`), lưu `School` -> flash `"Thêm trường mầm non mới thành công!"`.
- `POST /admin/classes/new` (`SchoolClassForm`):
  - `schoolId` (`@NotNull`: `"Vui lòng chọn Trường mầm non!"`), `name` (`@NotBlank`: `"Tên Lớp học không được để trống!"`), `studentCount` (`@Min(1)`: `"Sĩ số học sinh phải lớn hơn 0!"`), `standardPeriods` (`@Min(1)`: `"Số tiết chuẩn phải lớn hơn 0!"`).
  - `schoolId` không tồn tại -> `"Không tìm thấy Trường mầm non đã chọn!"`.
  - Hợp lệ -> lưu `SchoolClass` -> flash `"Thêm lớp học mới thành công!"`.

### CN5: Phân công & Cập nhật Lịch giảng dạy (`AdminScheduleController`)
- `GET /admin/schedules`, `GET /admin/schedules/new`, `GET /admin/schedules/edit/{id}`.
- `POST /admin/schedules/new` (`ScheduleForm`):
  - Bắt buộc: `teacherId`, `schoolId`, `classId`, `dayOfWeek`, `session`.
  - `periods`: `@Min(1)` (`"Số tiết chuẩn tối thiểu là 1!"`), `@Max(10)` (`"Số tiết chuẩn tối đa là 10!"`).
  - **Rule 1 (Trùng lịch Giáo viên)**: 1 GV không thể dạy 2 nơi cùng `dayOfWeek` & `session` -> `"TRÙNG LỊCH GIÁO VIÊN: ..."`.
  - **Rule 2 (Trùng lịch Lớp học)**: 1 Lớp không thể xếp 2 ca/GV cùng `dayOfWeek` & `session` -> `"TRÙNG LỊCH LỚP HỌC: ..."`.
  - Quy đổi giờ dạy: `Ca 1` (08:00-09:30), `Ca 2` (09:30-11:00), `Ca 3` (14:00-15:30), `Ca 4` (15:30-17:00).
- `POST /admin/schedules/edit/{id}`: Kiểm tra trùng lịch loại trừ chính `id` hiện tại (`...AndIdNot`).
- `POST /admin/schedules/delete/{id}`: Xóa lịch hoặc báo lỗi nếu đã có dữ liệu điểm danh.

### CN6: Điểm danh Chấm công & Phê duyệt (`TeacherAttendanceController` & `AdminAttendanceController`)
- `POST /teacher/attendance/new` (`AttendanceForm`):
  - Phải liên kết hồ sơ `Teacher` -> nếu null: `"Tài khoản của bạn chưa liên kết với hồ sơ Giáo viên!"`.
  - Validate `schoolId`, `classId`, `session`, `periods` (1..10), `selfieFile` không rỗng (`"Vui lòng đính kèm ảnh xác minh điểm danh!"`).
  - Phải khớp lịch phân công `(schoolId, classId, session)` của giáo viên -> `"Bạn không có lịch giảng dạy được phân công cho Trường, Lớp và Ca dạy này!"`.
  - **Chống điểm danh trùng trong ngày**: `existsByTeacherIdAndSchoolIdAndSchoolClassIdAndSessionAndDate(...)` -> `"Ca dạy này đã được điểm danh trong ngày hôm nay rồi!"`.
  - Upload ảnh qua `CloudinaryService` (fallback `FileUploadUtils`), lưu `Attendance` với `status = "PENDING"`.
- `POST /admin/attendances/approve/{id}` -> `status = "APPROVED"`, thông báo GV (`PHÊ DUYỆT`).
- `POST /admin/attendances/reject/{id}` -> `status = "REJECTED"`, thông báo GV (`TỪ CHỐI`).

### CN7: Yêu cầu Xin nghỉ / Đổi ca & Phê duyệt (`TeacherChangeRequestController` & `AdminChangeRequestController`)
- `POST /teacher/change-requests/new` (`ChangeRequestForm`):
  - Phải liên kết `Teacher`.
  - Validate `requestType`, `session`, `reason` (`@NotBlank`).
  - Quy đổi `date` sang `dayOfWeek` (2 = Thứ 2 .. 8 = Chủ nhật).
  - **Ràng buộc lịch dạy**: GV phải có lịch phân công vào `dayOfWeek` + `session` (và `schoolId` nếu chọn) -> `"KHÔNG CÓ LỊCH DẠY: Bạn không có ca dạy nào được phân công vào <Thứ> (<Ca>)! Không thể gửi yêu cầu xin nghỉ."`.
  - Hợp lệ -> lưu `ChangeRequest` (`status = "pending"`), thông báo Admin.
- `POST /admin/change-requests/approve/{id}` -> `status = "approved"`, thông báo GV.
- `POST /admin/change-requests/reject/{id}` -> `status = "rejected"`, thông báo GV.

### CN8: Khiếu nại Tiết dạy & Xử lý Khiếu nại (`TeacherComplaintController` & `AdminComplaintController`)
- `POST /teacher/complaints/new` (`ComplaintForm`):
  - Phải liên kết `Teacher`.
  - Validate `attendanceId`, `content` (`@NotBlank`), `expectedPeriods` (1..10).
  - **Chống trùng khiếu nại**: `existsByAttendanceId(attendanceId)` -> `"TRÙNG LỊCH KHIẾU NẠI: Buổi dạy này đã được gửi khiếu nại trước đó! Vui lòng không gửi lặp lại."`.
  - Hợp lệ -> lưu `Complaint` (`status = 0`), thông báo Admin.
- `POST /admin/complaints/approve/{id}` -> `complaint.status = 1`, cập nhật `attendance.periods = expectedPeriods` và `attendance.status = "APPROVED"`, thông báo GV.
- `POST /admin/complaints/reject/{id}` -> `complaint.status = 2` (giữ nguyên `Attendance`), thông báo GV.
