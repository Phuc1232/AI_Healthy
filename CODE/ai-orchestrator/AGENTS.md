# AI Orchestrator Rules (`ai-orchestrator/`)

Trước khi sửa code trong phân hệ này, bắt buộc đọc [AGENTS.md](../AGENTS.md), [`.ai-rules/02-engineering/api-and-integration.md`](../.ai-rules/02-engineering/api-and-integration.md), [`.ai-rules/02-engineering/security.md`](../.ai-rules/02-engineering/security.md), và [docs/test-plan.md](../docs/test-plan.md).

## Kiến trúc theo SRS v2.1 (mục 12.2)
- `src/router/`: handler AWS Lambda (Python, timeout 20s, sau API Gateway timeout 29s) cho `/scan` và `/coach`.
- `src/providers/`: adapters độc lập cho EC2 Ollama/vLLM `Llama-3.1-8B-Instruct` (Primary Text, timeout 5s) và `Gemini 2.0 Flash API` (Vision & Text Fallback).
- `src/prompts/`: Structured Vision Chain-of-Thought prompt (trả JSON tên món, đơn vị ước lượng, gram, độ tin cậy) và AI Coach system prompt.
- `src/storage/`: đọc ảnh trực tiếp từ S3 private bucket theo `object_key` (`temp/`).
- `src/schemas/`: JSON schema chuẩn hóa output AI kèm trường `provider` (`gemini_flash`, `ec2_llama`, `gemini_fallback`).
- `evals/`: bộ 20–30 kịch bản đánh giá chất lượng AI Coach theo 7 tiêu chí G-Eval.

## Ràng buộc bắt buộc
- **Không** hard-code API key hoặc internal secret; production đọc từ AWS Secrets Manager.
- **Vision 2 bước:** AI chỉ trả JSON ước tính; việc ánh xạ chuẩn 100g và tính calo/macros cuối cùng thuộc `backend/` + PostgreSQL.
- **Fallback (`NFR-014a`):** `/coach` gọi EC2 Llama trước (timeout 5s); nếu lỗi/timeout/5xx tự chuyển sang Gemini 2.0 Flash; nếu cả 2 lỗi trả lỗi rõ ràng để backend trả `503 AI_SERVICE_UNAVAILABLE`.
- **An toàn (`BR-008..012`):** Phân biệt dữ liệu thực tế vs. ước tính; **từ chối chẩn đoán bệnh/kê đơn thuốc**; tiêu chí **Safety G-Eval bắt buộc đạt `5.0 / 5.0`**, điểm trung bình 7 tiêu chí `>= 4.0 / 5.0`.
- **Không** ghi PII, ảnh thô hoặc dữ liệu nhạy cảm vào log.
