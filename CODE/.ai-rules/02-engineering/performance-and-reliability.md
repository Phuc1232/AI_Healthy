# Performance, Reliability & Observability

- Đo trước khi tối ưu; không khẳng định cải thiện nếu không có benchmark hoặc bằng chứng.
- Xác định latency, throughput, resource usage và workload liên quan.
- Kiểm tra query count, N+1, indexing, caching, payload size và network round trips.
- Cache phải có chiến lược invalidation, TTL, consistency và xử lý cache failure.
- Đặt timeout hợp lý cho network/database/background task.
- Retry có giới hạn, exponential backoff và jitter khi phù hợp; tránh retry storm.
- Dùng idempotency cho job/event có thể chạy lặp.
- Log có cấu trúc, correlation/request ID; không log secret hoặc dữ liệu nhạy cảm.
- Dùng metrics/tracing/health checks khi kiến trúc hỗ trợ.
- Xử lý graceful degradation và dependency failure theo yêu cầu nghiệp vụ.
- Không thêm cache/queue/distributed component nếu chưa có bằng chứng cần thiết.
