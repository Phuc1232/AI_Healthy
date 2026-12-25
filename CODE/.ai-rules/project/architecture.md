# Project Architecture — AI Healthy

> Đồng bộ từ SRS v2.1 (`AI_Heathy.pdf` – 55 trang, mục 7, 12, 13), `.agents/Rule_UI/AI_Healthy_Agent_Handoff.md`, và quyết định kiến trúc tại `docs/adr/0001-monorepo-and-baseline-decisions.md` (cập nhật ngày `2026-12-25`).

## System Context
- **Actors chính:**
  - `Guest` (đăng ký, đăng nhập)
  - `Registered User` (sử dụng toàn bộ chức năng theo dõi cá nhân & AI Coach)
  - `Administrator` (quản lý danh mục chuẩn qua Flyway/seed data trong MVP)
- **Hệ thống bên ngoài / phụ trợ:**
  - **AI Vision Service:** Gemini 2.0 Flash API (nhận diện món ăn, trả JSON có cấu trúc 2 bước).
  - **LLM Service:** EC2 Ollama/vLLM `Llama-3.1-8B-Instruct` (Primary Text, timeout 5s) + Gemini 2.0 Flash API (Fallback).
  - **Storage Service:** Local storage (dev) / Amazon S3 Private Bucket (prod) với 2 prefix `temp/` và `meals/{user_id}/{meal_id}.jpg`.

## Container / Services
| Thư mục / Thành phần | Trách nhiệm | Công nghệ |
|---|---|---|
| `android/` | Ứng dụng di động người dùng cuối (13 màn hình, 4 tab đáy + nút Quét ảnh giữa + Hồ sơ từ header Home + nút nổi AI Coach, Design System Vibrant Health) | Kotlin, Jetpack Compose, Material 3 (`minSdk = 26`, `compileSdk/targetSdk = 36`, `com.aihealthy.app`) |
| `backend/` | Modular Monolith REST API `/api/v1`: auth, ownership check, tính BMR/Base TDEE/Net MET/Macros, quản lý snapshot, xác nhận lưu AI result, timeline nhật ký hợp nhất, lịch sử chat | Kotlin, Spring Boot (`com.aihealthy.backend`) |
| `ai-orchestrator/` | Lớp điều phối AI: đọc ảnh S3 theo `object_key`, lấy secret từ Secrets Manager, gọi LLM/Vision, tự động fallback, chuẩn hóa JSON output, G-Eval | Python (AWS Lambda + API Gateway) |
| `PostgreSQL` | Single Source of Truth cho 17 thực thể nghiệp vụ, danh mục chuẩn 100g & lịch sử hội thoại | PostgreSQL + Flyway |
| `Object Storage` | Lưu ảnh tạm (`temp/`, auto-delete 24h) và ảnh nhật ký đã xác nhận (`meals/{user_id}/{meal_id}.jpg`, presigned URL) | Local (dev) / Amazon S3 Private (prod) |

## Module Boundaries

