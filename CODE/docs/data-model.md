# Data Model Overview (Summary from SRS v2.1, Section 7)

> Đồng bộ từ `AI_Heathy.pdf` (SRS v2.1 / v0.3 – 55 trang, cập nhật ngày `2026-12-25`).

Cơ sở dữ liệu PostgreSQL gồm **17 bảng**, quản lý schema qua Flyway (`backend/src/main/resources/db/migration/`) và seed data (`backend/src/main/resources/db/seed/`).

## 1. Strong Entities (3)
- `users`: gốc tài khoản, `timezone` (mặc định `Asia/Ho_Chi_Minh`), `ai_consent_accepted_at` (`TIMESTAMPTZ NULL`, phục vụ `NFR-018` và kiểm tra chéo `403 AI_CONSENT_REQUIRED` tại `POST /scans/presign`; gạt `aiImageConsentGranted = false` thu hồi về `NULL`).
- `foods`: danh mục chuẩn (`VN_TABLE`, `USDA`, `owner_user_id = NULL`) hoặc món tự tạo (`USER_CUSTOM`, có `owner_user_id`).
- `exercises`: danh mục bài tập thể chất kèm chỉ số `MET` chuẩn.

## 2. Weak / Dependent Entities (12)
- `refresh_tokens`: phụ thuộc `users`, lưu `token_hash` (SHA-256), `replaced_by_id`, `expires_at`, `revoked_at`.
- `user_profiles`: `1–1` với `users`, lưu chiều cao, cân nặng hiện hành, tuổi / `birth_date`, giới tính sinh học, hệ số sinh hoạt nền (`1.2` | `1.375`).
- `goals`: mục tiêu giảm/duy trì/tăng cân, `target_weight_kg`, `eat_back_ratio` (`0.50` | `0.75` | `1.00`), `calorie_floor_mode` (`WARN` | `CLAMP`), `min_calorie_floor_kcal`, `is_active` hoặc `effective_from/to`.
- `weight_records`: lịch sử cân nặng làm biểu đồ tiến trình và cân nặng tham chiếu (`BR-005`), bổ sung cột `note` (`TEXT NULL` hoặc `VARCHAR(255)`). Bản ghi khởi tạo đầu tiên được tạo trong cùng `@Transactional` của `POST /auth/register` (khi có `initialSetup`), hoặc tự chèn phòng vệ ở `PUT /users/me/profile` nếu bảng `weight_records` của tài khoản đang rỗng (0 bản ghi).
- `daily_summaries`: `UNIQUE(user_id, summary_date)`, snapshot tách bạch `base_tdee_kcal`, `exercise_burn_kcal`, `goal_delta_kcal`, `eat_back_ratio`, `intake_kcal` (`BR-007`).
- `food_nutrients`: `1–N` với `foods`, lưu theo dòng (`nutrient_code`, `amount_per_100g`, `unit`) cho 4 chỉ số chính (`ENERGY_KCAL`, `PROTEIN_G`, `CARB_G`, `FAT_G`) và mở rộng vi chất.
- `food_units`: bảng quy đổi đơn vị trực quan tiếng Việt (nửa chén, 1 chén, 1 tô vừa, muỗng canh...) sang gram.
- `food_analyses`: kết quả AI Vision tạm thời (`JSONB` cho MVP), liên kết `meals` sau khi xác nhận (`BR-003`).
- `meals`: bữa ăn (`Breakfast`, `Lunch`, `Dinner`, `Snack`) + `image_object_key` (`meals/{user_id}/{meal_id}.jpg`). Cho phép nhiều bản ghi `meals` riêng biệt trong cùng 1 `meal_type` trong ngày để giữ `image_object_key` riêng và ràng buộc `UNIQUE(food_analysis_id)`; giao diện tự gộp theo 4 thẻ buổi cố định.
- `workout_sessions`: buổi tập thuộc `users`.
- `ai_conversations`: phiên hội thoại AI Coach thuộc `users`.
- `ai_messages`: tin nhắn thuộc `ai_conversations` (`FR-041`).

## 3. Associative Entities (2)
- `meal_items`: tách N–M giữa `meals` và `foods`, giữ `food_id NOT NULL` (khi nhận `customFood` inline thì tạo món `USER_CUSTOM` trong `foods` trước khi gắn `food_id` trong cùng `@Transactional`). Lưu gram thực tế / đơn vị quy đổi trực quan và các cột snapshot dinh dưỡng (`item_kcal`, `item_protein_g`, `item_carb_g`, `item_fat_g`) để bảo toàn lịch sử & cho phép ghi đè dinh dưỡng mà không sửa món gốc `foods`.
- `workout_activities`: tách N–M giữa `workout_sessions` và `exercises`, lưu `duration_minutes`, cường độ, cân nặng tham chiếu tại thời điểm tập (`BR-005`), và calo tiêu hao Net MET (`BR-007`).

## Quy tắc xóa & lưu trữ ảnh (`NFR-019`, `NFR-020`)
- Prefix `temp/`: ảnh xử lý tạm, tự xóa qua S3 Lifecycle Policy sau 24 giờ nếu không xác nhận hoặc lỗi.
- Prefix `meals/{user_id}/{meal_id}.jpg`: copy/move sau khi user Confirm ở `UC-03`; truy cập qua presigned URL có thời hạn.
- Khi xóa bữa ăn, xóa món ăn lẻ cuối cùng trong bữa (`DELETE /meals/{mealId}/items/{itemId}`), hoặc xóa tài khoản (`DELETE /users/me`): xóa đồng thời bản ghi DB và tệp ảnh tương ứng trên Storage Service.
