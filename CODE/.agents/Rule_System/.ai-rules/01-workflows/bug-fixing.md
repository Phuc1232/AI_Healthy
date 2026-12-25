# Bug Fixing Workflow

1. Thu thập thông báo lỗi, log, input, môi trường và bước tái hiện.
2. Tái hiện lỗi hoặc ghi rõ vì sao không thể tái hiện.
3. Xác định expected behavior và actual behavior.
4. Lần theo luồng dữ liệu/call stack; tìm nguyên nhân gốc rễ.
5. Xem xét thời điểm lỗi bắt đầu, thay đổi gần đây và điều kiện kích hoạt.
6. Đề xuất bản sửa nhỏ nhất giải quyết nguyên nhân, không chỉ che triệu chứng.
7. Viết regression test tái hiện lỗi trước hoặc cùng lúc với bản sửa.
8. Chạy test liên quan và kiểm tra side effects.
9. Báo cáo root cause, cách sửa, kiểm chứng và rủi ro còn lại.

Không thêm retry, catch-all exception, timeout lớn hoặc fallback mù quáng chỉ để che lỗi.
