# Backend Service (`backend/`)

Dịch vụ backend **Kotlin + Spring Boot (Modular Monolith)** cho **AI Healthy**.

- **Package gốc:** `com.aihealthy.backend`
- **Database:** PostgreSQL + Flyway (`src/main/resources/db/migration/` & `seed/`)
- **API Contract:** [../docs/api-contract.md](../docs/api-contract.md)
- **Data Model:** [../docs/data-model.md](../docs/data-model.md)
- **Rule cục bộ:** [./AGENTS.md](./AGENTS.md)

## Các module
`authuser`, `nutrition`, `activity`, `analytics`, `progress`, `aiorchestrator`, `storage`, `shared`.
