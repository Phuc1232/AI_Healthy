# Coding Standards

- Tuân thủ formatter, linter, type checker và style hiện có; không tự đặt convention mới.
- Đặt tên thể hiện ý nghĩa nghiệp vụ; tránh abbreviation khó hiểu.
- Hàm/class/module nên có trách nhiệm tập trung và phạm vi hợp lý.
- Tránh duplication nhưng không tạo abstraction chỉ để loại vài dòng code.
- Xử lý lỗi rõ ràng; không nuốt exception hoặc trả success giả.
- Validate dữ liệu tại trust boundary; không lặp validation vô nghĩa ở mọi layer.
- Ưu tiên immutable data khi phù hợp; kiểm soát shared mutable state.
- Không để debug code, dead code, commented-out code hoặc TODO mơ hồ trong thay đổi hoàn tất.
- Comment giải thích lý do/constraint, không diễn giải lại code hiển nhiên.
- Không hardcode secret, credential, endpoint môi trường hoặc giá trị cấu hình thay đổi theo môi trường.


## Design for Change

Ưu tiên code có trách nhiệm tập trung, dependency rõ và thay đổi cục bộ. Tham chiếu `orthogonality.md` khi một thay đổi có thể lan qua nhiều module; tham chiếu `changeability.md` khi cân nhắc abstraction, adapter hoặc contract.
