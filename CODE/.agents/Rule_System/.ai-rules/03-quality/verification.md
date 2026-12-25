# Verification & Evidence

Trước khi kết luận, xác định các kiểm tra phù hợp với loại thay đổi.

## Ví dụ kiểm tra
- Format/lint.
- Static analysis/type checking.
- Build/compile.
- Unit/integration/e2e tests.
- Migration validation trên môi trường an toàn.
- API contract/schema validation.
- Manual smoke test nếu cần.
- Security/performance checks khi phạm vi yêu cầu.

## Bằng chứng
- Chỉ ghi lệnh đã thực sự chạy.
- Ghi kết quả pass/fail, số test nếu công cụ cung cấp và lỗi liên quan.
- Phân biệt: **Verified**, **Not run**, **Blocked**, **Failed**.
- Không suy ra toàn hệ thống hoạt động chỉ từ một unit test pass.
- Không tuyên bố performance/security đã được xác nhận nếu không có phép đo/kiểm tra phù hợp.

## Nếu kiểm tra thất bại
Đọc lỗi, phân loại lỗi do thay đổi hay môi trường, sửa trong phạm vi hoặc báo rõ blocker. Không bỏ qua lỗi để báo hoàn thành.
