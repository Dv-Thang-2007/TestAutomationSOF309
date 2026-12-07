# Tài liệu Test Plan & Bộ Test Case Chi Tiết (Y2 - Hoàn thiện sau Y3/Y4)

> **Dự án**: AKA System - Kindergarten Attendance Manager (`aka-system`)  
> **Cơ sở sinh tài liệu**: Áp dụng **Gen AI + kỹ thuật RAG** từ đặc tả nghiệp vụ (`tailieu/business-rules.txt`, `docs/rag-business-rules.md`) và rà soát đối chiếu mã nguồn Controller/DTO thực tế (xem minh chứng Prompt & Chỉnh sửa tại [Y2_AI_RAG_Prompt_va_ChinhSua.md](./Y2_AI_RAG_Prompt_va_ChinhSua.md)).

---

## PHẦN 1: TEST PLAN NGẮN GỌN

### 1.1. Mục tiêu kiểm thử
- Xác minh tính đúng đắn về mặt logic xử lý, ràng buộc nghiệp vụ (business rules), validation đầu vào và luồng điều hướng của **8 chức năng chính** trong dự án `aka-system` ở cấp độ Controller (JUnit 5 + MockMvc) và giao diện người dùng thực tế (Selenium WebDriver + TestNG).
- Phát hiện sớm lỗi sai validation, lỗi trùng lịch, lỗi điểm danh/khiếu nại trùng lặp, lỗi phân quyền truy cập và đảm bảo độ tin cậy trước khi đóng gói sản phẩm.

### 1.2. Phạm vi kiểm thử (8 chức năng chính được lựa chọn)
| STT | Chức năng chính | Controller / Thành phần phụ trách |
| :---: | :--- | :--- |
| **CN1** | Xác thực & Điều hướng phân quyền | `AuthController` (`home`, `login`, `denied`), `SecurityConfig` |
| **CN2** | Quên mật khẩu & Đặt lại mật khẩu | `PasswordResetController` (`forgot`, `send`, `reset`, `update`) |
| **CN3** | Quản lý Tài khoản & Hồ sơ Giáo viên (CRUD & Cấp tài khoản) | `AdminTeacherController` (`list`, `showCreateForm`, `showEditForm`, `create`, `edit`, `delete`) |
| **CN4** | Quản lý Trường Mầm Non & Lớp học | `AdminSchoolController` (`list`, `createSchool`, `createClass`) |
| **CN5** | Phân công & Cập nhật Lịch giảng dạy | `AdminScheduleController` (`list`, `create`, `update`, `delete`) |
| **CN6** | Điểm danh Chấm công & Phê duyệt Điểm danh | `TeacherAttendanceController` (`submit`), `AdminAttendanceController` (`approve`, `reject`) |
| **CN7** | Yêu cầu Xin nghỉ / Đổi ca & Phê duyệt | `TeacherChangeRequestController` (`submit`), `AdminChangeRequestController` (`approve`, `reject`) |
| **CN8** | Khiếu nại Tiết dạy & Xử lý Khiếu nại | `TeacherComplaintController` (`submit`), `AdminComplaintController` (`approve`, `reject`) |

### 1.3. Kỹ thuật thiết kế Test Case áp dụng
1. **Phân vùng tương đương (Equivalence Partitioning - EP)**: Chia dữ liệu đầu vào thành các lớp hợp lệ và không hợp lệ (định dạng email, role hợp lệ, session `Ca 1..Ca 4`, loại yêu cầu...).
2. **Phân tích giá trị biên (Boundary Value Analysis - BVA)**: Kiểm tra các ngưỡng biên như độ dài mật khẩu tối thiểu (`5` vs `6` ký tự), số tiết chuẩn/khiếu nại (`0`, `1`, `10`, `11`), sĩ số học sinh (`0`, `1`), thời gian cooldown (`60s`), thời hạn token (`15 phút`).
3. **Bảng quyết định (Decision Table - DT)**: Kết hợp nhiều điều kiện nghiệp vụ (trùng lịch Giáo viên vs trùng lịch Lớp học; trạng thái đăng nhập + `?logout` + cookie; có lịch phân công + đã điểm danh hôm nay).
4. **Chuyển đổi trạng thái (State Transition - ST)**: Vòng đời trạng thái của Điểm danh (`PENDING -> APPROVED / REJECTED`), Xin nghỉ (`pending -> approved / rejected`), Khiếu nại (`0 -> 1 / 2`).
5. **Đoán lỗi (Error Guessing - EG)**: Khoảng trắng toàn bộ, thiếu liên kết hồ sơ `Teacher`, file ảnh selfie rỗng, trùng username, ràng buộc khóa ngoại khi xóa.

