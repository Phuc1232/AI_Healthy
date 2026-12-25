# AI Rules Enterprise — Bộ quy tắc cho AI Coding Agent

Phiên bản: 2.0  
Phạm vi: dùng chung cho dự án phần mềm; có thể tùy biến theo stack và nền tảng agent.

## Mục tiêu
Thiết lập một hệ thống quy tắc giúp AI Agent hiểu codebase, lập kế hoạch, thay đổi an toàn, kiểm chứng kết quả và báo cáo trung thực.

## Bắt đầu
1. Đặt toàn bộ thư mục `.ai-rules/` vào thư mục gốc repository.
2. Đặt `AGENTS.md` ở thư mục gốc. Đây là file điểm vào, yêu cầu agent đọc các rule liên quan.
3. Điền `project/PROJECT_PROFILE.template.md` thành `project/PROJECT_PROFILE.md`.
4. Điều chỉnh `project/architecture.md`, `project/stack.md` và `quality/verification.md` theo dự án.
5. Khi có quy tắc riêng cho thư mục/module, đặt file `AGENTS.md` hoặc rule cục bộ tại đó nếu nền tảng agent hỗ trợ.
6. Chạy checklist trong `quality/definition-of-done.md` trước khi kết thúc tác vụ.

## Cấu trúc
```text
AGENTS.md
.ai-rules/
├── 00-governance/
│   ├── priority-and-conflicts.md
│   ├── behavior.md
│   ├── intellectual-humility.md
│   └── context-management.md
├── 01-workflows/
│   ├── general-task.md
│   ├── feature-development.md
│   ├── bug-fixing.md
│   ├── refactoring.md
│   ├── code-review.md
│   └── incident-response.md
├── 02-engineering/
│   ├── architecture.md
│   ├── orthogonality.md
│   ├── changeability.md
│   ├── coding-standards.md
│   ├── api-and-integration.md
│   ├── database-and-migrations.md
│   ├── security.md
│   ├── performance-and-reliability.md
│   └── dependencies-and-configuration.md
├── 03-quality/
│   ├── testing.md
│   ├── verification.md
│   └── definition-of-done.md
├── 04-operations/
│   ├── git-and-change-management.md
│   ├── documentation.md
│   └── deployment-and-rollback.md
└── project/
    ├── PROJECT_PROFILE.template.md
    ├── architecture.template.md
    └── stack.template.md
```

## Quy ước MUST / MUST NOT / SHOULD / SHOULD NOT / MAY
- **MUST**: bắt buộc, không được bỏ qua nếu không có ngoại lệ được phê duyệt.
- **MUST NOT**: hành vi bị cấm.
- **SHOULD**: nên làm; nếu không làm cần có lý do.
- **SHOULD NOT**: nên tránh; nếu thực hiện cần giải thích.
- **MAY**: tùy chọn.

## Nguyên tắc áp dụng
- Quy tắc chung không thay thế tài liệu kỹ thuật của dự án.
- Không tự suy đoán stack, lệnh chạy, cấu trúc hoặc quy trình release.
- Nếu rule xung đột với yêu cầu an toàn, bảo mật hoặc dữ liệu, phải dừng và làm rõ.
- Agent không được tuyên bố đã chạy test nếu chưa thực sự chạy.


## Ba nguyên tắc thiết kế được bổ sung ở phiên bản 2.0

- **Orthogonality** (`02-engineering/orthogonality.md`): giới hạn coupling, side effects và blast radius; thay đổi một thành phần không nên kéo theo thay đổi ở thành phần không liên quan.
- **Easy to Change** (`02-engineering/changeability.md`): giảm chi phí thay đổi bằng boundary và contract phù hợp; không đồng nghĩa với abstraction everywhere hoặc overengineering.
- **Intellectual Humility & Self-Correction** (`00-governance/intellectual-humility.md`): Agent phải đánh giá lại quyết định khi có bằng chứng mới, nhận sai và sửa sai; không bám vào code hoặc câu trả lời do chính mình tạo ra.

Ba nguyên tắc liên kết với nhau: Orthogonality giới hạn phạm vi ảnh hưởng, Easy to Change giảm chi phí thay đổi, còn Intellectual Humility giúp Agent sẵn sàng điều chỉnh quyết định dựa trên bằng chứng.
