# Project Profile — AI Healthy (AI Personal Fitness Assistant)

> Nguồn chuẩn: `AI_Heathy.pdf` (SRS v2.1 / v0.3 – 55 trang), `.agents/Rule_UI/AI_Healthy_Agent_Handoff.md`, và các quyết định đã xác nhận của chủ dự án (đồng bộ lần cuối ngày `2026-12-25`).

## Tổng quan
- **Tên dự án:** AI Healthy (SRS: AI Personal Fitness Assistant)
- **Mục tiêu/sản phẩm:** Ứng dụng di động Android hỗ trợ theo dõi dinh dưỡng (ước tính calo/macros từ ảnh món ăn), vận động (ước tính calo tiêu hao Net MET), tổng hợp năng lượng động và nhận đề xuất cá nhân hóa qua AI Fitness Coach.
- **Trạng thái:**
  - `android/`: Đã triển khai mã nguồn giao diện hoàn chỉnh có thể build (`0.1.0-ui`, 13 màn hình, `ValidationRules`, `FoodSearchSheet`, biểu đồ năng lượng Tuần/Tháng, quản lý nhiều hội thoại AI Coach, Daily Insight theo yêu cầu, xác nhận xóa tài khoản 2 bước, kèm unit tests đã pass) đang chạy với `DemoUiDataSource` — **chưa kết nối `/api/v1`**.
  - `backend/` và `ai-orchestrator/`: Vẫn là khung thư mục; chưa triển khai mã nguồn, build scripts hay database migrations.
- **Repository root:** `c:\Users\WIN-LOR\Downloads\AppAI_Heathy\CODE` (chưa chạy `git init`).

## Người dùng và nghiệp vụ
- **Nhóm người dùng:**
  - `Guest`: đăng ký (hỗ trợ gửi kèm `initialSetup` tùy chọn lưu trọn gói trong 1 `@Transactional`), đăng nhập (UC-01).
  - `Registered User`: thiết lập hồ sơ/mục tiêu, quét ảnh món ăn, quản lý bữa ăn thủ công, ghi nhận bài tập, xem Dashboard động, nhật ký sức khỏe hợp nhất, theo dõi cân nặng & thống kê năng lượng, trò chuyện AI Coach (UC-02 đến UC-09).
  - `Administrator`: quản lý danh mục thực phẩm & bài tập chuẩn (UC-10). **MVP chưa xây Web Admin riêng** — quản lý seed data qua Flyway migration hoặc CSV/JSON.
- **Use cases cốt lõi (UC-01..UC-10, FR-001..FR-041):**
  - Hai bài toán chính: (1) nhận diện thực phẩm bằng AI Vision + ánh xạ bảng dinh dưỡng chuẩn 100g, (2) tính calo tiêu hao bài tập bằng Net MET.
  - Luồng quét ảnh bắt buộc qua bước người dùng xác nhận/chỉnh sửa (`Food Confirmation`) trước khi ghi vào nhật ký.
- **Quy tắc nghiệp vụ quan trọng:**
  - `BR-001..003`: tổng calo = tổng thành phần theo khẩu phần thực tế; kết quả AI chỉ là đề xuất tạm, bắt buộc người dùng xác nhận trước khi lưu.
  - `BR-004..005`: dùng cân nặng tham chiếu tại đúng ngày tập; chặn `400 REFERENCE_WEIGHT_MISSING` nếu chưa có bản ghi cân nặng từ ngày đó trở về trước.
  - `BR-006..008`: mô hình năng lượng động — `BMR` (Mifflin-St Jeor), `Base TDEE = BMR × (1.2 | 1.375)`, `Exercise Burn (Net MET) = (MET - 1) × kg × giờ`, `Dynamic Calorie Target = Base TDEE + (Exercise Burn × eat_back_ratio) + Goal Delta`, cấu hình `calorie_floor_mode` (`WARN` / `CLAMP`); mọi chỉ số năng lượng là giá trị ước tính.
  - `BR-009..012`: AI chỉ truy xuất dữ liệu người dùng đã xác thực; không tự tạo/sửa log khi chưa xác nhận; phân biệt dữ liệu thực tế vs. ước tính; **từ chối chẩn đoán bệnh/kê đơn**.
  - Snapshot ngày (`daily_summaries`) tách bạch `base_tdee_kcal`, `exercise_burn_kcal`, `goal_delta_kcal`, `eat_back_ratio`, `intake_kcal` để không sai lệch hồi tố lịch sử.