### 1.4. Môi trường & Công cụ kiểm thử
- **Ngôn ngữ & Framework**: Java 17, Spring Boot 3.2.5, Spring Security 6, Maven 3.9.16.
- **Kiểm thử Controller (Y3)**: **JUnit 5 (Jupiter)** + **Mockito** + **Spring MockMvc (`standaloneSetup`)**.
- **Kiểm thử UI tự động (Y4)**: **Selenium WebDriver 4.27.0** + **TestNG 7.10.2** + **Page Object Model (POM)** + **ExtentReports 5.1.2** trên trình duyệt Google Chrome (`http://localhost:8081`, CSDL SQL Server `aka`).

### 1.5. Tiêu chí Entry & Exit
- **Entry Criteria**: Source code build thành công (`mvn test-compile`), có đặc tả nghiệp vụ RAG (`docs/rag-business-rules.md`), CSDL `aka` có seed data chuẩn bị cho UI test.
- **Exit Criteria**: 100% test script JUnit 5 (Y3) và Selenium UI (Y4) thực thi đạt trạng thái `PASS`, không còn lỗi nghiêm trọng chưa được xử lý, bộ Test Case được cập nhật đầy đủ `Actual Result` và `Status`.

---

## PHẦN 2: BỘ TEST CASE CHI TIẾT (62 CONTROLLER TEST CASES - Y2 & Y3)

