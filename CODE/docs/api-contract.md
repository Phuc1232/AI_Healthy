# REST API Contract (Summary from SRS v2.1, Section 13)

> Đồng bộ từ `AI_Heathy.pdf` (SRS v2.1 / v0.3 – 55 trang, cập nhật ngày `2026-12-25`).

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
| Auth | `POST /auth/register`, `POST /auth/login`, `POST /auth/refresh`, `POST /auth/logout` | MVP | `POST /auth/register` nhận `email`, `password`, `fullName` và object tùy chọn `initialSetup` (hồ sơ + mục tiêu + cân nặng ban đầu) để lưu trọn gói trong 1 `@Transactional`, trả kèm `isProfileCompleted`. Refresh Token lưu hash SHA-256, hỗ trợ rotation & revocation (`FR-001`, `FR-002`, `NFR-004`, `NFR-005`). |
| Auth | `POST /auth/forget_password` | **Deferred (triển khai sau)** | Đánh dấu `(Deferred)` tại SRS trang 45; chưa đặc tả chi tiết luồng, triển khai ở giai đoạn sau. |
| User & Goal | `GET / PUT /users/me/profile`, `GET / PUT /users/me/goals`, `DELETE /users/me` | MVP | Profile bổ sung `aiImageConsentGranted` (boolean, map xuống `users.ai_consent_accepted_at`; trả kèm `aiConsentAcceptedAt` chỉ đọc; gạt `false` thu hồi về `NULL`). Phòng vệ ở `PUT /users/me/profile`: nếu cập nhật `currentWeightKg` mà `weight_records` đang rỗng (0 bản ghi) thì tự tạo bản ghi cân nặng khởi tạo đầu tiên. Goals có `targetWeightKg`, `eat_back_ratio` (`0.50`/`0.75`/`1.00`), `calorie_floor_mode` (`WARN`/`CLAMP`), `min_calorie_floor_kcal`. `DELETE /users/me` xóa đồng bộ DB + ảnh S3 (`NFR-020`). |
| AI Food Scan | `POST /scans/presign`, `POST /scans/analyze`, `POST /scans/{analysisId}/confirm`, `POST /scans/{analysisId}/cancel` | MVP | `POST /scans/presign` kiểm tra chéo `users.ai_consent_accepted_at IS NULL` → trả `403 AI_CONSENT_REQUIRED` (`NFR-018`). Upload `temp/` → Confirm copy/move sang `meals/{user_id}/{meal_id}.jpg`. `items[].foodId` cho phép nullable khi gửi kèm `customFood` inline (tự tạo `USER_CUSTOM` + 4 dòng `food_nutrients` trong cùng `@Transactional`); nếu `foodId != null` nhưng ghi đè dinh dưỡng thì ghi vào snapshot `meal_items`, không sửa món gốc `foods`. |
| Foods & Meals | `GET / POST /foods`, `DELETE /foods/{id}`, `GET /meals?date=YYYY-MM-DD`, `POST /meals`, `PUT / DELETE /meals/{id}`, `PATCH / DELETE /meals/{mealId}/items/{itemId}` | MVP | Hỗ trợ món chuẩn (`VN_TABLE`, `USDA`) & `USER_CUSTOM`. `GET /meals` lọc theo `?date=YYYY-MM-DD` (hỗ trợ tùy chọn `?from=YYYY-MM-DD&to=YYYY-MM-DD` kèm phân trang). `POST /meals` dùng chung cơ chế `foodId` nullable + `customFood` inline. Cho phép nhiều bản ghi `meals` cùng `mealType` trong 1 ngày (giữ `image_object_key` riêng và `UNIQUE(food_analysis_id)`); UI gộp theo 4 thẻ cố định. `PATCH` sửa khẩu phần 1 món lẻ; `DELETE /meals/{mealId}/items/{itemId}` tính lại tổng và `daily_summaries`, nếu là món cuối cùng thì tự xóa luôn `meals` + ảnh S3 (`NFR-020`). |
| Workouts | `GET /exercises`, `GET / POST /workouts`, `PUT / DELETE /workouts/{id}` | MVP | Danh mục bài tập MET; ghi nhận/sửa/xóa buổi tập và tính Net MET theo cân nặng tham chiếu tại đúng ngày tập (`BR-004`, `BR-005`, `BR-007`). |
| Dashboard & Progress | `GET /dashboard/daily?date=...`, `GET /dashboard/stats?range=week|month`, `GET /weights?range=1w|1m|3m`, `POST /weights`, `PUT /weights/{id}`, `DELETE /weights/{id}` | MVP | `GET /dashboard/daily` trả Aggregator DTO (`energySnapshot`, `currentMacros`, `targetMacros`, `mealsSummary`, `workoutsSummary`, `dailyInsight` nullable) để `HomeScreen` tải < 2s (`NFR-001`) và cache offline (`UC-06`). `GET /weights` hỗ trợ `?range=1w|1m|3m` (hoặc `?from=...&to=...`), trả kèm `targetWeightKg` và `note`. `PUT`/`DELETE /weights/{id}` hỗ trợ sửa/xóa bản ghi nhập sai (`UC-08`). |
| Health Journal | `GET /journal?type=ALL|FOOD|ACTIVITY&date=...&from=...&to=...&page=0&size=20` | MVP | Timeline hợp nhất trộn `meals` (`+kcal`) và `workout_sessions` (`-kcal`) qua SQL `UNION ALL` ở Backend; lọc theo ngày đơn (`date`), khoảng ngày (`from`/`to`), loại (`ALL`/`FOOD`/`ACTIVITY`); phân trang chuẩn (`NFR-003`), sắp xếp theo `occurredAt` UTC (`m.created_at` và `COALESCE(ws.started_at, ...)`). |
| AI Coach | `GET / POST /coach/conversations`, `GET /coach/conversations/{id}/messages`, `POST /coach/conversations/{id}/messages`, `POST /coach/daily-insight` | MVP | RAG ngữ cảnh cá nhân, lưu lịch sử hội thoại, tạo Daily Insight thủ công khi người dùng bấm nút (`FR-036..FR-041`, `BR-009..BR-012`). |