### 1. Backend (`backend/src/main/kotlin/com/aihealthy/backend/`)
| Module | Trách nhiệm & Bảng sở hữu | Ranh giới / Dependency |
|---|---|---|
| `authuser` | Auth, JWT, refresh token rotation/revocation, profile, consent AI, goals (`users`, `refresh_tokens`, `user_profiles`, `goals`) | Là nguồn sự thật cho danh tính & mục tiêu hiện hành; khi `POST /auth/register` có `initialSetup` sẽ khởi tạo luôn hồ sơ, goal active và cân nặng ban đầu qua contract của `progress` trong 1 `@Transactional`. Không phụ thuộc ngược vào `nutrition`/`activity`/`aiorchestrator`. |
| `nutrition` | Danh mục món chuẩn & tự tạo, quy đổi đơn vị, phân tích ảnh tạm, bữa ăn (`foods`, `food_nutrients`, `food_units`, `food_analyses`, `meals`, `meal_items`) | Gọi `storage` (presign/copy/delete) và `aiorchestrator` (scan) qua interface; cập nhật snapshot qua contract của `analytics`. |
| `activity` | Danh mục bài tập MET, buổi tập, tính Net MET (`exercises`, `workout_sessions`, `workout_activities`) | Lấy cân nặng tham chiếu qua `progress` contract; cập nhật snapshot qua `analytics`. |
| `progress` | Lịch sử cân nặng, cung cấp cân nặng tham chiếu tại thời điểm bất kỳ (`weight_records`) | Độc lập, phục vụ `activity` (`BR-005`), `authuser` (tạo cân nặng khởi tạo) và Dashboard/Progress. |
| `analytics` | Tính cân bằng năng lượng động, lưu snapshot ngày (`daily_summaries`), phục vụ Dashboard & timeline nhật ký hợp nhất (`GET /journal`) | Không để các module khác tự ghi đè snapshot sai quy tắc `BR-007`. |
| `aiorchestrator` | Port/adapter gọi AWS API Gateway (`/scan`, `/coach`), xây context prompt theo `user_id`, lưu `ai_conversations`, `ai_messages` | Cô lập provider/timeout/fallback (`NFR-014a`, `NFR-014b`); không tự tạo/sửa `meals` hoặc `workouts` (`BR-010`). |
| `storage` | Interface `StorageService` + adapter `local` (dev) / `s3` (prod) | Cô lập SDK cloud theo nguyên tắc *Easy to Change* (`changeability.md`). |
| `shared` | Response envelope, mã lỗi nghiệp vụ, global exception handler, UTC/timezone helper | **Cấm** đặt business logic của domain vào `shared/` (`orthogonality.md`). |

### 2. Android (`android/app/src/main/java/com/aihealthy/app/`)
- `core/`: Design System (`design/`), common UI `components/`, `navigation/` (`TopLevelBackStack` — 4 tab `Home`, `Nutrition`, `Activity`, `Progress` + nút Quét ảnh giữa, `Profile` mở từ header `Home`, `AiCoach` qua nút nổi/card), `utils/`.
- `data/`: `demo/` (`DemoUiDataSource` tạm thời cho UI preview), và khung `remote/`, `local/`, `model/`, `repository/` chờ nối `/api/v1`.
- `domain/`: `model/`, `repository/` interfaces, `usecase/` (`EnergyCalculations`, `ValidationRules` — pure business rules không phụ thuộc Android UI).
- `feature/`: 12 gói màn hình độc lập (`onboarding`, `auth`, `profile`, `dashboard`, `nutrition`, `foodscanner`, `foodconfirmation`, `activity`, `workout`, `journal`, `progress`, `aicoach`).
- **Ranh giới bắt buộc:** Composable chỉ render & phát event; ViewModel giữ `StateFlow`; không gọi HTTP/DB trực tiếp từ Composable.

### 3. AI Orchestrator (`ai-orchestrator/`)
- `src/router/`: Lambda handler cho `/scan` và `/coach`.
- `src/providers/`: adapters tách biệt cho EC2 Ollama/vLLM và Gemini 2.0 Flash.
- `src/prompts/`: prompt có cấu trúc (Vision CoT 2 bước & AI Coach safety prompt tuân thủ `BR-008..012`).
- `src/storage/`: đọc ảnh từ S3 theo `object_key`.
- `src/schemas/`: hợp đồng JSON chuẩn hóa trả về Spring Boot.
- `evals/`: bộ đánh giá G-Eval 7 tiêu chí.