### CN1: Xác thực & Điều hướng phân quyền (`AuthController`)
| Mã TC | Phương thức | Kỹ thuật | Tiền điều kiện | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế (Y3) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_CN1_01` | `GET /` (`home`) | EP | Chưa đăng nhập (`anonymousUser`) | Session không có user | Gửi `GET /` | Redirect 3xx tới `/auth/login` | Redirect 302 tới `/auth/login` | **PASS** |
| `TC_CN1_02` | `GET /` (`home`) | DT | Đã đăng nhập | Role = `ROLE_ADMIN` | Gửi `GET /` | Redirect 3xx tới `/admin/dashboard` | Redirect 302 tới `/admin/dashboard` | **PASS** |
| `TC_CN1_03` | `GET /` (`home`) | DT | Đã đăng nhập | Role = `ROLE_MANAGER` | Gửi `GET /` | Redirect 3xx tới `/admin/dashboard` | Redirect 302 tới `/admin/dashboard` | **PASS** |
| `TC_CN1_04` | `GET /` (`home`) | DT | Đã đăng nhập | Role = `ROLE_TEACHER` | Gửi `GET /` | Redirect 3xx tới `/teacher/dashboard` | Redirect 302 tới `/teacher/dashboard` | **PASS** |
| `TC_CN1_05` | `GET /auth/login` (`login`) | EP | Chưa đăng nhập | Cookie `remembered_username=teacher.mai@gmail.com` | Gửi `GET /auth/login` | Status 200, view `auth/login`, model `rememberedUsername` đúng giá trị cookie | Status 200, view `auth/login`, model khớp | **PASS** |
| `TC_CN1_06` | `GET /auth/login` (`login`) | DT | SecurityContext còn auth | Param `logout`, cookie `remembered_username` | Gửi `GET /auth/login?logout` | Status 200, luôn trả về `auth/login` kèm `rememberedUsername` | Status 200, view `auth/login`, model khớp | **PASS** |
| `TC_CN1_07` | `GET /auth/login` (`login`) | DT | Đã đăng nhập `ROLE_ADMIN` | Không có param `logout` | Gửi `GET /auth/login` | Redirect 3xx tới `/admin/dashboard` | Redirect 302 tới `/admin/dashboard` | **PASS** |
| `TC_CN1_08` | `GET /auth/access-denied` (`denied`) | EP | Người dùng truy cập trái quyền | Không | Gửi `GET /auth/access-denied` | Status 200, trả về view `auth/access-denied` | Status 200, view `auth/access-denied` | **PASS** |

---

### CN2: Quên mật khẩu & Đặt lại mật khẩu (`PasswordResetController`)
| Mã TC | Phương thức | Kỹ thuật | Tiền điều kiện | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế (Y3) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_CN2_01` | `GET /auth/forgot-password` (`forgot`) | EP | Không | Không | Gửi `GET /auth/forgot-password` | Status 200, view `auth/forgot-password` | Status 200, view `auth/forgot-password` | **PASS** |
| `TC_CN2_02` | `POST /auth/forgot-password` (`send`) | EG | Đang ở trang quên mật khẩu | `identifier="   "` | Gửi `POST /auth/forgot-password` | Ở lại `auth/forgot-password`, model `error = "Vui lòng nhập tên đăng nhập hoặc email!"` | Trả về đúng thông báo lỗi | **PASS** |
| `TC_CN2_03` | `POST /auth/forgot-password` (`send`) | EP | Tài khoản không tồn tại | `identifier="unknown@gmail.com"` | Gửi `POST /auth/forgot-password` | Model `error = "Không tìm thấy tài khoản tương ứng với thông tin bạn cung cấp."` | Trả về đúng thông báo lỗi | **PASS** |
| `TC_CN2_04` | `POST /auth/forgot-password` (`send`) | DT | User tồn tại nhưng `teacher=null` và `username` không chứa `@` | `identifier="teacher_no_email"` | Gửi `POST /auth/forgot-password` | Model `error = "Tài khoản của bạn chưa đăng ký email khôi phục. Vui lòng liên hệ Quản trị viên."` | Trả về đúng thông báo lỗi | **PASS** |
| `TC_CN2_05` | `POST /auth/forgot-password` (`send`) | BVA | User vừa yêu cầu trước đó (`cooldown=45s`) | `identifier="teacher.mai@gmail.com"` | Gửi `POST /auth/forgot-password` | Model `error` yêu cầu chờ 45 giây, không gọi `emailService` | Trả về đúng thông báo chờ 45s, `emailService` không được gọi | **PASS** |
| `TC_CN2_06` | `POST /auth/forgot-password` (`send`) | EP | User có email, hết cooldown (`0s`) | `identifier="teacher.mai@gmail.com"` | Gửi `POST /auth/forgot-password` | Tạo token, gọi `sendPasswordResetEmail`, model có `success` | Tạo token, gửi email thành công, model có `success` | **PASS** |
| `TC_CN2_07` | `GET /auth/reset-password` (`reset`) | EP/BVA | Token trống hoặc hết hạn (>15 phút) | `token=""` và `token="expired-token"` | Gửi `GET /auth/reset-password` | Trả về `auth/reset-password` với thông báo lỗi token không hợp lệ/hết hạn | Trả về đúng thông báo lỗi cho cả 2 trường hợp | **PASS** |
| `TC_CN2_08` | `GET /auth/reset-password` (`reset`) | EP | Token hợp lệ, còn hạn | `token="good-token"` | Gửi `GET /auth/reset-password?token=good-token` | Trả về `auth/reset-password` kèm model `token="good-token"` | Status 200, model `token="good-token"` | **PASS** |
| `TC_CN2_09` | `POST /auth/reset-password` (`update`) | BVA | Token hợp lệ | `password="12345"` (5 ký tự), `confirmPassword="12345"` | Gửi `POST /auth/reset-password` | Ở lại `auth/reset-password`, `error = "Mật khẩu mới phải có tối thiểu 6 ký tự."` | Trả về đúng thông báo lỗi biên 5 ký tự | **PASS** |
| `TC_CN2_10` | `POST /auth/reset-password` (`update`) | EP | Token hợp lệ | `password="123456"`, `confirmPassword="654321"` | Gửi `POST /auth/reset-password` | Ở lại `auth/reset-password`, `error = "Xác nhận mật khẩu mới không trùng khớp."` | Trả về đúng thông báo lỗi không khớp | **PASS** |
| `TC_CN2_11` | `POST /auth/reset-password` (`update`) | EP/ST | Token hợp lệ | `password="newpass123"`, `confirmPassword="newpass123"` | Gửi `POST /auth/reset-password` | Gọi `updatePassword`, `deleteToken`, redirect `/auth/login?resetSuccess` | Cập nhật mật khẩu, xóa token, redirect đúng | **PASS** |