- **Dữ liệu nhạy cảm:** Mật khẩu (hash BCrypt), Refresh Token (lưu hash SHA-256 + rotation + revocation), JWT, chỉ số cơ thể/cân nặng, nhật ký ăn uống/tập luyện, ảnh món ăn cá nhân, lịch sử hội thoại AI.

## Kiến trúc
- **Kiểu kiến trúc:** Monorepo gồm Android Client + Spring Boot Modular Monolith + Python AWS AI Orchestrator.
- **Các module/service:**
  - `android/`: Kotlin + Jetpack Compose (`com.aihealthy.app`, `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`).
  - `backend/`: Kotlin + Spring Boot (`com.aihealthy.backend`) với các module: `authuser`, `nutrition`, `activity`, `analytics`, `progress`, `aiorchestrator`, `storage`, `shared`.
  - `ai-orchestrator/`: AWS Lambda (Python) AI Router + prompt + schema + G-Eval.
  - `docs/`: tài liệu API contract, data model, test plan và ADR.
  - `infra/`: cấu hình hạ tầng local dev & tham chiếu AWS.
- **Luồng dữ liệu chính:**
  - Mobile ↔ Backend qua HTTPS RESTful API JSON (`/api/v1`) kèm JWT Bearer.
  - Value-first Onboarding gửi `initialSetup` kèm `POST /auth/register` để tạo trọn gói `users` + `user_profiles` + `goals` + `weight_records` ban đầu trong 1 `@Transactional`.
  - Ảnh món ăn upload trực tiếp qua Presigned URL (kiểm tra `403 AI_CONSENT_REQUIRED`) vào private storage prefix `temp/` (tự xóa sau 24h) → khi Confirm mới copy/move sang `meals/{user_id}/{meal_id}.jpg`.
  - Backend gọi AWS API Gateway (timeout 29s) → Lambda Python (timeout 20s) → EC2 Ollama/vLLM `Llama-3.1-8B-Instruct` (Primary Text, timeout 5s) / `Gemini 2.0 Flash API` (Vision & Text Fallback).
- **Hệ thống bên ngoài:** Gemini 2.0 Flash API, EC2 self-hosted LLM (`Llama-3.1-8B-Instruct`), Amazon S3 (prod) / local storage (dev), PostgreSQL.
- **Ranh giới tin cậy:** Validate tại server (`backend/`), kiểm tra quyền sở hữu dữ liệu theo `user_id` từ JWT (`NFR-006`, `403 FORBIDDEN_RESOURCE`), không lưu API key trong Android app, kiểm tra consent gửi ảnh lên AI bên thứ ba (`NFR-018`, `403 AI_CONSENT_REQUIRED`).

## Công nghệ
- **Ngôn ngữ:** Kotlin (Android & Backend), Python (AI Orchestrator), SQL (Flyway/PostgreSQL).
- **Android (đã chốt & buildable):** Kotlin `2.2.10`, AGP `9.4.1`, Compose BOM `2025.05.00`, Material 3 `1.4.0`, Navigation 3 `1.2.2`, `kotlinx-serialization-json 1.9.0`, `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`, `applicationId = com.aihealthy.app`.
- **Backend / AI (theo SRS — chưa scaffold dependency):** Spring Boot Modular Monolith (`backend/`), Python AWS Lambda + API Gateway (`ai-orchestrator/`).
- **Database:** PostgreSQL + Flyway migrations (17 bảng theo SRS mục 7).
- **Cache/queue:** Chưa yêu cầu trong MVP.
- **Hạ tầng/deployment:** Local dev (Docker cho PostgreSQL, local storage); Production (HTTPS, Amazon S3 private bucket, API Gateway, Lambda VPC, EC2 private subnet).