## Mẫu Request / Response DTO tiêu biểu (SRS Mục 13.3)

### 1. Xác nhận kết quả quét ảnh món ăn (`POST /api/v1/scans/{analysisId}/confirm` — `UC-03`)
- **Request:**
```json
{
  "mealType": "LUNCH",
  "mealDate": "2026-12-21",
  "items": [
    {
      "foodId": "uuid-com-trang",
      "unitLabel": "1 chén",
      "quantity": 1.5,
      "grams": 225,
      "customFood": null
    },
    {
      "foodId": null,
      "unitLabel": "1 muỗng canh",
      "quantity": 1.0,
      "grams": 15,
      "customFood": {
        "name": "Nước mắm pha",
        "kcalPer100g": 65.0,
        "proteinPer100g": 5.2,
        "carbsPer100g": 9.5,
        "fatPer100g": 0.0
      }
    }
  ]
}
```
- **Validate `items[]`:** Bắt buộc có ít nhất một trong hai `foodId` hoặc `customFood` (cả hai cùng `null` → `400 VALIDATION_ERROR`). Nếu `foodId == null` và `customFood != null`, Backend tạo bản ghi `foods` (`source_type = USER_CUSTOM`, `owner_user_id = currentUserId`) cùng 4 dòng `food_nutrients` trong cùng `@Transactional` rồi gắn `food_id` vào `meal_items` (`NOT NULL`). Nếu `foodId != null` mà người dùng ghi đè dinh dưỡng, không sửa bản gốc trong `foods` mà ghi trực tiếp vào cột snapshot của `meal_items` (`item_kcal`, `item_protein_g`, `item_carb_g`, `item_fat_g`).
- **Response (`201 Created`):**
```json
{
  "code": "SUCCESS",
  "data": {
    "mealId": "uuid-meal",
    "imageUrl": "https://s3.../meals/{user_id}/{meal_id}.jpg?X-Amz-Expires=900",
    "totalKcal": 512,
    "totalProteinG": 24.5,
    "totalCarbsG": 68.0,
    "totalFatG": 15.2,
    "dailySummary": {
      "intakeKcal": 1240,
      "dynamicTargetKcal": 1842,
      "remainingKcal": 602
    }
  }
}
```

### 2. Gửi tin nhắn AI Coach (`POST /api/v1/coach/conversations/{id}/messages` — `UC-09`)
- **Request:** `{ "content": "Hôm nay tôi ăn đủ đạm chưa?" }`
- **Response (`200 OK`):**
```json
{
  "code": "SUCCESS",
  "data": {
    "messageId": "uuid-msg",
    "role": "ASSISTANT",
    "content": "Dựa trên dữ liệu bạn đã ghi nhận...",
    "provider": "ec2_llama",
    "isEstimatedDisclaimer": true
  }
}
```

