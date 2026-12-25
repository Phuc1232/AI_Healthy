# AI Orchestrator (`ai-orchestrator/`)

Lớp điều phối AI (Python, AWS Lambda + API Gateway) phục vụ **AI Healthy**:
- `/scan`: Đọc ảnh từ S3 (`temp/`) và gọi `Gemini 2.0 Flash` nhận diện món ăn (trả JSON có cấu trúc).
- `/coach`: Gọi ưu tiên EC2 Ollama/vLLM `Llama-3.1-8B-Instruct` (timeout 5s) và fallback tự động sang `Gemini 2.0 Flash`.
- `evals/`: Đánh giá chất lượng AI Coach theo 7 tiêu chí G-Eval ([../docs/test-plan.md](../docs/test-plan.md)).
- **Rule cục bộ:** [./AGENTS.md](./AGENTS.md).
