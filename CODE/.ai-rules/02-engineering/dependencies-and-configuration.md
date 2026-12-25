# Dependencies & Configuration

- Kiểm tra dependency hiện có trước khi thêm thư viện.
- Trước khi thêm/nâng/xóa dependency, đánh giá lý do, maintenance, license, security, compatibility, bundle/runtime impact.
- Không nâng major version hàng loạt ngoài phạm vi.
- Cập nhật manifest và lockfile nhất quán bằng package manager của dự án.
- Không sửa lockfile thủ công nếu package manager có thể tạo lại.
- Tách cấu hình theo môi trường; không hardcode secret hoặc giá trị môi trường.
- Cung cấp validation cho cấu hình bắt buộc khi khởi động.
- Không in toàn bộ environment/config ra log.
- Không xóa package “có vẻ không dùng” khi chưa kiểm tra dynamic import, plugin, build và runtime usage.
