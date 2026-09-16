# ProofLayer — Java Backend Engineer

**Branch:** `feature/java-backend-engineer`  
This feature branch is the runnable mock slice for the **Java Backend Engineer** job role. Product overview and Git rules live on `main` (`docs/BRANCHING.md`). Merge here → `develop` only after thorough testing.

Pre-interview skill verification. This repository currently contains a **local mock vertical slice**: PostgreSQL, Flyway/JPA, recruiter and candidate APIs, and a simple Next.js workflow UI. Intelligence is fixture-based. There is no live model, video, or STT.

Product specifications: [docs/README.md](docs/README.md)  
What is implemented on this branch: [docs/what_we_developed.md](docs/what_we_developed.md)  
Product constitution: [CONSTITUTION.md](CONSTITUTION.md)  
Branching model: [docs/BRANCHING.md](docs/BRANCHING.md)

Product specification is **v0.3** (recruiter triage / attention management). Historical drafts: `archive/v0.1`, `archive/v0.2`, `archive/v0.3`. Do not implement from v0.1 or v0.2. Real LLM/Ollama is scheduled after deterministic triage, not before.

## Prerequisites

| Tool | Version |
|---|---|
| Java | 21 |
| Maven | 3.9+ (or the included Maven Wrapper) |
| Node.js | 20+ |
| npm | 10+ (comes with Node) |
| Docker | with Compose v2 |

## Configuration

Copy `.env.example` and adjust if needed:

```bash
cp .env.example .env
```

Default local ports:

- PostgreSQL: `5432`
- Backend: `8081` (8080 is often taken by other local tools)
- Frontend: `3000`

Do not commit `.env` files that contain real secrets.

## Start PostgreSQL

From the repository root:

```bash
docker compose up -d postgres
```

Wait until the container is healthy:

```bash
docker compose ps
```

## Start the backend

```bash
cd backend
export JAVA_HOME="$(/usr/libexec/java_home 2>/dev/null)"
# This project requires Java 21. Example:
# export JAVA_HOME="/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home"

./mvnw spring-boot:run
```

If the Maven Wrapper is not executable yet:

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

Health check:

```bash
curl http://localhost:8081/api/v1/health
```

Expected:

```json
{"status":"UP"}
```

## Start the frontend

```bash
cd frontend
npm install
npm run dev
```

Working mock UI:

- [http://localhost:3000/recruiter](http://localhost:3000/recruiter)
- Candidate session: `/verify/{sessionId}` (opened from the recruiter job page after invite)

The Next.js dev server proxies `/api/*` to `http://localhost:8081`. Keep the backend running.

## Database and migrations

PostgreSQL is the only database. Schema is owned by **Flyway**, not Hibernate.

- Migrations live in `backend/src/main/resources/db/migration/`
- Hibernate is set to `spring.jpa.hibernate.ddl-auto=validate`
- A broken or missing migration fails application startup

Apply migrations by starting the backend (or running tests). Do not use Hibernate `update`/`create`.

```bash
docker compose up -d postgres
cd backend
./mvnw spring-boot:run
```

Flyway runs against the datasource in `.env` / `application.yml` on startup.

## Tests and builds

Backend tests require PostgreSQL from Compose (`docker compose up -d postgres`). They run Flyway and JPA `validate`:

```bash
cd backend
./mvnw test
```

JaCoCo writes line (C0) and branch (C1) reports during `test`. There is no repository-wide coverage gate.

```bash
cd backend
./mvnw test
open target/site/jacoco/index.html
```

XML: `backend/target/site/jacoco/jacoco.xml`. Service tests mock repositories and the fake AI provider. Existing PostgreSQL/Flyway integration tests still run and must stay green.

Frontend:

```bash
cd frontend
npm run build
```

## Repository layout

```text
prooflayer/
├── README.md
├── CONSTITUTION.md
├── docker-compose.yml
├── .env.example
├── docs/
├── backend/
├── frontend/
├── ai/
└── scripts/
```

## Intentionally not implemented yet

Authentication, real file upload, **Ollama or hosted LLMs (Task 5 — after deterministic triage)**, video capture, STT, originality/session-integrity signals, ATS, billing, and production deployment.

Build sequence for intelligence: mock fixtures → Phase 8A triage (this slice) → Task 5 `AiProvider` swap to Ollama. The LLM never owns review-queue state.
