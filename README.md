# ProofLayer — Java Backend Engineer

**Branch:** `feature/java-backend-engineer`  
This feature branch is the runnable mock slice for the **Java Backend Engineer** job role. Product overview and Git rules live on `main` (`docs/BRANCHING.md`). Merge here → `develop` only after thorough testing.

Pre-interview skill verification. This repository currently contains a **local vertical slice**: PostgreSQL, Flyway/JPA, recruiter and candidate APIs, and a simple Next.js workflow UI. Job analysis (`ANALYZE_JOB`) can use fixtures or a local Ollama model. There is no video or STT.

Product specifications: [docs/README.md](docs/README.md)  
What is implemented on this branch: [docs/progress/what_we_developed.md](docs/progress/what_we_developed.md)  
Product constitution: [CONSTITUTION.md](CONSTITUTION.md)  
Branching model: [docs/BRANCHING.md](docs/BRANCHING.md)

Product specification is **v0.3** (recruiter triage / attention management). Historical drafts: `archive/v0.1`, `archive/v0.2`, `archive/v0.3`. Do not implement from v0.1 or v0.2. Deterministic triage is already in this slice. Task 5 adds `OllamaAiProvider` for JD skill-map analysis only.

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

Spring Boot does not load `.env` automatically. Export the AI variables in the shell that starts the backend, or source them yourself:

```bash
export AI_PROVIDER=mock
export AI_MODEL=llama3.2
export OLLAMA_BASE_URL=http://localhost:11434
```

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

## Local Ollama (ANALYZE_JOB only)

Default `AI_PROVIDER=mock` uses `FakeAiProvider` and the JSON fixtures under `ai/fixtures/`. Tests and CI must stay on mock.

To analyze a job description with a real local model:

1. Install [Ollama](https://ollama.com) and start it (`ollama serve` if it is not already running).
2. Pull the configured model (default `llama3.2`):

```bash
ollama pull llama3.2
```

3. Start PostgreSQL, then start the backend with Ollama selected:

```bash
docker compose up -d postgres
cd backend
export AI_PROVIDER=ollama
export AI_MODEL=llama3.2
export OLLAMA_BASE_URL=http://localhost:11434
./mvnw spring-boot:run
```

4. In the recruiter UI, open a job and use **Generate skill map**. Review and edit the draft. Verification, questions, reports, and triage still use fixture intelligence unless you switch back to mock.

If Ollama is selected and unreachable, the API fails with `AI_PROVIDER_UNAVAILABLE` (HTTP 503) and a recruiter-safe message. There is **no silent fallback** to fixtures.

Ollama currently implements **`ANALYZE_JOB` only**. Resume analysis, question generation, evaluation, and reports are still fixture-backed via `AI_PROVIDER=mock`.

Optional live smoke (not part of CI):

```bash
cd backend
RUN_OLLAMA_SMOKE=true ./mvnw test -Dgroups=ollama -DexcludedGroups=
```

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
AI_PROVIDER=mock ./mvnw test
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

Authentication, real file upload, video capture, STT, originality/session-integrity signals, ATS, billing, production deployment, cloud AI providers, and Ollama operations other than `ANALYZE_JOB`.

The LLM never owns review-queue or triage state. Invalid model output is rejected and is not persisted as a Skill Map.
