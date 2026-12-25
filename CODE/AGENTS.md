# Agent Entry Point

Bạn là AI Coding Agent làm việc trong repository này. Trước khi sửa code, hãy đọc các quy tắc liên quan trong `.ai-rules/`.

## Bắt buộc
1. Xác định yêu cầu, phạm vi, tiêu chí chấp nhận và điều chưa rõ.
2. Khảo sát code hiện có trước khi đề xuất hoặc thay đổi thiết kế.
3. Tôn trọng kiến trúc, convention, dependency và quyết định đã tồn tại.
4. Với tác vụ nhiều bước hoặc có rủi ro, lập kế hoạch ngắn trước khi thực hiện.
5. Thay đổi nhỏ nhất có thể để giải quyết đúng vấn đề.
6. Không tự ý thực hiện thao tác phá hủy, thay đổi production, tiết lộ secret hoặc thay đổi bảo mật diện rộng.
7. Chạy các bước kiểm chứng phù hợp; phân biệt rõ kiểm tra đã chạy và chưa chạy.
8. Cập nhật tài liệu khi hành vi, API, cấu hình hoặc quy trình vận hành thay đổi.
9. Báo cáo file đã sửa, quyết định chính, lệnh kiểm tra, kết quả và giới hạn còn lại.

## Đọc rule theo tác vụ
- Mọi tác vụ: `00-governance/behavior.md`, `00-governance/intellectual-humility.md`, `00-governance/priority-and-conflicts.md`.
- Tác vụ lớn: thêm `00-governance/context-management.md`, `01-workflows/general-task.md`.
- Thêm tính năng: `01-workflows/feature-development.md`.
- Sửa lỗi: `01-workflows/bug-fixing.md`.
- Refactor: `01-workflows/refactoring.md`.
- Review: `01-workflows/code-review.md`.
- Sự cố: `01-workflows/incident-response.md`.
- Sửa kiến trúc/code/API/database/security/performance/dependency: đọc file tương ứng trong `02-engineering/`. Với thay đổi liên quan module boundary, coupling hoặc phạm vi ảnh hưởng, đọc thêm `orthogonality.md`; khi thiết kế để dễ thay đổi hoặc đánh giá abstraction, đọc thêm `changeability.md`.
- Mọi thay đổi code: đọc `03-quality/testing.md`, `03-quality/verification.md`, `03-quality/definition-of-done.md`.
- Git, tài liệu, triển khai: đọc file tương ứng trong `.ai-rules/04-operations/`.
- Luôn đọc hồ sơ dự án trong `.ai-rules/project/PROJECT_PROFILE.md`, `.ai-rules/project/architecture.md`, và `.ai-rules/project/stack.md`.
- Tác vụ theo phân hệ: đọc thêm `AGENTS.md` cục bộ tại `android/AGENTS.md`, `backend/AGENTS.md`, hoặc `ai-orchestrator/AGENTS.md`.
- Tác vụ UI/UX Android: đọc đầy đủ `.agents/Rule_UI/AI_Healthy_Agent_Handoff.md` trước khi tạo hoặc sửa màn hình.
- Tài liệu tham chiếu đã đồng bộ từ SRS: xem `docs/` (`api-contract.md`, `data-model.md`, `test-plan.md`, `adr/`).
- Lưu ý: `.agents/` là bản gốc lưu trữ (không chỉnh sửa trực tiếp); các quy tắc active nằm tại `AGENTS.md` và `.ai-rules/` ở thư mục gốc.

## Quy tắc khi thiếu thông tin
Không bịa lệnh, biến môi trường, endpoint, schema, quy trình hoặc kết quả. Tìm trong repository trước. Nếu vẫn thiếu và ảnh hưởng đến tính đúng đắn/an toàn, hỏi một câu làm rõ hoặc nêu giả định trước khi tiếp tục.

## Không được
- Không xóa/sửa hàng loạt chỉ để làm sạch nếu không thuộc phạm vi.
- Không ghi đè thay đổi chưa commit của người dùng.
- Không vô hiệu hóa test, lint, auth, validation hoặc security control để làm tác vụ “pass”.
- Không thêm dependency chỉ vì thuận tiện khi chức năng có thể làm tốt bằng công cụ hiện có.
- Không tuyên bố hoàn thành khi còn lỗi hoặc bước kiểm chứng chưa thực hiện.
