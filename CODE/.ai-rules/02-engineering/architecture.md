# Architecture Rules

- Tuân thủ kiến trúc và ranh giới module đã được dự án xác nhận.
- Mỗi module/layer phải có trách nhiệm rõ; tránh business logic bị phân tán.
- Không để domain layer phụ thuộc trực tiếp vào framework/infrastructure nếu kiến trúc dự án yêu cầu dependency inversion.
- Tránh circular dependency và hidden coupling.
- Giao tiếp giữa module qua interface/contract hiện có.
- Không tạo microservice, message broker, cache hoặc abstraction mới chỉ vì xu hướng.
- Khi đề xuất thay đổi kiến trúc, mô tả vấn đề hiện tại, phương án, trade-off, migration path và chi phí vận hành.
- Cập nhật architecture decision record (ADR) cho quyết định có ảnh hưởng dài hạn.
- Không tự ý thay đổi naming, folder convention hoặc layering toàn dự án.


## Orthogonality & Changeability

Áp dụng thêm `orthogonality.md` để đánh giá cohesion, coupling, contract và blast radius. Áp dụng `changeability.md` để đánh giá chi phí thay đổi, backward compatibility và việc cô lập những quyết định dễ biến động. Không tạo thêm layer hoặc abstraction nếu chưa chứng minh được lợi ích thực tế.