## Quy trình phát triển
- **Android build & test:** Dùng wrapper riêng `android\gradlew.bat` (xem lệnh đã xác minh tại `.ai-rules/project/stack.md`).
- **Backend / AI Orchestrator:** Chưa khởi tạo build files (`build.gradle.kts`, `pyproject.toml`, `docker-compose.yml`).
- **Quy trình migration:** Flyway SQL migrations trong `backend/src/main/resources/db/migration/` (khi triển khai DB); seed data tại `backend/src/main/resources/db/seed/`.

## Quy ước
- **Naming/style:**
  - Android package: `com.aihealthy.app` (một số đoạn ví dụ trong handoff ghi `com.aihealthy`, nhưng quyết định chính thức là `com.aihealthy.app`).
  - Backend package: `com.aihealthy.backend` (tách biệt rõ với Android namespace).
  - UI Design System: Vibrant Health theo `.agents/Rule_UI/AI_Healthy_Agent_Handoff.md`.
- **API/error format:** Base URL `/api/v1`, JSON envelope `{ code, message, data, meta?, timestamp }` và `{ code, message, errors[], timestamp }`; timezone UTC trong DB, tính ngày theo `users.timezone` (mặc định `Asia/Ho_Chi_Minh`). Chi tiết tại `docs/api-contract.md`.
- **Logging:** Không log mật khẩu, token, API key, ảnh riêng tư hoặc PII/dữ liệu sức khỏe nhạy cảm.
- **Branch/commit:** Chưa khởi tạo Git repository; agent không tự commit/push khi chưa được cho phép.
- **Các điều không được tự ý thay đổi:**
  - Không chỉnh sửa `.agents/` (đây là bản gốc lưu trữ).
  - Không thêm tính năng ngoài MVP (camera pose estimation, smartwatch/IoT/HealthKit/Health Connect, thực đơn/lịch tập dài hạn tự động, mạng xã hội, gamification, thanh toán, Web Admin riêng).
  - Không bỏ qua bước `Food Confirmation` hoặc đổi công thức `Net MET` sang `Gross MET`.

## Rủi ro và giới hạn
- **Rủi ro đã biết:** Sai lệch ước tính khẩu phần từ AI Vision; phụ thuộc quota/timeout nhà cung cấp AI bên ngoài (`NFR-014a`, `NFR-014b`); rủi ro rò rỉ ảnh riêng tư nếu không dùng presigned URL & lifecycle policy đúng cách (`NFR-019`, `NFR-020`).
- **Phần chưa hoàn thiện:** Chưa nối API thật trên Android (`data/remote/` đang trống, vẫn dùng `DemoUiDataSource`), chưa có mã nguồn/build scripts `backend/` & `ai-orchestrator/`, chưa có Flyway migrations, seed data ~100–200 món Việt, bộ dữ liệu 20–30 kịch bản kiểm thử G-Eval, và chưa `git init`.
- **Hạng mục hoãn sang giai đoạn sau:** Endpoint `POST /auth/forget_password` (đã xác nhận hoãn để triển khai sau; chi tiết ghi trong `docs/api-contract.md`).
- **Quyết định còn mở trước khi code sâu:** Chốt phiên bản Spring Boot, thư viện Python, bộ 20–30 kịch bản G-Eval chi tiết và thống nhất vài điểm DTO nhỏ đã ghi ở cuối `docs/api-contract.md` (`carb*` vs `carbs*`, `age` vs `birthDate`, field bổ sung cho `GET /dashboard/daily`).
