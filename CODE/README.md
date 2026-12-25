# AI Healthy — Monorepo (AI Personal Fitness Assistant)

Monorepo cho hệ thống **AI Healthy** được tổ chức theo **SRS v2.1 (v0.3 – Draft)** (`AI_Heathy.pdf`) và bộ quy tắc **AI Rules Enterprise v2.0** (`.ai-rules/`).

## Trạng thái hiện tại
- Đã hoàn tất khung cấu trúc monorepo cho toàn bộ hệ thống và tài liệu nền tảng.
- **`android/`:** Đã khởi tạo project Android Kotlin + Jetpack Compose (`0.1.0-ui`), có `android\gradlew.bat` riêng, 13 màn hình UI, unit test mẫu (`EnergyCalculationsTest.kt`) và APK debug đã build tại `android/app/build/outputs/apk/debug/app-debug.apk`.
- **`backend/` và `ai-orchestrator/`:** Vẫn ở dạng khung thư mục, chưa có build scripts, mã nguồn nghiệp vụ, database migration hoặc `git init`.

### Lệnh build Android nhanh
```powershell
cd android
.\gradlew.bat assembleDebug
```
*(Hoặc từ root: `.\android\gradlew.bat -p android assembleDebug`)*

## Cấu trúc thư mục
```text
CODE/
├── AGENTS.md                         # Điểm vào quy tắc active cho AI Agent ở thư mục gốc
├── .ai-rules/                        # Bộ quy tắc active (copy từ .agents/Rule_System/.ai-rules/)
│   ├── 00-governance/
│   ├── 01-workflows/
│   ├── 02-engineering/
│   ├── 03-quality/
│   ├── 04-operations/
│   └── project/                      # Hồ sơ dự án đã điền từ SRS v2.1
│       ├── PROJECT_PROFILE.md
│       ├── architecture.md
│       └── stack.md
├── .agents/                          # [BẢN GỐC LƯU TRỮ — không chỉnh sửa trực tiếp]
│   ├── Rule_System/                  # Bản gốc AI Rules Enterprise v2.0
│   └── Rule_UI/
│       └── AI_Healthy_Agent_Handoff.md
├── android/                          # Kotlin + Jetpack Compose (minSdk = 26, com.aihealthy.app)
│   ├── AGENTS.md
│   └── app/src/main/java/com/aihealthy/app/
├── backend/                          # Kotlin + Spring Boot Modular Monolith (com.aihealthy.backend)
│   ├── AGENTS.md
│   └── src/main/kotlin/com/aihealthy/backend/
├── ai-orchestrator/                  # AWS AI Orchestration Layer (Python Lambda + prompts + G-Eval)
│   ├── AGENTS.md
│   ├── src/
│   ├── evals/
│   └── tests/
├── docs/                             # Tài liệu kỹ thuật đã đồng bộ từ SRS v2.1
│   ├── api-contract.md
│   ├── data-model.md
│   ├── test-plan.md
│   └── adr/0001-monorepo-and-baseline-decisions.md
├── infra/                            # Hạ tầng local dev (docker/) & tham chiếu AWS (aws/)
├── .env.example                      # Mẫu tên biến môi trường (không chứa secret thật)
└── .gitignore
```

## Quy tắc sử dụng tài liệu rule & lưu trữ
- **Nguồn active (khi làm việc):** [AGENTS.md](./AGENTS.md), [`.ai-rules/`](./.ai-rules/), cùng các file `AGENTS.md` cục bộ tại [android/AGENTS.md](./android/AGENTS.md), [backend/AGENTS.md](./backend/AGENTS.md), và [ai-orchestrator/AGENTS.md](./ai-orchestrator/AGENTS.md).
- **Hồ sơ dự án:**
  - [PROJECT_PROFILE.md](./.ai-rules/project/PROJECT_PROFILE.md)
  - [architecture.md](./.ai-rules/project/architecture.md)
  - [stack.md](./.ai-rules/project/stack.md)
- **Bản gốc lưu trữ:** [`.agents/`](./.agents/) được giữ nguyên để đối chiếu nguồn ban đầu:
  - Quy tắc hệ thống gốc: [`.agents/Rule_System/`](./.agents/Rule_System/) (lưu ý `README.md` bên trong `.agents/Rule_System/` mô tả cấu trúc mẫu trước khi copy ra root; đường dẫn thực tế đang dùng xem tại README gốc này).
  - Handoff UI/UX Android: [`.agents/Rule_UI/AI_Healthy_Agent_Handoff.md`](./.agents/Rule_UI/AI_Healthy_Agent_Handoff.md).

## Quyết định nền tảng đã chốt
- **Phạm vi monorepo:** Đầy đủ 3 phân hệ (`android/`, `backend/`, `ai-orchestrator/`) + `docs/` + `infra/`.
- **Android:** `minSdk = 26`, `package` / `applicationId = com.aihealthy.app`.
- **Backend:** `com.aihealthy.backend` (Modular Monolith, REST `/api/v1`, Flyway + PostgreSQL).
- **Hoãn sang giai đoạn sau:** Endpoint `POST /auth/forget_password` (đã ghi chú trong [docs/api-contract.md](./docs/api-contract.md)).
