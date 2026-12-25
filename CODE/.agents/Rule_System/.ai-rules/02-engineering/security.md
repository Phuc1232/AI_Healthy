# Security & Privacy Rules

## Nguyên tắc
Security by design, least privilege, defense in depth và fail securely.

## MUST
- Xác thực danh tính và kiểm tra quyền trên server.
- Validate và normalize input theo ngữ cảnh; dùng parameterized queries/ORM an toàn.
- Bảo vệ session/token, cookie, CSRF, CORS và rate limits theo kiến trúc ứng dụng.
- Lưu secret trong secret manager hoặc cơ chế an toàn của môi trường; dùng biến môi trường đúng cách, không commit secret.
- Mã hóa dữ liệu khi truyền; đánh giá mã hóa khi lưu theo độ nhạy và yêu cầu hệ thống.
- Giới hạn quyền service account/IAM theo least privilege.
- Kiểm tra upload: quyền, loại file, kích thước, tên/key, nội dung và vị trí lưu.
- Không đưa PII, token, password hoặc secret vào log, prompt, issue công khai hay tài liệu.
- Xử lý lỗi mà không tiết lộ nội bộ.

## MUST NOT
- Không vô hiệu hóa auth, authorization, TLS, validation hoặc security checks để test pass.
- Không dùng credential thật trong test hoặc sample.
- Không thực hiện pentest, scan xâm nhập hoặc truy cập hệ thống ngoài phạm vi cho phép.

## Khi phát hiện rủi ro
Nêu mức độ, đường khai thác ở mức cần thiết, tác động, biện pháp giảm thiểu và kiểm chứng. Không tuyên bố hệ thống “an toàn tuyệt đối”.
