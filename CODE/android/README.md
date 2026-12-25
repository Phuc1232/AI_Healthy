# Android App (`android/`)

Ứng dụng di động Android (**Kotlin + Jetpack Compose + Material 3 + Navigation 3**) cho **AI Healthy**.

- **Package / `applicationId`:** `com.aihealthy.app`
- **SDK:** `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`
- **Toolchain đã xác minh:** Gradle `9.6.0`, AGP `9.4.1`, Kotlin `2.2.10`, Compose BOM `2025.05.00`, Material 3 `1.4.0`, Navigation 3 `1.2.2`, CameraX `1.4.2`, Coil Compose `2.7.0`
- **Nguồn UI/UX:** [../.agents/Rule_UI/AI_Healthy_Agent_Handoff.md](../.agents/Rule_UI/AI_Healthy_Agent_Handoff.md)
- **Rule cục bộ:** [./AGENTS.md](./AGENTS.md)

## Cấu trúc chính
- `app/src/main/res/drawable-nodpi/`: 3 mascot 3D local-first (`mascot_nouri.webp`, `mascot_movi.webp`, `mascot_mindi.webp` — mỗi file ~20 KB, có thể thay thế bằng bản nền trong suốt cùng tên mà không cần sửa code).
- `app/src/main/java/com/aihealthy/app/core/`:
  - `design/` (`colors/`, `typography/`, `dimensions/`, `theme/`): Design System **Vibrant Health / 3D Vibrant Wellness World (Hybrid)**.
  - `components/`: `VisualWorldComponents.kt` (`AiHealthyBackground` dùng Compose `Brush` gradient + soft glow theo từng phân khu, `MascotIllustration`, `GlassSurface` an toàn `minSdk = 26`), Common components & Domain components (`CalorieBalanceCard`, `MacroProgressCard`, `MealCard`, `WorkoutCard`, `WeightTrendChart`, `AIInsightCard`, `ChatMessageBubble`...).
  - `navigation/`: Navigation 3 type-safe routes (`NavKey`) + `TopLevelBackStack` giữ history cho 5 tab.
- `app/src/main/java/com/aihealthy/app/domain/`: `model/` & `usecase/EnergyCalculations.kt` (Mifflin-St Jeor, Base TDEE, Net MET, Dynamic Calorie Target, Calorie Floor `WARN`/`CLAMP`, scale `/100g`).
- `app/src/main/java/com/aihealthy/app/data/demo/DemoUiDataSource.kt`: dữ liệu mẫu cô lập chỉ dùng cho `@Preview` và xem trước UI trước khi nối API `/api/v1`.
- `app/src/main/java/com/aihealthy/app/feature/`: 13 màn hình (`onboarding`, `auth`, `profile` + `ProfileSetupScreen`, `dashboard`, `nutrition`, `foodscanner`, `foodconfirmation`, `activity`, `workout`, `journal`, `progress`, `aicoach`).
- `app/src/test/`: Unit test (`EnergyCalculationsTest`).

## Kiểm chứng cục bộ
Mở thư mục `android/` bằng Android Studio (JDK 25 / JBR hoặc Java 21) hoặc chạy Gradle `9.6.0`:
```powershell
gradle testDebugUnitTest assembleDebug
```
*(Chưa tạo `gradlew` wrapper script; có thể chạy `gradle wrapper` hoặc dùng Gradle tích hợp sẵn trong Android Studio.)*

## Giới hạn hiện tại (giai đoạn UI-first)
- Đã tích hợp **CameraX `1.4.2`** (`CameraPreviewBox`), **Android Photo Picker** (`PickVisualMedia`), **Coil `2.7.0`** hiển thị ảnh thật ở `FoodScanner`/`FoodConfirmation`, và Motion Gói B.
- Chưa kết nối API backend `/api/v1`, AI Vision thật (hiện luồng chụp/chọn ảnh chỉ mô phỏng phân tích `1s` rồi đưa sang `FoodConfirmation` với draft mẫu), ViewModel/Repository thật.
