# Testing Strategy

## Chọn mức test
- Unit: logic cô lập, validation, transformation, domain rules.
- Integration: database, repository, API, queue, filesystem hoặc external adapter.
- End-to-end: luồng người dùng/hệ thống xuyên nhiều thành phần.
- Regression: lỗi đã từng xảy ra hoặc behavior dễ bị phá vỡ.
- Contract: tương thích giữa producer/consumer hoặc API clients.

## Quy tắc
- Test behavior và contract, tránh phụ thuộc implementation nội bộ không cần thiết.
- Bao phủ happy path, invalid input, permission denied, not found, boundary và failure path phù hợp.
- Test phải độc lập, lặp lại được và có cleanup.
- Không làm test yếu đi, skip hoặc xóa test chỉ để CI pass.
- Mock dependency ngoài khi cần cô lập; không mock chính logic đang cần kiểm chứng.
- Dữ liệu test không chứa secret/PII thật.
- Khi sửa bug, bổ sung regression test nếu khả thi.
- Nếu không chạy được test, ghi rõ lý do và phần thay thế đã kiểm tra.
