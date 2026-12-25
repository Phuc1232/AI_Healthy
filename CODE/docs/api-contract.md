# REST API Contract (Summary from SRS v2.1, Section 13)

## Quy ước chung
- **Base URL:** `/api/v1` (bắt buộc HTTPS ở production — `NFR-007`).
- **Auth header:** `Authorization: Bearer <access_token>` (trừ `/auth/register`, `/auth/login`, `/auth/refresh`).
- **Pagination (`NFR-003`):** `?page=0&size=20&sort=createdAt,desc`.
- **Timezone:** Backend lưu `TIMESTAMPTZ` theo UTC; tính `meal_date`, `workout_date`, `summary_date` theo `users.timezone` (mặc định `Asia/Ho_Chi_Minh`, UTC+7).
- **Success envelope:** `{ "code": "SUCCESS", "message": "OK", "data": { ... }, "meta": { "page": 0, "size": 20, "totalElements": 45 }, "timestamp": "2026-12-19T09:15:00Z" }`
- **Error envelope:** `{ "code": "<ERROR_CODE>", "message": "<Thông báo tiếng Việt thân thiện>", "errors": [ { "field": "<tên trường>", "reason": "<lý do>" } ], "timestamp": "2026-12-19T09:15:00Z" }`

## Endpoints theo phân hệ
| Nhóm | Method & Endpoint | Trạng thái | Ghi chú |
|---|---|---|---|
| Auth | `POST /auth/register`, `POST /auth/login`, `POST /auth/refresh`, `POST /auth/logout` | MVP | Refresh Token SHA-256 hash, rotation & revocation |
| Auth | `POST /auth/forget_password` | **Deferred (triển khai sau)** | Xuất hiện ở SRS trang 44 dạng viết thường `post`, chưa đặc tả chi tiết luồng; đã xác nhận để giai đoạn sau |
| User & Goal | `GET / PUT /users/me/profile`, `GET / PUT /users/me/goals`, `DELETE /users/me` | MVP | BMR/Base TDEE, `eat_back_ratio`, `calorie_floor_mode`, xóa đồng bộ DB + S3 |
| AI Food Scan | `POST /scans/presign`, `POST /scans/analyze`, `POST /scans/{analysisId}/confirm`, `POST /scans/{analysisId}/cancel` | MVP | Presigned URL `temp/` → Confirm copy/move sang `meals/{user_id}/{meal_id}.jpg` |
| Foods & Meals | `GET / POST /foods`, `DELETE /foods/{id}`, `GET / POST /meals`, `PUT / DELETE /meals/{id}` | MVP | Hỗ trợ món chuẩn & `USER_CUSTOM`, snapshot dinh dưỡng `meal_items` |
| Workouts | `GET /exercises`, `GET / POST /workouts`, `PUT / DELETE /workouts/{id}` | MVP | Net MET theo cân nặng tham chiếu tại ngày tập (`BR-005`, `BR-007`) |
| Dashboard & Progress | `GET /dashboard/daily?date=...`, `GET /dashboard/stats?range=week|month`, `GET / POST / DELETE /weights` | MVP | Cân bằng năng lượng động & lịch sử cân nặng |
| AI Coach | `GET / POST /coach/conversations`, `GET /coach/conversations/{id}/messages`, `POST /coach/conversations/{id}/messages`, `POST /coach/daily-insight` | MVP | RAG ngữ cảnh cá nhân, lưu hội thoại, tạo Daily Insight theo yêu cầu |

## Bảng mã lỗi nghiệp vụ
| HTTP | Code | Tình huống |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Sai định dạng hoặc vượt ngưỡng biên |
| 400 | `REFERENCE_WEIGHT_MISSING` | Ghi nhận bài tập trước bản ghi `weight_records` đầu tiên (`BR-005`) |
| 401 | `TOKEN_EXPIRED` / `REFRESH_TOKEN_REVOKED` | Hết hạn access token hoặc tái sử dụng refresh token đã rotation/thu hồi |
| 403 | `FORBIDDEN_RESOURCE` | Truy cập/sửa/xóa dữ liệu của user khác (`NFR-006`) |
| 404 | `RESOURCE_NOT_FOUND` | Không tìm thấy `meal`, `food`, `workout`, `analysisId` |
| 409 | `EMAIL_ALREADY_EXISTS` / `ANALYSIS_ALREADY_CONFIRMED` | Trùng email hoặc xác nhận lại lần quét đã lưu |
| 413 | `IMAGE_TOO_LARGE` | Ảnh vượt quá 5 MB (5.242.880 bytes) |
| 415 | `UNSUPPORTED_IMAGE_TYPE` | Ngoài `image/jpeg`, `image/png`, `image/webp` |
| 422 | `AI_FOOD_NOT_RECOGNIZED` | Ảnh mờ hoặc không nhận diện được món ăn (`NFR-012`) |
| 503 | `AI_SERVICE_UNAVAILABLE` | Cả AI Primary và Fallback đều lỗi/timeout (`NFR-013`, `NFR-014b`) |
