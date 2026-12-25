# API & Integration Rules

- Giữ API contract nhất quán: method, path, request, response, status code và error format.
- Validate input phía server; không tin dữ liệu từ client.
- Kiểm tra authentication và authorization ở server cho từng resource/action.
- Không trả stack trace, internal path, secret hoặc dữ liệu không thuộc quyền người gọi.
- Phân trang, giới hạn kích thước request/response và timeout cho tác vụ có thể lớn.
- Thiết kế idempotency cho thao tác có thể được retry hoặc gửi lặp.
- Với tích hợp ngoài: xử lý timeout, lỗi mạng, rate limit, retry có backoff và giới hạn retry.
- Không retry thao tác không idempotent nếu chưa có cơ chế chống thực hiện trùng.
- Cân nhắc versioning và backward compatibility trước khi thay đổi contract.
- Cập nhật OpenAPI/schema/client và integration tests khi cần.