---

### CN3: Quản lý Tài khoản & Hồ sơ Giáo viên — CRUD (`AdminTeacherController`)
| Mã TC | Phương thức | Kỹ thuật | Tiền điều kiện | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế (Y3) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_CN3_01` | `GET /admin/teachers` (`list`) | EP | Đã đăng nhập Admin | `showAdd=true`, `editId=1` | Gửi `GET /admin/teachers` | Status 200, view `admin/teacher/list`, có `users`, `showAdd=true`, `editUser` | Status 200, model đầy đủ | **PASS** |
| `TC_CN3_02` | `GET /admin/teachers/edit/{id}` | EP | Đã đăng nhập Admin | `id=99` (không tồn tại) & `id=1` (tồn tại) | Gửi `GET /admin/teachers/edit/{id}` | `id=99` -> redirect `/admin/teachers`; `id=1` -> view `admin/teacher/form` | Redirect và trả form chính xác | **PASS** |
| `TC_CN3_03` | `POST /admin/teachers/new` (`create`) | EG | Form thêm mới | `name=""`, `username="newuser@gmail.com"` | Gửi `POST /admin/teachers/new` | Redirect `/admin/teachers`, flash `error = "Họ và tên Giáo viên không được để trống!"` | Redirect kèm đúng flash error | **PASS** |
| `TC_CN3_04` | `POST /admin/teachers/new` (`create`) | EP | Form thêm mới | `name="Nguyễn Văn Test"`, `email="invalid-email-format"` | Gửi `POST /admin/teachers/new` | Redirect `/admin/teachers`, flash `error = "Email không đúng định dạng!"` | Redirect kèm đúng flash error | **PASS** |
| `TC_CN3_05` | `POST /admin/teachers/new` (`create`) | EG | `teacher.mai@gmail.com` đã tồn tại | `username="teacher.mai@gmail.com"`, `name="Nguyễn Thị Mai"` | Gửi `POST /admin/teachers/new` | Flash `error = "Email / Tên đăng nhập 'teacher.mai@gmail.com' đã tồn tại trong hệ thống!"` | Redirect kèm đúng flash error | **PASS** |
| `TC_CN3_06` | `POST /admin/teachers/new` (`create`) | DT | Username chưa tồn tại | `username="gv.moi@gmail.com"`, `name="Giáo Viên Mới"`, `password=""` | Gửi `POST /admin/teachers/new` | Mã hóa mật khẩu mặc định `"123456"`, lưu `Teacher` & `User`, flash `success` | Lưu đúng password mã hóa, `ROLE_TEACHER`, flash `success` | **PASS** |
| `TC_CN3_07` | `POST /admin/teachers/edit/{id}` (`edit`) | EP | User `id=1` tồn tại | `name="Tên Mới"`, `email="moi@gmail.com"`, `password="newpass"`, `role="ROLE_MANAGER"` | Gửi `POST /admin/teachers/edit/1` | Cập nhật `Teacher` & `User`, mã hóa mật khẩu mới, đổi role, flash `success` | Cập nhật đầy đủ và flash `success` | **PASS** |
| `TC_CN3_08` | `POST /admin/teachers/edit/{id}` (`edit`) | EP | User `id=999` không tồn tại | `id=999`, `name="Tên Bất Kỳ"` | Gửi `POST /admin/teachers/edit/999` | Flash `error = "Không tìm thấy tài khoản!"` | Trả về đúng flash `error` | **PASS** |
| `TC_CN3_09` | `POST /admin/teachers/delete/{id}` (`delete`) | EP | User `id=5` tồn tại, không vướng FK | `id=5` | Gửi `POST /admin/teachers/delete/5` | Xóa `User` và `Teacher`, flash `success = "Xóa tài khoản thành công!"` | Gọi xóa cả `User` & `Teacher`, flash `success` | **PASS** |
| `TC_CN3_10` | `POST /admin/teachers/delete/{id}` (`delete`) | EG | User `id=1` có dữ liệu chấm công (FK) | `id=1` | Gửi `POST /admin/teachers/delete/1` | Bắt exception, flash `error` không thể xóa vì có dữ liệu liên quan | Trả về đúng flash `error` | **PASS** |

---

### CN4: Quản lý Trường Mầm Non & Lớp học (`AdminSchoolController`)
| Mã TC | Phương thức | Kỹ thuật | Tiền điều kiện | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế (Y3) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_CN4_01` | `GET /admin/schools` (`list`) | EP | Đã đăng nhập Admin/Manager | Không | Gửi `GET /admin/schools` | Status 200, view `admin/school/list`, model có `schools`, `classes` | Status 200, model đầy đủ | **PASS** |
| `TC_CN4_02` | `POST /admin/schools/new` (`createSchool`) | EG | Đang ở form thêm trường | `name="  "`, `address="Quận 1"` | Gửi `POST /admin/schools/new` | Flash `error = "Tên Trường Mầm Non không được để trống!"` | Redirect kèm đúng flash error | **PASS** |
| `TC_CN4_03` | `POST /admin/schools/new` (`createSchool`) | EP | Dữ liệu hợp lệ | `name="Mầm Non Ánh Dương"`, `address="Quận 7, TP.HCM"` | Gửi `POST /admin/schools/new` | Lưu `School`, flash `success = "Thêm trường mầm non mới thành công!"` | Lưu `School` thành công, flash `success` | **PASS** |
| `TC_CN4_04` | `POST /admin/classes/new` (`createClass`) | BVA | Đang ở form thêm lớp | `schoolId=1`, `name="Lớp Mầm 1"`, `studentCount=0` | Gửi `POST /admin/classes/new` | Flash `error = "Sĩ số học sinh phải lớn hơn 0!"` | Trả về đúng flash error | **PASS** |
| `TC_CN4_05` | `POST /admin/classes/new` (`createClass`) | EP | Trường `id=99` không tồn tại | `schoolId=99`, `name="Lớp Mầm 1"`, `studentCount=25` | Gửi `POST /admin/classes/new` | Flash `error = "Không tìm thấy Trường mầm non đã chọn!"` | Trả về đúng flash error | **PASS** |
| `TC_CN4_06` | `POST /admin/classes/new` (`createClass`) | EP | Trường `id=1` tồn tại | `schoolId=1`, `name="Lớp Lá 2"`, `studentCount=30`, `standardPeriods=2` | Gửi `POST /admin/classes/new` | Lưu `SchoolClass`, flash `success = "Thêm lớp học mới thành công!"` | Lưu `SchoolClass` đúng `studentCount=30`, flash `success` | **PASS** |

