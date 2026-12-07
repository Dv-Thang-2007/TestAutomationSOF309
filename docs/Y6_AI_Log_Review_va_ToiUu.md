# Minh chứng AI Review Code & Đề xuất Cải tiến (Y6 - Giai đoạn 5)

> **Mục tiêu**: Yêu cầu AI rà soát toàn bộ mã nguồn kiểm thử (`src/test/java/aka/**`), cấu hình Maven (`pom.xml`), TestNG (`testng.xml`) và CI/CD (`.github/workflows/ci-tests.yml`), sau đó sinh viên đánh giá và đưa ra quyết định áp dụng.

---

## 1. Prompt yêu cầu AI Review Code
```text
Vai trò: Bạn là Principal QA Architect.
Hãy review toàn bộ code kiểm thử của dự án aka-system gồm:
- Các lớp JUnit 5 MockMvc trong src/test/java/aka/controller và aka/admin/controller
- Các lớp Page Object & Selenium TestNG trong src/test/java/aka/selenium
- Cấu hình pom.xml, testng.xml và .github/workflows/ci-tests.yml

Hãy liệt kê các điểm yếu/rủi ro tiềm ẩn và đề xuất cải tiến cụ thể (kèm mức độ ưu tiên).
```

---

## 2. Danh sách đề xuất của AI & Quyết định của sinh viên

| STT | Đề xuất cải tiến từ AI | Mức độ | Quyết định của sinh viên | Lý do & Hành động đã thực hiện |
| :-: | :--- | :---: | :---: | :--- |
| **1** | **Tách file `testng-smoke.xml` riêng** thay vì chỉ dựa vào tham số `-Dgroups=smoke` để hỗ trợ chạy smoke test dễ dàng trên cả IDE lẫn CI/CD. | Cao | **Chấp nhận** | Đã tạo [testng-smoke.xml](../testng-smoke.xml) cấu hình `<include name="smoke"/>` kèm `ExtentReportListener` và tích hợp vào `.github/workflows/ci-tests.yml`. |
| **2** | **Bổ sung `@Tag("smoke")` cho các test JUnit 5 quan trọng** để `-Dgroups=smoke` hoạt động đồng nhất ở cả tầng Unit Test và tầng Selenium UI. | Trung bình | **Chấp nhận** | Đã gắn `@Tag("smoke")` cho các test cốt lõi trong `AuthControllerTest` và `AdminTeacherControllerTest`, kiểm chứng chạy `mvnw test -Dgroups=smoke` đạt 3/3 PASS. |
| **3** | **Tự động chụp ảnh màn hình (Screenshot) khi Selenium test fail** và nhúng trực tiếp vào ExtentReport để dễ debug khi chạy headless trên CI. | Cao | **Chấp nhận** | Đã triển khai trong `ExtentReportListener.onTestFailure()` lưu ảnh vào `target/extent-report/screenshots/<method>.png` và gọi `test.addScreenCaptureFromPath(...)`. |
| **4** | **Dùng dữ liệu động + tự dọn dẹp (Cleanup) trong test CRUD** để tránh lỗi trùng `username` khi chạy lặp lại nhiều lần trên cùng DB. | Cao | **Chấp nhận** | Đã áp dụng `System.currentTimeMillis() % 100000` trong `TeacherAccountCrudSeleniumTest` và thực hiện xóa tài khoản test ở `TC_UI_CRUD_06`. |
| **5** | **Chuyển Selenium CI sang dùng H2 in-memory database** thay cho SQL Server container để giảm thời gian chạy pipeline. | Thấp | **Từ chối (Giữ SQL Server)** | Dự án dùng native query/dialect SQL Server (`aka.sql` có `NVARCHAR`, `IDENTITY(1,1)`), chuyển sang H2 có thể phát sinh sai khác cú pháp SQL. Dùng container `mssql/server:2022-latest` trên GitHub Actions đảm bảo sát môi trường thật nhất. |
| **6** | **Mở rộng Selenium UI test cho các màn hình quản lý Lịch dạy & Điểm danh** ngoài Login và CRUD Giáo viên. | Trung bình | **Ghi nhận (Hướng phát triển)** | Trong phạm vi ASM yêu cầu kiểm thử đăng nhập/cấp tài khoản và CRUD 1 giao diện tự chọn (`/admin/teachers`), nhóm chức năng còn lại đã được phủ 62 test cases ở tầng Controller (JUnit 5). Sẽ mở rộng ở giai đoạn tiếp theo. |
