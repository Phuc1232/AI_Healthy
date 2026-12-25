# Easy to Change Rules

## Mục tiêu
Giảm chi phí, thời gian và rủi ro khi hệ thống cần thay đổi. Tối ưu cho những thay đổi có khả năng xảy ra và đã có cơ sở, không thiết kế quá mức cho mọi tình huống tưởng tượng.

## MUST
- Ưu tiên cấu trúc giúp thay đổi phổ biến có phạm vi nhỏ, dễ hiểu, dễ kiểm thử và dễ review.
- Tách biệt business rules với chi tiết dễ thay đổi như framework, provider, transport, storage hoặc external API khi ranh giới đó mang lại lợi ích thực tế.
- Giữ public contract ổn định; đánh giá backward compatibility trước khi thay đổi API, schema, event, config hoặc dữ liệu persisted.
- Với thay đổi không tương thích, mô tả migration path, thứ tự triển khai, khả năng rollback và ảnh hưởng đến consumer.
- Ưu tiên thay đổi nhỏ, có thể đảo ngược; tránh gom nhiều quyết định độc lập vào một diff lớn.
- Khi thêm abstraction, chỉ rõ biến động nào abstraction đó đang cô lập và chi phí nó tạo ra.
- Tìm kiếm điểm thay đổi tập trung (single point of change) thay vì phải sửa cùng một quy tắc ở nhiều nơi.
- Cập nhật test và tài liệu để phản ánh behavior mới.

## SHOULD
- Cô lập những quyết định có khả năng thay đổi cao như nhà cung cấp dịch vụ, định dạng bên ngoài, chính sách tính phí hoặc quy tắc nghiệp vụ biến động.
- Dùng adapter/port/interface khi cần thay provider hoặc implementation mà không lan thay đổi đến phần còn lại.
- Ưu tiên cấu hình thay vì hardcode khi giá trị thực sự thay đổi theo môi trường hoặc vận hành.
- Duy trì migration và deprecation strategy cho contract được nhiều consumer sử dụng.
- Đánh giá chi phí bảo trì và vận hành của abstraction cùng với lợi ích thay đổi.

## MUST NOT
- Không tạo abstraction, plugin system, generic framework hoặc extension point cho các nhu cầu chưa có bằng chứng.
- Không áp dụng “future-proofing” bằng cách làm phức tạp hệ thống hiện tại.
- Không đánh đồng easy to change với ít dòng code, ít file hoặc số lượng interface lớn.
- Không phá vỡ contract hiện tại chỉ để implementation mới gọn hơn.
- Không thay đổi nhiều lớp không liên quan trong cùng một tác vụ nếu không có lý do rõ ràng.

## Ví dụ
Nếu ứng dụng có khả năng cần đổi nhà cung cấp lưu trữ ảnh, có thể đặt một `StorageProvider` boundary để business flow không phụ thuộc trực tiếp vào SDK của một provider. Tuy nhiên, nếu dự án chỉ có một implementation ổn định và không có nhu cầu thay thế hợp lý, không cần tạo thêm abstraction chỉ vì giả định tương lai.

## Câu hỏi kiểm tra
- Thay đổi phổ biến tiếp theo sẽ phải sửa những thành phần nào?
- Quyết định dễ biến động đã được cô lập ở đúng boundary chưa?
- Abstraction này giải quyết nhu cầu thực tế nào?
- Có breaking change không? Consumer cũ được xử lý thế nào?
- Thay đổi có nhỏ, kiểm thử được và rollback được không?
