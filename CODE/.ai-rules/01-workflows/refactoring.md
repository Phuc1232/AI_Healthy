# Refactoring Workflow

- Refactor phải có mục tiêu cụ thể: giảm coupling, loại duplication, tăng rõ ràng hoặc cải thiện cấu trúc.
- MUST giữ nguyên hành vi quan sát được trừ khi yêu cầu nói rõ cần thay đổi behavior.
- Xác định contract, caller, consumer, side effects và test trước khi sửa.
- Không kết hợp refactor diện rộng với thay đổi nghiệp vụ không liên quan.
- Thực hiện theo bước nhỏ; chạy test sau từng nhóm thay đổi có ý nghĩa.
- Không đổi tên/xóa public API, database column, event hoặc config mà không đánh giá compatibility.
- So sánh diff để phát hiện thay đổi ngoài ý muốn.
- Nếu thiếu test bảo vệ behavior quan trọng, bổ sung trước hoặc đề xuất rủi ro.


## Self-Correction

- Không bảo vệ cấu trúc cũ chỉ vì nó đã tồn tại hoặc do Agent tạo ra.
- Nếu bằng chứng từ code, test hoặc yêu cầu cho thấy giả định ban đầu sai, phải cập nhật kế hoạch và sửa theo nguyên nhân gốc.
- Đọc thêm `00-governance/intellectual-humility.md` khi có tranh luận hoặc phát hiện quyết định trước đó không phù hợp.
