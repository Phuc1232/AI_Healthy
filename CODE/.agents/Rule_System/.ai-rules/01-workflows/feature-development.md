# Feature Development Workflow

## Trước khi code
- Xác định actor, use case, happy path, validation, quyền truy cập và failure path.
- Làm rõ tiêu chí chấp nhận, trạng thái dữ liệu, quy tắc nghiệp vụ và yêu cầu phi chức năng.
- Tìm module tương tự, hợp đồng API, schema, UI pattern và test hiện có.
- Phân tích ảnh hưởng tới database, API, frontend, background jobs, cache, event và observability.

## Thiết kế
- Ưu tiên mở rộng pattern hiện có.
- Xác định trách nhiệm từng layer và luồng dữ liệu.
- Định nghĩa input/output, error contract và permission.
- Nếu thay đổi schema, tuân thủ `database-and-migrations.md`.
- Nếu thay đổi API, tuân thủ `api-and-integration.md`.

## Triển khai
- Làm theo lát cắt nhỏ có thể kiểm chứng.
- Không để logic nghiệp vụ quan trọng chỉ nằm ở UI.
- Validate ở ranh giới tin cậy; kiểm tra quyền ở server.
- Không trả dữ liệu thừa hoặc dữ liệu nhạy cảm.
- Thêm test cho hành vi mới và các trường hợp biên.

## Hoàn tất
Đối chiếu từng tiêu chí chấp nhận; kiểm tra tương thích ngược, lỗi, log và tài liệu.
