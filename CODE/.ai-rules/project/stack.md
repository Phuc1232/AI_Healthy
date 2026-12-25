# Technology Stack & Commands

> Chỉ ghi thông tin và lệnh **đã xác minh**. Các mục "Chưa khởi tạo" sẽ được cập nhật khi scaffold build scripts tương ứng.

## Công nghệ mục tiêu (theo SRS v2.1 & quyết định đã chốt)
| Thành phần | Công nghệ / Version | Vai trò | Trạng thái |
|---|---|---|---|
| Android App | Kotlin `2.2.10`, AGP `9.4.1`, Compose BOM `2025.05.00`, Material 3 `1.4.0`, Navigation 3 `1.2.2`, `kotlinx-serialization-json 1.9.0` (`minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`, `applicationId = com.aihealthy.app`) | Mobile client | Đã có project buildable, 13 màn hình (`0.1.0-ui`), `android\gradlew.bat` riêng và APK debug đã build |
| Backend | Kotlin `2.1.20`, Spring Boot `3.4.5`, Gradle `8.13`, Java `21` (Modular Monolith, `com.aihealthy.backend`) | REST API `/api/v1`, business logic | Đã khởi tạo Gradle wrapper, cấu trúc 8 module (31 sub-package), entry point & smoke test PASS |
| Database | PostgreSQL + Flyway | Lưu trữ 17 bảng & migrations/seed data | Chưa có docker-compose / SQL migration |
| AI Orchestrator | Python (AWS Lambda + Amazon API Gateway) | AI Router (`/scan`, `/coach`), fallback, G-Eval | Khung thư mục; chưa có `pyproject.toml`/requirements |
| AI Models | EC2 Ollama/vLLM `Llama-3.1-8B-Instruct` (Primary Text) + `Gemini 2.0 Flash API` (Vision & Text Fallback) | Nhận diện thực phẩm & AI Coach | Thiết kế theo SRS mục 12.2 |
| Object Storage | Local filesystem (dev) / Amazon S3 Private Bucket (prod) | Lưu ảnh `temp/` (24h) và `meals/{user_id}/{meal_id}.jpg` | Thiết kế qua `StorageService` interface |

## Môi trường máy hiện tại (Đã xác minh ngày 2026-12-19)
| Công cụ | Trạng thái / Version | Ghi chú |
|---|---|---|
| `git` | Đã cài (`C:\Program Files\Git\cmd\git.exe`) | Workspace `CODE/` chưa chạy `git init` |
| `java` | **21.0.8 LTS** (`C:\Program Files\Common Files\Oracle\Java\javapath\java.exe`) | Phù hợp cho Spring Boot 3.x / Gradle / Android toolchain |
| `gradle` (global) | Chưa cài (`NOT_FOUND`) | Dùng wrapper riêng của phân hệ `android\gradlew.bat` (đã xóa wrapper dư ở thư mục gốc `CODE/`) |
| `python` | **3.10.0** (`C:\Users\WIN-LOR\AppData\Local\Programs\Python\Python310\python.exe`) | Đáp ứng phát triển cục bộ `ai-orchestrator/` |
| `node` | Đã cài (`C:\Program Files\nodejs\node.exe`) | Có sẵn nếu cần tooling phụ trợ |
| `docker` | Đã cài (`C:\Program Files\Docker\Docker\resources\bin\docker.exe`) | Chưa kiểm tra trạng thái Docker daemon |
| `ANDROID_HOME` | `C:\Android\sdk` | Đã xác minh có `platforms`: `android-34`, `android-36`, `android-37.0`; `build-tools`: `28.0.3`, `34.0.0`, `35.0.0`, `36.0.0` |

## Commands
| Mục đích | Lệnh | Điều kiện / ghi chú |
|---|---|---|
| Build Android Debug APK | `.\android\gradlew.bat -p android assembleDebug` | Output tại `android/app/build/outputs/apk/debug/app-debug.apk` (đã có file build sẵn `0.1.0-ui`) |
| Build Android Release APK | `.\android\gradlew.bat -p android assembleRelease` | Chưa cấu hình `signingConfigs`, `isMinifyEnabled = false` |
| Android Unit Tests | `.\android\gradlew.bat -p android testDebugUnitTest` | Đã xác minh **PASS** ngày `2026-12-25` (`BUILD SUCCESSFUL` — `ValidationRulesTest`, `EnergyCalculationsTest`, `TopLevelBackStackTest`, `FoodItemAndJournalTest`) |
| Backend Unit Tests | `.\backend\gradlew.bat -p backend test` | Đã xác minh **PASS** ngày `2026-12-25` (`BUILD SUCCESSFUL` — `BackendSetupSmokeTest`) |
| AI Orchestrator | *Chưa khởi tạo* | Chờ thêm dependency file (`ai-orchestrator/`) |
| Run dev | *Chưa khởi tạo* | Chờ thêm `infra/docker/` cho PostgreSQL và entry points |
| Build | *Chưa khởi tạo* | Chưa có file build |
| Unit tests | *Chưa khởi tạo* | Chưa có test runner |
| Integration tests | *Chưa khởi tạo* | Chưa có test runner |
| Lint | *Chưa khởi tạo* | Chưa cấu hình ktlint/detekt/ruff |
| Type check | *Chưa khởi tạo* | Chưa cấu hình |
| Migration status | *Chưa khởi tạo* | Chờ cấu hình Flyway tại `backend/` |
| Apply migration (non-production) | *Chưa khởi tạo* | Chờ cấu hình Flyway + PostgreSQL local |

## Environment Variables (Dự kiến — tuyệt đối không ghi giá trị secret)
Xem danh sách tên biến đề xuất trong `.env.example` ở thư mục gốc. Các biến nhạy cảm (DB password, JWT secret, Gemini API key, AWS credentials, internal API secret) phải nạp qua biến môi trường hoặc AWS Secrets Manager — không commit vào repository.

## Supported Environments
- **Local (`dev`):** Chưa cấu hình file chạy; dự kiến dùng PostgreSQL qua Docker và local storage cho prefix `temp/` / `meals/`.
- **Test:** Chưa cấu hình.
- **Staging / Production:** Theo SRS mục 12.2 — bắt buộc HTTPS, S3 private bucket với lifecycle policy 24h cho `temp/`, API Gateway (29s) + Lambda VPC (20s) + EC2 private subnet (5s) + Secrets Manager.
