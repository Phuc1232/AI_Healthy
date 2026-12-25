# Orthogonality Rules

## Mục tiêu
Thiết kế các thành phần sao cho mỗi thành phần có trách nhiệm tập trung và những thay đổi trong một thành phần chỉ ảnh hưởng đến các thành phần thực sự liên quan. Orthogonality giúp giới hạn side effects và blast radius.

## MUST
- Xác định rõ trách nhiệm, boundary và contract của từng module, layer hoặc service.
- Giữ cohesion cao: các thành phần trong cùng module phải phục vụ một trách nhiệm hoặc một nhóm trách nhiệm liên quan chặt chẽ.
- Giảm coupling không cần thiết giữa các module; ưu tiên giao tiếp qua contract/interface đã được xác định.
- Đảm bảo thay đổi implementation nội bộ không buộc consumer thay đổi nếu contract không đổi.
- Kiểm tra blast radius trước khi sửa shared component, global configuration, common utility, schema hoặc public contract.
- Tránh để một thay đổi nghiệp vụ buộc phải sửa nhiều module không liên quan.
- Tránh circular dependency, hidden dependency và shared mutable state không được kiểm soát.
- Khi cần thay đổi nhiều module, giải thích dependency thực sự khiến các module đó phải thay đổi.
- Giữ ranh giới dữ liệu và quyền sở hữu dữ liệu rõ ràng; không truy cập trực tiếp nội bộ module khác nếu kiến trúc không cho phép.

## SHOULD
- Ưu tiên module độc lập có thể hiểu, kiểm thử và thay đổi trong phạm vi nhỏ.
- Dùng interface, adapter hoặc event contract khi chúng giải quyết coupling thực tế.
- Đặt logic gần nơi sở hữu dữ liệu và quy tắc nghiệp vụ tương ứng.
- Thiết kế test để phát hiện side effects ngoài boundary dự kiến.

## MUST NOT
- Không hiểu orthogonality là các module hoàn toàn không có dependency; dependency hợp lệ vẫn cần thiết.
- Không tạo interface hoặc abstraction cho mọi hàm/module chỉ để đạt cảm giác “loose coupling”.
- Không phân tách module tùy tiện làm tăng số lượng boundary, network call hoặc độ phức tạp vận hành.
- Không để shared utility trở thành nơi tập trung business logic của nhiều domain.

## Câu hỏi kiểm tra
- Một thay đổi chỉ trong module A có buộc module B thay đổi không? Nếu có, dependency đó có hợp lý không?
- Contract nào đang được các consumer phụ thuộc?
- Side effects và blast radius của thay đổi là gì?
- Có thể kiểm thử module này độc lập ở mức phù hợp không?
- Có dependency vòng hoặc phụ thuộc ngầm nào không?