---

### CN5: Phân công & Cập nhật Lịch giảng dạy (`AdminScheduleController`)
| Mã TC | Phương thức | Kỹ thuật | Tiền điều kiện | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế (Y3) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_CN5_01` | `GET /admin/schedules` (`list`) | EP | Đã đăng nhập Admin/Manager | Không | Gửi `GET /admin/schedules` | Status 200, view `admin/schedule/list`, có `schedules`, `teachers`, `schools`, `classes` | Status 200, model đầy đủ | **PASS** |
| `TC_CN5_02` | `POST /admin/schedules/new` (`create`) | BVA | Form phân công lịch | `periods=11` (vượt max 10) | Gửi `POST /admin/schedules/new` | Flash `error = "Số tiết chuẩn tối đa là 10!"`, không lưu | Trả về đúng flash error biên | **PASS** |
| `TC_CN5_03` | `POST /admin/schedules/new` (`create`) | DT | GV 1 đã có lịch Thứ 2 - Ca 1 | `teacherId=1`, `dayOfWeek=2`, `session="Ca 1"` | Gửi `POST /admin/schedules/new` | Flash `error` bắt đầu bằng `"TRÙNG LỊCH GIÁO VIÊN: ..."`, không lưu | Phát hiện trùng lịch GV, không gọi `save` | **PASS** |
| `TC_CN5_04` | `POST /admin/schedules/new` (`create`) | DT | Lớp 2 đã có lịch Thứ 3 - Ca 2 | `teacherId=1`, `classId=2`, `dayOfWeek=3`, `session="Ca 2"` | Gửi `POST /admin/schedules/new` | Flash `error` bắt đầu bằng `"TRÙNG LỊCH LỚP HỌC: ..."`, không lưu | Phát hiện trùng lịch Lớp, không gọi `save` | **PASS** |
| `TC_CN5_05` | `POST /admin/schedules/new` (`create`) | EP | Không trùng lịch | `teacherId=1`, `schoolId=1`, `classId=1`, `dayOfWeek=2`, `session="Ca 1"`, `periods=2` | Gửi `POST /admin/schedules/new` | Lưu `Schedule` với `startTime=08:00`, `endTime=09:30`, flash `success` | Lưu đúng `08:00-09:30`, flash `success` | **PASS** |
| `TC_CN5_06` | `POST /admin/schedules/edit/{id}` (`update`) | EP | Lịch `id=10` tồn tại, không trùng | `dayOfWeek=4`, `session="Ca 3"`, `periods=3` | Gửi `POST /admin/schedules/edit/10` | Cập nhật `startTime=14:00`, `endTime=15:30`, flash `success` | Cập nhật đúng `14:00-15:30`, flash `success` | **PASS** |
| `TC_CN5_07` | `POST /admin/schedules/edit/{id}` (`update`) | DT | Trùng lịch GV với lịch khác (`id != 10`) | `teacherId=1`, `dayOfWeek=5`, `session="Ca 4"` | Gửi `POST /admin/schedules/edit/10` | Flash `error = "TRÙNG LỊCH GIÁO VIÊN: ..."` | Chặn cập nhật và báo lỗi | **PASS** |
| `TC_CN5_08` | `POST /admin/schedules/delete/{id}` (`delete`) | EP | `id=10` tồn tại; `id=99` không tồn tại | `id=10` & `id=99` | Gửi `POST /admin/schedules/delete/{id}` | `id=10` -> xóa & flash `success`; `id=99` -> flash `error = "Không tìm thấy lịch dạy!"` | Xử lý đúng cả 2 trường hợp | **PASS** |

---

### CN6: Điểm danh Chấm công & Phê duyệt (`TeacherAttendanceController` & `AdminAttendanceController`)
| Mã TC | Phương thức | Kỹ thuật | Tiền điều kiện | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế (Y3) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_CN6_01` | `POST /teacher/attendance/new` (`submit`) | EG | User đăng nhập chưa gán `Teacher` | `schoolId=1`, `classId=1`, `session="Ca 1"`, file hợp lệ | Gửi multipart `POST /teacher/attendance/new` | Trả về form kèm `error = "Tài khoản của bạn chưa liên kết với hồ sơ Giáo viên!"` | Trả về đúng thông báo lỗi | **PASS** |
| `TC_CN6_02` | `POST /teacher/attendance/new` (`submit`) | EG | Đã liên kết `Teacher` | `selfieFile` rỗng (`0 bytes`) | Gửi multipart `POST /teacher/attendance/new` | Trả về form kèm `error = "Vui lòng đính kèm ảnh xác minh điểm danh!"` | Trả về đúng thông báo lỗi | **PASS** |
| `TC_CN6_03` | `POST /teacher/attendance/new` (`submit`) | DT | GV không có lịch ở trường/lớp/ca chọn | `schoolId=1`, `classId=1`, `session="Ca 1"`, file hợp lệ | Gửi multipart `POST /teacher/attendance/new` | Báo lỗi `"Bạn không có lịch giảng dạy được phân công cho Trường, Lớp và Ca dạy này!"` | Trả về đúng thông báo lỗi | **PASS** |
| `TC_CN6_04` | `POST /teacher/attendance/new` (`submit`) | DT | Có lịch khớp nhưng đã điểm danh hôm nay | `schoolId=1`, `classId=1`, `session="Ca 1"`, `date=today` | Gửi multipart `POST /teacher/attendance/new` | Báo lỗi `"Ca dạy này đã được điểm danh trong ngày hôm nay rồi!"`, không lưu | Chặn điểm danh trùng trong ngày | **PASS** |
| `TC_CN6_05` | `POST /teacher/attendance/new` (`submit`) | EP/ST | Có lịch khớp, chưa điểm danh hôm nay | `schoolId=1`, `classId=1`, `session="Ca 1"`, `periods=2`, `selfieFile` hợp lệ | Gửi multipart `POST /teacher/attendance/new` | Upload ảnh, lưu `Attendance` với `status="PENDING"`, redirect `/teacher/attendance` | Lưu `PENDING` với URL Cloudinary, redirect đúng | **PASS** |
| `TC_CN6_06` | `POST /admin/attendances/approve/{id}` | ST | Bản ghi điểm danh `id=100` đang `PENDING` | `id=100` | Gửi `POST /admin/attendances/approve/100` | Cập nhật `status="APPROVED"`, thông báo GV (`PHÊ DUYỆT`), redirect `/admin/attendances` | Đổi sang `APPROVED` và gửi thông báo | **PASS** |
| `TC_CN6_07` | `POST /admin/attendances/reject/{id}` | ST | Bản ghi điểm danh `id=101` đang `PENDING` | `id=101` | Gửi `POST /admin/attendances/reject/101` | Cập nhật `status="REJECTED"`, thông báo GV (`TỪ CHỐI`), redirect `/admin/attendances` | Đổi sang `REJECTED` và gửi thông báo | **PASS** |

