# ADR-0001: Monorepo Layout & Baseline Decisions

- **Status:** Accepted
- **Date:** 2026-12-19
- **Context:** Khởi tạo cấu trúc repository `CODE/` tuân thủ bộ quy tắc AI Rules Enterprise v2.0 (`.agents/Rule_System/`), tài liệu handoff UI/UX (`.agents/Rule_UI/AI_Healthy_Agent_Handoff.md`), và SRS v2.1 (`AI_Heathy.pdf`).

## Decisions
1. **Full-system monorepo:** Khởi tạo khung cho toàn bộ 3 phân hệ (`android/`, `backend/`, `ai-orchestrator/`), kèm `docs/` và `infra/`.
2. **Archive vs. active rules:** Giữ nguyên `.agents/` làm bản gốc lưu trữ (không chỉnh sửa); copy `AGENTS.md` và `.ai-rules/` ra thư mục gốc `CODE/` để làm quy tắc active, đồng thời thêm `AGENTS.md` cục bộ cho từng phân hệ và cập nhật `README.md` gốc với đường dẫn chính xác.
3. **Android configuration:** `minSdk = 26`, `applicationId` / package gốc = `com.aihealthy.app`.
4. **Backend namespace:** `com.aihealthy.backend` (tách biệt với Android namespace, tổ chức Modular Monolith theo ranh giới module trong SRS mục 12.1).
5. **Deferred scope:** `POST /auth/forget_password` (xuất hiện ở SRS trang 44 dạng viết thường `post`, chưa có đặc tả luồng chi tiết) được hoãn sang giai đoạn sau.

## Consequences
- Các công cụ và AI coding agent đều có điểm vào quy tắc chuẩn tại root (`AGENTS.md`, `.ai-rules/`) và ranh giới rõ ở từng phân hệ.
- Bản gốc `.agents/` vẫn nguyên vẹn để đối chiếu bất cứ lúc nào.
- Chưa thêm build scripts, mã nguồn nghiệp vụ hoặc dependency chưa chốt version, tránh overengineering sớm.