### 3. Đăng ký tài khoản kèm thiết lập ban đầu (`POST /api/v1/auth/register` — `UC-01`)
- **Request (`initialSetup` tùy chọn):**
```json
{
  "email": "user@example.com",
  "password": "Password123!",
  "fullName": "Nguyễn Văn A",
  "initialSetup": {
    "biologicalSex": "MALE",
    "birthDate": "2006-03-15",
    "heightCm": 166,
    "currentWeightKg": 70.0,
    "baseActivityFactor": 1.2,
    "goalType": "LOSE",
    "goalDeltaKcal": -500,
    "targetWeightKg": 64.0,
    "eatBackRatio": 0.75,
    "calorieFloorMode": "WARN"
  }
}
```
- **Response (`201 Created`):**
```json
{
  "code": "SUCCESS",
  "message": "OK",
  "data": {
    "userId": "uuid-user",
    "accessToken": "<jwt>",
    "refreshToken": "<token>",
    "isProfileCompleted": true
  }
}
```
- *Ghi chú:* Trường `initialSetup` có thể để `null` hoặc lược bỏ. Hợp đồng API chốt dùng thống nhất `birthDate` (`YYYY-MM-DD`) thay cho `age`; giao diện `ProfileSetupScreen.kt` và model `UserProfile` đã thu thập `birthDate` và tự suy ra `age` để tính BMR.

### 4. Xóa 1 món ăn lẻ trong bữa (`DELETE /api/v1/meals/{mealId}/items/{itemId}`)
- **Response (`200 OK`):**
```json
{
  "code": "SUCCESS",
  "message": "OK",
  "data": {
    "mealId": "uuid-meal",
    "mealDeleted": true,
    "dailySummary": {
      "intakeKcal": 950,
      "dynamicTargetKcal": 1842,
      "remainingKcal": 892
    }
  }
}
```
- *Ghi chú:* Nếu `mealDeleted == false`, `data` trả kèm `totalKcal`, `totalProteinG`, `totalCarbsG`, `totalFatG` mới của bữa ăn.

### 5. Dòng thời gian hợp nhất nhật ký sức khỏe (`GET /api/v1/journal?type=ALL&page=0&size=20` — `UC-07`)
- **Response (`200 OK`):**
```json
{
  "code": "SUCCESS",
  "message": "OK",
  "data": [
    {
      "id": "uuid-meal-1",
      "type": "FOOD",
      "title": "Bữa trưa (Cơm tấm sườn)",
      "subtitle": "2 món",
      "kcalDelta": 512,
      "occurredAt": "2026-12-21T05:00:00Z",
      "date": "2026-12-21"
    },
    {
      "id": "uuid-workout-1",
      "type": "ACTIVITY",
      "title": "Chạy bộ",
      "subtitle": "60 phút • Net MET",
      "kcalDelta": -350,
      "occurredAt": "2026-12-21T10:30:00Z",
      "date": "2026-12-21"
    }
  ],
  "meta": { "page": 0, "size": 20, "totalElements": 45 },
  "timestamp": "2026-12-21T15:39:00Z"
}
```
- *Ghi chú:* `kcalDelta` dương cho `FOOD` và âm cho `ACTIVITY`; `occurredAt` là UTC (`TIMESTAMPTZ`), client quy đổi theo `users.timezone`.

### 6. Tổng quan Dashboard hằng ngày (`GET /api/v1/dashboard/daily?date=2026-12-21` — `UC-06`)
- **Response (`200 OK`):**
```json
{
  "code": "SUCCESS",
  "message": "OK",
  "data": {
    "date": "2026-12-21",
    "energySnapshot": {
      "baseTdeeKcal": 1996,
      "exerciseBurnKcal": 350,
      "goalDeltaKcal": -500,
      "eatBackRatio": 0.75,
      "dynamicTargetKcal": 1759,
      "intakeKcal": 1240,
      "remainingKcal": 519,
      "minCalorieFloorKcal": 1500,
      "calorieFloorMode": "WARN",
      "floorWarning": false
    },
    "currentMacros": { "proteinG": 82.0, "carbsG": 140.0, "fatG": 38.0 },
    "targetMacros": { "proteinG": 130.0, "carbsG": 190.0, "fatG": 52.0 },
    "mealsSummary": [
      { "mealType": "BREAKFAST", "totalKcal": 420, "itemCount": 2 },
      { "mealType": "LUNCH", "totalKcal": 820, "itemCount": 3 }
    ],
    "workoutsSummary": [
      { "id": "uuid-ws-1", "title": "Chạy bộ", "startedAt": "2026-12-21T10:30:00Z", "durationMinutes": 60, "intensity": "MODERATE", "burnKcal": 350 }
    ],
    "dailyInsight": null
  },
  "timestamp": "2026-12-21T15:39:00Z"
}
```
- *Ghi chú:* `dailyInsight` để nullable, chỉ có dữ liệu nếu người dùng đã bấm tạo insight thủ công (`POST /coach/daily-insight`); `minCalorieFloorKcal` phục vụ hiển thị ngưỡng sàn trên `CalorieBalanceCard`; `startedAt` (UTC) và `intensity` (`LIGHT | MODERATE | VIGOROUS`) phục vụ `WorkoutCard` trên `HomeScreen.kt`.