## Main Data Flows
1. **UC-01 (Value-first Onboarding & Auth):** Người dùng hoàn thành 4 bước `ProfileSetupScreen` → gửi `POST /api/v1/auth/register` kèm `fullName` và `initialSetup` → Backend validate, hash mật khẩu BCrypt, và trong 1 `@Transactional` tạo `users`, `user_profiles`, `goals` (`is_active = true`), `weight_records` khởi tạo theo ngày hiện tại (`users.timezone`), cấp JWT + Refresh Token (`SHA-256` hash) và trả `isProfileCompleted = true`.
2. **UC-03 (AI Food Scanner):** Client xin presigned URL (`POST /api/v1/scans/presign`, Backend kiểm tra `403 AI_CONSENT_REQUIRED`) → upload ảnh trực tiếp lên `temp/` → `POST /api/v1/scans/analyze` → Backend gọi API Gateway + Lambda → Lambda đọc ảnh từ S3 & gọi Gemini 2.0 Flash → trả JSON món/đơn vị/gram/confidence → Backend ánh xạ bảng chuẩn 100g → Client mở `Food Confirmation` → user xác nhận (`POST /api/v1/scans/{analysisId}/confirm`, hỗ trợ `foodId` nullable + `customFood` inline) → copy/move ảnh sang `meals/{user_id}/{meal_id}.jpg`, ghi `meals`/`meal_items` (kèm snapshot dinh dưỡng), cập nhật `daily_summaries`. Nếu hủy (`cancel`), không ghi `meals` và để lifecycle policy dọn `temp/`.
3. **UC-05 (Activity & Net MET):** Client gửi `POST /api/v1/workouts` → Backend lấy cân nặng tham chiếu tại `workout_date` từ `weight_records` (chặn `400 REFERENCE_WEIGHT_MISSING` nếu thiếu) + MET từ `exercises` → tính Net MET `(MET - 1) × kg × (phút / 60)` → lưu `workout_sessions`/`workout_activities` và cập nhật `daily_summaries` trong cùng transaction.
4. **UC-07 (Health Journal Unified Timeline):** Client gọi `GET /api/v1/journal?type=ALL|FOOD|ACTIVITY&date=...&from=...&to=...&page=0&size=20` → Backend trộn `meals` (`+kcal`) và `workout_sessions` (`-kcal`) qua SQL `UNION ALL`, phân trang chuẩn (`NFR-003`) và trả `occurredAt` UTC.
5. **UC-09 (AI Fitness Coach):** Client gửi câu hỏi kèm JWT → Backend giải mã `user_id`, lấy context cá nhân của đúng `user_id` (`BR-009`), gắn nhãn số thực tế vs. ước tính (`BR-011`) → gọi API Gateway + Lambda → ưu tiên EC2 Llama (timeout 5s) → nếu lỗi/timeout tự fallback Gemini 2.0 Flash → lưu `ai_conversations`/`ai_messages` → trả response kèm `provider` và `isEstimatedDisclaimer`.

## Cross-cutting Concerns
- **Authentication & Authorization:** JWT Access Token + Refresh Token (SHA-256 hash, rotation qua `replaced_by_id`, revocation qua `revoked_at`). Kiểm tra quyền sở hữu `user_id` tại server cho mọi resource cá nhân (`NFR-006`).
- **Timezone:** Backend lưu `TIMESTAMPTZ` theo UTC; tính `meal_date`, `workout_date`, `summary_date` theo `users.timezone` (mặc định `Asia/Ho_Chi_Minh`, UTC+7).
- **Privacy & Uploads:** Consent rõ ràng (`NFR-018`, `users.ai_consent_accepted_at`, chặn `403 AI_CONSENT_REQUIRED` tại `POST /scans/presign`); validate MIME `image/jpeg|png|webp`, `0 < size <= 5 MB` (5.242.880 bytes); private bucket + presigned URL; xóa đồng bộ DB và Storage (`NFR-020`).
- **Reliability & Fallbacks:** Timeout phân tầng (EC2 Llama 5s → Lambda 20s → API Gateway 29s); graceful degradation về nhập bữa ăn thủ công (`UC-04`) khi toàn bộ AI Vision lỗi (`NFR-014b`).
- **Observability:** Structured logs kèm request/correlation ID; cấm log secret, token, mật khẩu hoặc PII/ảnh riêng tư.

## Architecture Decisions
- Xem `docs/adr/0001-monorepo-and-baseline-decisions.md`.

## Known Constraints
- Không tích hợp Web Admin riêng, camera pose estimation, smartwatch/IoT, HealthKit/Health Connect, thực đơn/lịch tập dài hạn tự động, mạng xã hội, gamification hay thanh toán trong MVP.
- Endpoint `POST /auth/forget_password` tạm hoãn sang giai đoạn sau.
