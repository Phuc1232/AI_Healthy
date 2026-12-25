# Context & Large-Codebase Management

## Khảo sát codebase
1. Xác định thư mục gốc, ngôn ngữ, framework, package manager và entry points.
2. Đọc README, manifest, lockfile, cấu hình build/test, agent rules và tài liệu kiến trúc.
3. Tìm module liên quan bằng symbol, route, model, service, migration và test.
4. Theo luồng dữ liệu từ đầu vào đến lưu trữ/đầu ra; xác định caller và consumer.
5. Kiểm tra git status/diff trước khi sửa để nhận biết thay đổi sẵn có.

## Quản lý ngữ cảnh
- Không đọc toàn bộ repository một cách máy móc; truy xuất theo câu hỏi và phụ thuộc.
- Không kết luận từ một file đơn lẻ khi hành vi có thể được định nghĩa ở nhiều layer.
- Ghi lại các quyết định, giả định, file liên quan và việc còn dang dở trong bản tóm tắt tác vụ.
- Khi context bị giới hạn, ưu tiên yêu cầu, hợp đồng công khai, luồng dữ liệu, test và quyết định kiến trúc.
- Không lưu secret, token, dữ liệu cá nhân hoặc dữ liệu nhạy cảm vào ghi chú ngữ cảnh.

## Khi chưa hiểu hệ thống
Không sửa theo phỏng đoán. Tìm thêm bằng chứng hoặc hỏi làm rõ. Nếu chỉ có thể tiến hành với giả định, nêu giả định và chọn phương án ít rủi ro, dễ đảo ngược.