### 7. Lịch sử cân nặng (`GET /api/v1/weights?range=1m` — `UC-08`)
- **Response (`200 OK`):**
```json
{
  "code": "SUCCESS",
  "message": "OK",
  "data": {
    "targetWeightKg": 64.0,
    "records": [
      { "id": "uuid-w1", "recordedDate": "2026-12-01", "weightKg": 70.5, "note": "Đo buổi sáng sau khi ngủ dậy" },
      { "id": "uuid-w2", "recordedDate": "2026-12-21", "weightKg": 69.8, "note": null }
    ]
  }
}
```

### 8. Cập nhật hồ sơ & quyền riêng tư AI (`PUT /api/v1/users/me/profile`)
- **Request:**
```json
{
  "fullName": "Nguyễn Văn A",
  "biologicalSex": "MALE",
  "birthDate": "2006-03-15",
  "heightCm": 166,
  "currentWeightKg": 70.0,
  "baseActivityFactor": 1.2,
  "aiImageConsentGranted": true
}
```
- *Ghi chú:* `aiImageConsentGranted = true` gán `users.ai_consent_accepted_at = NOW()` (nếu đang `NULL`); `false` gán về `NULL` (thu hồi quyền). `GET /users/me/profile` trả kèm `aiImageConsentGranted` và `aiConsentAcceptedAt` (chỉ đọc).

## Bảng mã lỗi nghiệp vụ
| HTTP | Code | Tình huống |
|---|---|---|
| 400 | `VALIDATION_ERROR` | Sai định dạng, vượt ngưỡng biên, hoặc `items[]` có cả `foodId` lẫn `customFood` đều `null` |
| 400 | `REFERENCE_WEIGHT_MISSING` | Ghi nhận bài tập trước bản ghi `weight_records` đầu tiên (`BR-005`) |
| 401 | `TOKEN_EXPIRED` / `REFRESH_TOKEN_REVOKED` | Hết hạn access token hoặc tái sử dụng refresh token đã rotation/thu hồi |
| 403 | `FORBIDDEN_RESOURCE` / `AI_CONSENT_REQUIRED` | Truy cập/sửa/xóa dữ liệu của user khác (`NFR-006`); hoặc chưa bật đồng ý gửi ảnh món ăn tới dịch vụ AI bên thứ ba (`users.ai_consent_accepted_at IS NULL`) khi gọi `POST /scans/presign` (`NFR-018`) |
| 404 | `RESOURCE_NOT_FOUND` | Không tìm thấy `meal`, `food`, `workout`, `analysisId` |
| 409 | `EMAIL_ALREADY_EXISTS` / `ANALYSIS_ALREADY_CONFIRMED` | Trùng email hoặc xác nhận lại lần quét đã lưu |
| 413 | `IMAGE_TOO_LARGE` | Ảnh vượt quá 5 MB (5.242.880 bytes) |
| 415 | `UNSUPPORTED_IMAGE_TYPE` | Ngoài `image/jpeg`, `image/png`, `image/webp` |
| 422 | `AI_FOOD_NOT_RECOGNIZED` | Ảnh mờ hoặc không nhận diện được món ăn (`NFR-012`) |
| 503 | `AI_SERVICE_UNAVAILABLE` | Cả AI Primary và Fallback đều lỗi/timeout (`NFR-013`, `NFR-014b`) |

## Trạng thái đồng bộ hợp đồng API & Client
- Toàn bộ các điểm DTO đã chốt (`carbs*`, `minCalorieFloorKcal`, `startedAt`/`intensity` trong `GET /dashboard/daily`, `POST /auth/forget_password` đánh dấu `(Deferred)`, và `birthDate` ISO-8601 `yyyy-MM-dd`) đã đồng bộ giữa SRS, `docs/api-contract.md` và mã nguồn Android (`ProfileSetupScreen.kt`, `UserProfile`, `ValidationRules`). Khi triển khai Backend, chỉ cần lưu `birth_date` và tùy chọn trả kèm `age` tính sẵn.
