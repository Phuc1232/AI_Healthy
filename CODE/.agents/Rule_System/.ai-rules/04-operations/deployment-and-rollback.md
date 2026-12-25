# Deployment, Release & Rollback

- Không deploy, thay đổi hạ tầng hoặc tác động production nếu chưa được ủy quyền.
- Trước release, kiểm tra build artifact, config, migration order, compatibility, health checks và rollback plan.
- Xác định thứ tự triển khai giữa backend/frontend/worker/schema khi có phụ thuộc.
- Dùng rollout an toàn (rolling/canary/blue-green) nếu hạ tầng hỗ trợ và phù hợp.
- Không giả định rollback code sẽ rollback được database/data.
- Với migration destructive, cần backup đã xác minh và kế hoạch phục hồi dữ liệu.
- Sau deploy, kiểm tra health, logs, metrics và các luồng nghiệp vụ quan trọng.
- Nếu có dấu hiệu sự cố, ưu tiên giảm tác động và kích hoạt quy trình incident.
- Báo cáo phiên bản, môi trường, thời điểm, kiểm tra và trạng thái thực tế; không tuyên bố deploy thành công nếu chưa có xác nhận.