---

### CN7: Yêu cầu Xin nghỉ / Đổi ca & Phê duyệt (`TeacherChangeRequestController` & `AdminChangeRequestController`)
| Mã TC | Phương thức | Kỹ thuật | Tiền điều kiện | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế (Y3) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_CN7_01` | `POST /teacher/change-requests/new` (`submit`) | EG | User chưa liên kết `Teacher` | `requestType="LEAVE"`, `session="Ca 1"`, `reason="Nghỉ ốm"` | Gửi `POST /teacher/change-requests/new` | Redirect `/teacher/change-requests`, flash `error = "Tài khoản chưa liên kết với hồ sơ Giáo viên!"` | Redirect kèm đúng flash error | **PASS** |
| `TC_CN7_02` | `POST /teacher/change-requests/new` (`submit`) | EP | Đã liên kết `Teacher` | `reason=""` | Gửi `POST /teacher/change-requests/new` | Redirect `/teacher/change-requests/new`, flash `error = "Vui lòng nhập lý do chi tiết!"` | Redirect kèm đúng flash error | **PASS** |
| `TC_CN7_03` | `POST /teacher/change-requests/new` (`submit`) | DT | GV không có lịch dạy vào Thứ 4 (2026-11-25) Ca 1 | `schoolId=1`, `date="2026-11-25"`, `session="Ca 1"`, `reason="Xin nghỉ"` | Gửi `POST /teacher/change-requests/new` | Redirect `/teacher/change-requests`, flash `error` bắt đầu `"KHÔNG CÓ LỊCH DẠY: ... Thứ 4 (Ca 1)..."` | Chặn gửi đơn khi không có lịch | **PASS** |
| `TC_CN7_04` | `POST /teacher/change-requests/new` (`submit`) | EP/ST | GV có lịch dạy Thứ 4 Ca 1 | `schoolId=1`, `date="2026-11-25"`, `session="Ca 1"`, `reason="Xin nghỉ có việc gia đình"` | Gửi `POST /teacher/change-requests/new` | Lưu `ChangeRequest` (`status="pending"`), thông báo Admin, flash `success` | Lưu `pending`, bắn thông báo Admin | **PASS** |
| `TC_CN7_05` | `POST /admin/change-requests/approve/{id}` | ST | Đơn `id=5` đang `pending` | `id=5` | Gửi `POST /admin/change-requests/approve/5` | Đổi `status="approved"`, thông báo GV (`PHÊ DUYỆT`), redirect `/admin/change-requests` | Đổi `approved` và gửi thông báo | **PASS** |
| `TC_CN7_06` | `POST /admin/change-requests/reject/{id}` | ST | Đơn `id=6` đang `pending` | `id=6` | Gửi `POST /admin/change-requests/reject/6` | Đổi `status="rejected"`, thông báo GV (`TỪ CHỐI`), redirect `/admin/change-requests` | Đổi `rejected` và gửi thông báo | **PASS** |

---

### CN8: Khiếu nại Tiết dạy & Xử lý Khiếu nại (`TeacherComplaintController` & `AdminComplaintController`)
| Mã TC | Phương thức | Kỹ thuật | Tiền điều kiện | Dữ liệu đầu vào | Các bước thực hiện | Kết quả mong đợi | Kết quả thực tế (Y3) | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- | :---: |
| `TC_CN8_01` | `POST /teacher/complaints/new` (`submit`) | EG | User chưa liên kết `Teacher` | `attendanceId=10`, `content="Thiếu tiết"`, `expectedPeriods=3` | Gửi `POST /teacher/complaints/new` | Redirect `/teacher/complaints`, flash `error = "Tài khoản chưa liên kết với hồ sơ Giáo viên!"` | Redirect kèm đúng flash error | **PASS** |
| `TC_CN8_02` | `POST /teacher/complaints/new` (`submit`) | BVA | Đã liên kết `Teacher` | `attendanceId=10`, `expectedPeriods=11` (ngoài biên 1..10) | Gửi `POST /teacher/complaints/new` | Redirect `/teacher/complaints/new`, flash `error = "Số tiết tối đa là 10!"` | Trả về đúng flash error biên | **PASS** |
| `TC_CN8_03` | `POST /teacher/complaints/new` (`submit`) | DT | Buổi dạy `id=10` đã có khiếu nại trước đó | `attendanceId=10`, `content="Dạy 3 tiết"`, `expectedPeriods=3` | Gửi `POST /teacher/complaints/new` | Redirect `/teacher/complaints`, flash `error` bắt đầu `"TRÙNG LỊCH KHIẾU NẠI: ..."` | Chặn gửi khiếu nại trùng | **PASS** |
| `TC_CN8_04` | `POST /teacher/complaints/new` (`submit`) | EP/ST | Buổi dạy `id=10` chưa có khiếu nại | `attendanceId=10`, `content="Thực tế dạy 4 tiết tăng cường"`, `expectedPeriods=4` | Gửi `POST /teacher/complaints/new` | Lưu `Complaint` (`status=0`), thông báo Admin, flash `success` | Lưu `status=0`, bắn thông báo Admin | **PASS** |
| `TC_CN8_05` | `POST /admin/complaints/approve/{id}` | ST | Khiếu nại `id=7` đang `status=0`, `expectedPeriods=4` | `id=7` | Gửi `POST /admin/complaints/approve/7` | Đổi `complaint.status=1`, cập nhật `attendance.periods=4` & `status="APPROVED"`, thông báo GV | Cập nhật cả `Complaint` và `Attendance` chính xác | **PASS** |
| `TC_CN8_06` | `POST /admin/complaints/reject/{id}` | ST | Khiếu nại `id=8` đang `status=0` | `id=8` | Gửi `POST /admin/complaints/reject/8` | Đổi `complaint.status=2`, giữ nguyên `attendance.periods=2`, thông báo GV | Đổi `status=2`, giữ nguyên `Attendance` | **PASS** |
