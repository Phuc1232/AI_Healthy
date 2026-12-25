# Android Module Rules (`android/`)

Trước khi tạo hoặc sửa bất kỳ màn hình/code Android nào, bắt buộc đọc:
1. [AGENTS.md](../AGENTS.md) và các rule liên quan trong [`.ai-rules/`](../.ai-rules/).
2. Toàn bộ [AI_Healthy_Agent_Handoff.md](../.agents/Rule_UI/AI_Healthy_Agent_Handoff.md).
3. [docs/api-contract.md](../docs/api-contract.md) và [docs/adr/0001-monorepo-and-baseline-decisions.md](../docs/adr/0001-monorepo-and-baseline-decisions.md).

## Quyết định đã chốt
- `applicationId` / package gốc: `com.aihealthy.app` (ưu tiên hơn tên gợi ý `com.aihealthy` trong handoff doc).
- `minSdk = 26`.
- Design direction: **Vibrant Health** (Material 3, edge-to-edge, touch target ≥ 48dp, hỗ trợ font scale).
- 4 tab điều hướng đáy (`Home`, `Nutrition`, `Activity`, `Progress`) + nút Quét ảnh trung tâm (`Food Scanner`) + nút nổi `AI Coach` (FAB) + `Profile` truy cập từ header `Home`.

## Ràng buộc kiến trúc bắt buộc
- Tách tầng rõ ràng: `feature/` (UI + ViewModel) → `domain/` (usecase/interface) → `data/` (repository/remote/local).
- Composable chỉ render UI và phát event; **không** gọi HTTP/DB trực tiếp và **không** chứa business calculation phức tạp.
- Dùng `StateFlow` / immutable UI state + `collectAsStateWithLifecycle`.
- **Không** lưu API key hoặc secret trong source code Android.
- **Không** đưa mock data vào production UI (chỉ cô lập cho `@Preview`/test).
- Đủ UI states: Loading, Empty, Error, Success, Offline, Permission denied, AI processing, AI timeout/failure, Partial AI result, Validation error, Destructive confirm.
- Không bỏ qua bước `Food Confirmation` (`BR-003`) và không hiển thị số calo như phép đo y khoa (`BR-008`, `BR-012`).
- Xin quyền camera theo ngữ cảnh khi mở Food Scanner — không xin ngay khi mở app.
