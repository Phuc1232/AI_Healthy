# Code Review Workflow

Review theo thứ tự ưu tiên:
1. Correctness: lỗi logic, điều kiện biên, race condition, transaction.
2. Security & privacy: auth, authorization, injection, secret, data exposure.
3. Data integrity: migration, constraint, consistency, duplicate/lost updates.
4. Compatibility: API, schema, event, config, client cũ.
5. Reliability: timeout, retry, idempotency, failure handling.
6. Performance: query, N+1, memory, network, algorithm.
7. Maintainability: coupling, naming, duplication, complexity.
8. Tests & docs: coverage của behavior và tài liệu cần cập nhật.

Mỗi finding cần có severity, vị trí, tình huống gây lỗi, tác động và hướng khắc phục. Không nêu ý kiến phong cách cá nhân như lỗi nghiêm trọng nếu không có convention hoặc tác động rõ ràng. Không khẳng định code an toàn/chính xác tuyệt đối.


## Orthogonality & Changeability Review

- Kiểm tra coupling, cohesion, dependency vòng, hidden dependency và blast radius.
- Xác định thay đổi có lan sang module không liên quan hoặc làm consumer phải sửa ngoài dự kiến không.
- Đánh giá abstraction mới có cô lập một biến động thực tế hay chỉ làm tăng độ phức tạp.
- Kiểm tra backward compatibility, migration path và khả năng rollback.
