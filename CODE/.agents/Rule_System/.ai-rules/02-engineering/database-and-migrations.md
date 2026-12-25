# Database, Data Integrity & Migration Safety

## Trước thay đổi
- Đọc model/schema, migration history, foreign keys, indexes, constraints, query và dữ liệu liên quan.
- Xác định cardinality, ownership, cascade behavior và transaction boundary.
- Phân biệt xóa mềm, xóa cứng, archive, anonymization và retention; không tự chọn thay nghiệp vụ.
- Xác định ảnh hưởng tới báo cáo, audit, search index, cache, event và consumer khác.

## Migration
- Migration phải có thứ tự, có thể review và phù hợp dữ liệu hiện hữu.
- Ưu tiên migration tương thích triển khai nhiều phiên bản (expand-contract) khi hệ thống cần deploy liên tục.
- Không giả định migration rollback sẽ khôi phục dữ liệu đã mất.
- Với thao tác destructive, yêu cầu phê duyệt rõ ràng, backup/recovery plan và xác nhận môi trường.
- Không sửa migration đã áp dụng ở môi trường dùng chung nếu không có quy trình được dự án chấp thuận.
- Không chạy migration production khi chưa được ủy quyền.

## Data access
- Dùng transaction cho thay đổi nhiều bước cần tính nguyên tử.
- Xem xét concurrency, isolation, unique constraint và optimistic/pessimistic locking.
- Tránh N+1, full table scan không cần thiết và query không có giới hạn.
- Không log dữ liệu nhạy cảm.
- Bảo toàn dữ liệu hiện có; không tự tạo dữ liệu giả trong môi trường thật.
