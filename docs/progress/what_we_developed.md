# What we developed so far

**Date:** 16 September 2026  
**Spec:** ProofLayer **v0.3** (canonical in [docs/README.md](docs/README.md))  
**Shape:** local mock vertical slice — not a production product

This is a snapshot of implemented software **on `feature/java-backend-engineer`**. Product rules live in [CONSTITUTION.md](../CONSTITUTION.md). How to run the stack lives in [README.md](../README.md). Git rules: [BRANCHING.md](BRANCHING.md).

## What the slice does

A recruiter can create a job, generate and edit a JD Skill Map, invite a candidate with a mock resume, and send them through a typed stand-in for the video session. On complete, the backend persists evidence, skill assessments, Glows/Grows, a recruiter report, and a **deterministic triage state**. The recruiter sees a **queue first**, then drills into the evidence report. Humans record Interview / Review / Do Not Advance. Nothing auto-hires or auto-rejects.

```text
Job + Skill Map → invite → mock session → evidence
  → skill assessments → triage (review queue) → report → human decision
```

Intelligence defaults to **fixture JSON** (`ai/fixtures/`, `FakeAiProvider`). `ANALYZE_JOB` can use **Ollama** when `AI_PROVIDER=ollama`. There is no video or speech-to-text.

## Stack

| Layer | Choice |
|---|---|
| API | Java 21, Spring Boot 3.4, `/api/v1` |
| Data | PostgreSQL 16 (Compose), Flyway, JPA `ddl-auto=validate` |
| UI | Next.js 15, React 19, port 3000, proxies `/api/*` → `:8081` |
| AI | `AiProvider` → `FakeAiProvider` (default) or `OllamaAiProvider` (`ANALYZE_JOB`) |
| Access | Prototype headers `X-ProofLayer-Actor`, `X-ProofLayer-Session-Id` |

Flyway versions in repo: **V1** domain, **V2** evidence/report/decisions, **V3** feedback timestamps, **V4** triage tables, **V5** `ai_runs`.

## Product modules we actually coded

### Recruiter setup

- Create/list jobs
- Analyze JD → Skill Map (`FakeAiProvider` fixtures, or validated Ollama JSON mapped to the same Skill Map)
- Patch skill-map priority
- Add candidate, attach mock resume, create verification, invite

### Candidate session (typed mock)

- Consent, start, current question, answer, skip, complete
- Session mode `VIDEO_EVIDENCE_LIMITED` (flagged mock — no camera)
- Hidden from recruiter triage until evidence exists

### Completion pipeline

- Evidence rows from fixtures, linked to question/answer
- Skill assessments (verified / partial / insufficient / not assessed)
- **Not assessed is not failed**
- Candidate Glows/Grows
- Recruiter report (overall evidence, strengths, gaps, skill matrix, interview focus)
- Human decision API (`INTERVIEW`, `REVIEW`, `DO_NOT_ADVANCE`)

### Recruiter triage (v0.3 Phase 8A)

Rules run on **persisted** assessments and evidence, not on a live model.

| State | Typical meaning |
|---|---|
| `NOT_YET_ASSESSED` | Created/consented; no session evidence yet |
| `INCOMPLETE` | Started, not completed |
| `INSUFFICIENT_EVIDENCE` | Important skills unassessed/skipped |
| `NEEDS_REVIEW` | Unresolved important skill; reasons cite evidence ids |
| `READY_FOR_INTERVIEW_REVIEW` | Important skills have coverage — still not a hire |

APIs:

- `GET /api/v1/jobs/{jobId}/review-queue`
- `GET /api/v1/verifications/{verificationId}/triage`

Candidates cannot read queue, triage, report, skill map, or decisions.

## UI routes

| Route | Role |
|---|---|
| `/` | Entry |
| `/recruiter` | Job list / create demo job |
| `/recruiter/jobs/{jobId}` | Queue-first job page, skill map, invite |
| `/recruiter/verifications/{id}` | Triage + report drill-down (report after complete) |
| `/verify/{sessionId}` | Candidate mock session |

If the recruiter opens the report before the session completes, triage still loads and the report explains it is not ready yet (HTTP 409 from the report API).

## Tests

Backend `AI_PROVIDER=mock ./mvnw test` (needs Compose Postgres): **140** tests last green run, including `VerticalSliceApiTest` (recruiter → candidate → complete → report → triage → human decision). The `@Tag("ollama")` smoke test is excluded from Surefire and is not required for CI.

Unit coverage includes jobs, skill map, sessions, completion, reports, interceptor, triage rules, and triage service. JaCoCo reports on `test`; there is no coverage gate.

## What we deliberately did not build

- Ollama operations other than `ANALYZE_JOB` (resume, questions, evaluation, reports stay on mock)
- Auth, real resume upload, video capture, STT
- Originality / session-integrity signals as live features
- ATS, billing, multi-tenant SaaS, production deploy
- Auto-hire, auto-reject, opaque scores, leaderboards

Triage still reads persisted assessments and evidence. The model never owns the queue.
