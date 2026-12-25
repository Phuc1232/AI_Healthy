# Git & Change Management

- Kiểm tra `git status` và diff trước khi sửa.
- Không ghi đè, reset, checkout đè hoặc xóa thay đổi chưa commit của người dùng.
- Không force push, rewrite shared history, xóa branch/tag hoặc chạy lệnh destructive nếu chưa được cho phép.
- Không tự commit/push/merge trừ khi người dùng hoặc workflow đã ủy quyền rõ.
- Giữ mỗi thay đổi tập trung; tránh format toàn repository không cần thiết.
- Không sửa file generated/vendor/lockfile ngoài nhu cầu thực tế.
- Khi có conflict, không tự chọn bỏ thay đổi của người khác; phân tích và hỏi nếu không thể xác định đúng.
- Báo rõ các file thay đổi và mục đích.
