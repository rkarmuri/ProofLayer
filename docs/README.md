# ProofLayer — Product Specification v0.3

**Status:** Canonical  
**Date:** 16 September 2026  
**Supersedes:** Artifact suites v0.1 and v0.2, and the v1.1 docs set (23 August 2026)

This folder is the only product source of truth for implementation.

v0.3 keeps the video-assisted verification loop and adds **Recruiter Triage / Attention Management**: ProofLayer must help recruiters see which candidates need human attention and why, without opening every report equally. Triage is not a hiring decision.

| File | What it defines |
|---|---|
| [CONSTITUTION.md](CONSTITUTION.md) | Pointer to the non-negotiable product rules. Full text: [CONSTITUTION.md](../CONSTITUTION.md) |
| [01_product_requirements.md](01_product_requirements.md) | What ProofLayer is, who it serves, V1 scope, triage |
| [02_candidate_journey.md](02_candidate_journey.md) | Candidate screens, video session, Glows and Grows |
| [03_recruiter_journey.md](03_recruiter_journey.md) | Queue-first recruiter workflow, Skill Map, evidence report |
| [04_verification_engine.md](04_verification_engine.md) | Claims, questions, evidence, triage output |
| [05_technical_architecture_build_plan.md](05_technical_architecture_build_plan.md) | Stack, data model, APIs, build plan including Phase 8A triage |
| [CHANGELOG_v0.3.md](CHANGELOG_v0.3.md) | Why v0.3 exists |

Historical drafts: `archive/v0.1/`, `archive/v0.2/`, `archive/v0.3/`. Do **not** implement from v0.1 or v0.2. `archive/v0.3` is the frozen source that was promoted here.

## Timeline

- **Goal:** first working model in **3 months**
- **Ceiling:** demo-quality first model in **6 months**
- Local, **$0 paid infrastructure** until the demo is proven
- **Now:** mock E2E + deterministic recruiter triage + optional local Ollama for `ANALYZE_JOB` only.

## Locked decisions (read once)

1. Spoken/video answers are the default. Typed text is clarification or accessibility fallback — never the primary design.
2. Video is **presence + recorded spoken evidence**. It is not a live interviewer, not proctoring, and not biometric personality analysis.
3. Originality checks produce **review signals**, never automatic cheating verdicts. Camera/mic failures are **session-integrity** signals, not cheating findings.
4. The application owns session state, limits, permissions, and **triage state**. AI owns interpretation and generation.
5. One API prefix: `/api/v1/...`
6. V1 users: recruiter (operator) and candidate. Hiring managers and interviewers can read the same report. Separate stakeholder dashboards are later.
7. No automated hire/reject. Triage is attention management only.
8. Recruiter UX is **queue-first**, then evidence drill-down.

## Locked identifiers

Use these names in code and docs. Do not invent parallel synonyms.

| Concept | V1 values |
|---|---|
| Session mode | `VIDEO_STANDARD`, `VIDEO_EVIDENCE_LIMITED` |
| Overall evidence | Strong, Moderate, Limited, Insufficient |
| Skill status | Demonstrated, Partially demonstrated, Limited evidence, Not verified, Not assessed |
| Recruiter decision | Interview, Review, Do Not Advance |
| Candidate feedback | Glows, Grows |
| Triage state | `NEEDS_REVIEW`, `READY_FOR_INTERVIEW_REVIEW`, `INSUFFICIENT_EVIDENCE`, `INCOMPLETE`, `NOT_YET_ASSESSED` |
| Triage reason codes | `CRITICAL_SKILL_UNRESOLVED`, `CLAIM_EVIDENCE_MISMATCH`, `LOW_EVIDENCE_COVERAGE`, `INSUFFICIENT_CONFIDENCE`, `INCOMPLETE_ASSESSMENT`, `ORIGINALITY_SIGNAL`, `SESSION_INTEGRITY_SIGNAL`, `CONFLICTING_EVIDENCE` |
