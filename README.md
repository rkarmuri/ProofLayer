# ProofLayer

Pre-interview skill verification. Recruiters define the skills that matter for a job; candidates produce inspectable evidence in a short session; humans decide whether to interview. The product does **not** auto-hire or auto-reject.

Canonical specification is **v0.3** (recruiter triage / attention management): [docs/README.md](docs/README.md).  
Non-negotiable rules: [CONSTITUTION.md](CONSTITUTION.md).  
How we use Git: [docs/BRANCHING.md](docs/BRANCHING.md).

Historical drafts: `archive/v0.1`, `archive/v0.2`, `archive/v0.3`. Do not implement from v0.1 or v0.2.

## What the product is

ProofLayer sits **before** a live interview. A recruiter reviews a JD Skill Map, invites a candidate, and later sees a **review queue** (who needs attention and why) plus an evidence report. Candidate feedback is Glows and Grows, never a hiring decision.

V1 users are recruiter and candidate. Video is the intended answer mode (presence + spoken evidence). This repository’s working software for a given role lives on a **feature branch**, not on `main`.

## Branches

| Branch | What you will find |
|---|---|
| `main` | This overview, constitution, specs, Compose Postgres, and setup notes |
| `develop` | Same as `main` until a tested role is merged |
| `feature/<job-role>` | Runnable mock slice for that role |

**In progress:** [feature/java-backend-engineer](https://github.com/rkarmuri/ProofLayer/tree/feature/java-backend-engineer) — Java Backend Engineer mock vertical slice (typed stand-in for video, fixture AI, deterministic triage).

Checkout that branch to run the app:

```bash
git checkout feature/java-backend-engineer
```

Then follow that branch’s README for backend, frontend, and tests.

## Stack (when a role branch is checked out)

| Layer | Choice |
|---|---|
| API | Java 21, Spring Boot, `/api/v1` |
| Data | PostgreSQL 16 (Docker Compose), Flyway |
| UI | Next.js on port 3000 (proxies to backend `8081`) |
| AI | Swappable `AiProvider`; fixtures first, Ollama later |

Local ports: PostgreSQL `5432`, backend `8081`, frontend `3000`. Copy `.env.example` to `.env` and do not commit secrets.

```bash
cp .env.example .env
docker compose up -d postgres
```

## Intentionally later

Authentication, real file upload, live LLM/Ollama, video capture, STT, originality/session-integrity as live features, ATS, billing, and production deployment.
