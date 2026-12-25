# Backend Module Rules (`backend/`)

Trước khi sửa code backend, bắt buộc đọc [AGENTS.md](../AGENTS.md), [`.ai-rules/02-engineering/`](../.ai-rules/02-engineering/), [docs/api-contract.md](../docs/api-contract.md), và [docs/data-model.md](../docs/data-model.md).

## Quyết định & ranh giới module (`com.aihealthy.backend`)
- Modular Monolith gồm: `authuser`, `nutrition`, `activity`, `analytics`, `progress`, `aiorchestrator`, `storage`, `shared`.
- Giao tiếp giữa các module qua public contract/interface; **không** truy cập nội bộ repository của module khác tùy tiện (`orthogonality.md`).
- `shared/` **chỉ** chứa thành phần kỹ thuật dùng chung (response envelope, error codes, exception handler, UTC/timezone helper) — **cấm** nhét business logic của domain vào `shared/`.
- Cô lập tích hợp cloud/AI qua interface (`storage/` cho Local vs. S3; `aiorchestrator/` cho API Gateway).

## Ràng buộc nghiệp vụ & bảo mật bắt buộc
- **Auth & Ownership (`NFR-004..006`):** BCrypt cho password (8–72 ký tự); Refresh Token lưu SHA-256 hash + rotation + revocation; luôn lấy `user_id` từ JWT và trả `403 FORBIDDEN_RESOURCE` khi truy cập tài nguyên người khác.
- **Uploads (`NFR-019`, `NFR-020`):** Validate `image/jpeg|png|webp`, `0 < size <= 5 MB` (5.242.880 bytes); private bucket + presigned URL; tách `temp/` và `meals/{user_id}/{meal_id}.jpg`; xóa đồng bộ DB + Storage khi xóa bữa ăn/tài khoản.
- **Timezone:** Lưu `TIMESTAMPTZ` theo UTC; tính `meal_date`, `workout_date`, `summary_date` theo `users.timezone` (mặc định `Asia/Ho_Chi_Minh`).
- **Năng lượng & lịch sử (`BR-001..007`):** Áp dụng Mifflin-St Jeor, Base TDEE (`1.2` | `1.375`), Net MET `(MET - 1) × kg × giờ`, `eat_back_ratio` (`0.50` | `0.75` | `1.00`), `calorie_floor_mode` (`WARN` | `CLAMP`), cân nặng tham chiếu tại đúng ngày tập (`400 REFERENCE_WEIGHT_MISSING` nếu thiếu), và cập nhật `daily_summaries` snapshot trong transaction.
- **AI rules (`BR-003`, `BR-009..012`, `NFR-014a/b`):** Không tự lưu kết quả AI vào `meals`/`workouts`; xử lý fallback và trả mã lỗi chuẩn (`422 AI_FOOD_NOT_RECOGNIZED`, `503 AI_SERVICE_UNAVAILABLE`).
- **Database (`database-and-migrations.md`):** Flyway SQL migrations trong `src/main/resources/db/migration/`; seed data tại `src/main/resources/db/seed/`.
- **Deferred:** `POST /auth/forget_password` tạm hoãn sang giai đoạn sau.
