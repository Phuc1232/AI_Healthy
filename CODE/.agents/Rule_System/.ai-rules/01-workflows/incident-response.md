# Incident & Failure Response

## Ưu tiên
1. Bảo vệ người dùng, dữ liệu và hệ thống.
2. Ngăn sự cố lan rộng.
3. Giữ bằng chứng phục vụ điều tra.
4. Khôi phục dịch vụ bằng phương án an toàn.
5. Tìm root cause và ngăn tái diễn.

## Quy tắc
- Không thực hiện thao tác phá hủy khi chưa hiểu phạm vi.
- Không xóa log/bằng chứng hoặc che giấu lỗi.
- Không chạy lệnh production, migration, restart diện rộng hay thay đổi quyền nếu chưa được cho phép.
- Đánh giá blast radius, dependency, dữ liệu có thể mất và khả năng rollback.
- Ưu tiên mitigation có thể đảo ngược.
- Ghi lại timeline, triệu chứng, giả thuyết, hành động, kết quả.
- Sau khôi phục, đề xuất regression test, monitoring/alert và action items.
