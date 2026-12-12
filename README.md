# IT Job PTIT — Modular Monolith Backend

Phiên bản kiến trúc **Modular Monolith** (Spring Boot 3.4.3, Java 21) gộp toàn bộ chức năng từ `gateway`, `auth-service`, `candidate-service`, và `recruitment-service` vào một ứng dụng duy nhất chạy trên cổng `8080`.

## Cấu trúc package (`com.backend.itjob`)
- `common/`: JWT filter & security config (`JwtAuthenticationFilter`, `JwtService`, `SecurityConfig`), CORS, `ApiResponse`, `GlobalExceptionHandler`, `MybatisPlusConfig`, `S3FileStorageService`, `core/` (base filter/paging/utils), và Feign client tới service AI bên ngoài (`AiMatchClient`, `AiNlpClient`).
- `auth/`: Đăng ký, đăng nhập, Google OAuth, refresh token (HttpOnly cookie), đổi mật khẩu, quản trị user/employer/stats.
- `profile/`: Hồ sơ ứng viên (education, experience, project, certification, skill, social link), hồ sơ nhà tuyển dụng, công ty, upload avatar & logo.
- `cv/`: Upload CV (Apache Tika), tạo CV online, export PDF (OpenHTMLToPDF + NotoSans fonts), lưu S3, chuẩn hóa NLP (`cv_norm`).
- `matching/`: Snapshot `cv_norm_snapshot` / `job_norm_snapshot` và gợi ý việc làm theo CV.
- `job/`: Đăng tin tuyển dụng, upload file JD, duyệt/ẩn/từ chối/hết hạn bài đăng, ngành nghề (`industries`), danh mục & kỹ năng (`/api/skill/v1/**`).
- `application/`: Ứng tuyển, theo dõi trạng thái, thống kê dashboard employer, và hàng đợi Redis Streams (`MatchJobProducer` / `MatchJobWorker`) chấm điểm CV–JD qua AI service.

## Chạy với Docker Compose
1. Copy `src/main/resources/application.example.yml` thành `application.yml` (cùng thư mục) và điền các giá trị `CHANGE_ME`. Mọi cấu hình chỉ nằm trong file này (đã gitignore).
2. Khởi chạy PostgreSQL (pgvector), Redis và Backend:
   ```bash
   docker compose up -d --build
   ```
3. Backend lắng nghe tại `http://localhost:8080` (tương thích 100% với frontend `job portal fe` không cần sửa URL hay API).

## Chạy Local (Maven)
1. Bật PostgreSQL (`pgvector`) và Redis (có thể dùng `docker compose up -d db redis`).
2. Tạo `application.yml` như bước trên rồi chạy:
   ```bash
   ./mvnw spring-boot:run
   ```

## Tích hợp AI Pipeline (`D:/AI-matching/pipeline`)
Monolith dùng chung một cơ sở dữ liệu duy nhất `job_db` (bao gồm các bảng AI `job_requirements`, `cv_documents`, `cv_items`, `match_results`, `match_batches`):
```env
DATABASE_URL=postgresql://postgres:password@localhost:5433/job_db
```
