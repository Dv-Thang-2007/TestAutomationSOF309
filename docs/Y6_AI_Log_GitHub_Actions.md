# Minh chứng AI sinh GitHub Actions Workflow & Giải thích (Y6 - Giai đoạn 4)

> **File workflow chính thức**: [.github/workflows/ci-tests.yml](../.github/workflows/ci-tests.yml)  
> **File suite smoke**: [testng-smoke.xml](../testng-smoke.xml)

---

## 1. Prompt gửi cho AI
```text
Vai trò: Bạn là DevOps Engineer.
Dự án Maven Java 17 Spring Boot (aka-system) có 2 profile trong pom.xml:
- Profile mặc định (unit): chạy JUnit 5 (loại trừ **/selenium/**)
- Profile selenium (-Pselenium): chạy TestNG với ${suiteFile} và hỗ trợ -Dheadless=true

Hãy viết file GitHub Actions workflow (.github/workflows/ci-tests.yml) đáp ứng:
1. Tự động chạy test khi push và pull_request vào nhánh main/master.
2. Hỗ trợ chạy group smoke (cả JUnit @Tag("smoke") và TestNG group "smoke").
3. Upload báo cáo test (Surefire JUnit/TestNG và ExtentReport HTML) lên GitHub Actions Artifacts.
```

---

## 2. So sánh bản AI sinh ban đầu & Bản cuối cùng

- **Bản AI sinh ban đầu** chỉ có 1 job chạy `mvn test` và `mvn test -Pselenium -Dgroups=smoke` trực tiếp trên `ubuntu-latest`.
- **Những điểm sinh viên đã chỉnh sửa để chạy thực tế trên GitHub Actions**:
  1. Bổ sung `chmod +x mvnw` để tránh lỗi `Permission denied` trên runner Linux (`ubuntu-latest`).
  2. Bổ sung bước khởi tạo container **SQL Server 2022** (`mcr.microsoft.com/mssql/server:2022-latest`), chờ SQL Server sẵn sàng và nạp script `src/main/java/aka.sql` cho job `selenium-ui-tests`.
  3. Truyền `-Dspring.datasource.password=AkaSystem@2026` khi chạy Selenium trên CI (do SQL Server trên Linux yêu cầu mật khẩu SA đủ độ phức tạp, khác với `123` ở máy local).
  4. Tạo riêng file `testng-smoke.xml` (`<include name="smoke"/>`) và thêm trigger `workflow_dispatch` với input `test_group` (`all` / `smoke`) để giảng viên hoặc thành viên có thể kích hoạt thủ công theo nhóm.

---

## 3. File YAML hoàn chỉnh & Giải thích chi tiết

```yaml
name: AKA System CI/CD - Automated Tests

on:
  push:
    branches: [ main, master ]
  pull_request:
    branches: [ main, master ]
  workflow_dispatch:
    inputs:
      test_group:
        description: 'Nhóm test cần chạy (all hoặc smoke)'
        required: true
        default: 'smoke'
        type: choice
        options:
          - all
          - smoke
```

### Giải thích từng thành phần của Workflow:
1. **`on` (Triggers)**:
   - `push` & `pull_request` trên nhánh `main` / `master`: Tự động kích hoạt pipeline mỗi khi có code mới được đẩy lên hoặc tạo PR.
   - `workflow_dispatch`: Cho phép chạy thủ công trên tab **Actions** của GitHub và chọn `test_group = smoke` hoặc `all`.
2. **Job `unit-tests`**:
   - Dùng `actions/checkout@v4` để tải source code và `actions/setup-java@v4` cài **JDK 17 (Temurin)** kèm cache Maven (`cache: 'maven'`).
   - `./mvnw -B test -Dgroups=smoke`: Chạy riêng các test JUnit 5 gắn `@Tag("smoke")` để kiểm tra nhanh luồng cốt lõi.
   - `./mvnw -B test`: Chạy toàn bộ 63 JUnit 5 Controller Unit Tests.
   - `actions/upload-artifact@v4` (`if: always()`): Lưu toàn bộ báo cáo XML/HTML trong `target/surefire-reports/` vào artifact `junit-surefire-reports`.
3. **Job `selenium-ui-tests` (`needs: unit-tests`)**:
   - Chỉ chạy sau khi `unit-tests` thành công.
   - Khởi chạy Docker container SQL Server 2022 và nạp dữ liệu mẫu từ `src/main/java/aka.sql`.
   - Chạy `./mvnw -B test -Pselenium -DsuiteFile=testng-smoke.xml -Dheadless=true` (chế độ không giao diện Chrome Headless trên Linux).
   - Upload cả **ExtentReport** (`target/extent-report/`) và **TestNG Report** (`target/surefire-reports/`) lên artifact `selenium-testng-extent-reports` ngay cả khi có test fail (`if: always()`).
