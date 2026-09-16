# ProofLayer — Artifact Suite v0.3 Change Log

## Why v0.3 exists

This revision incorporates the new recruiter feedback that **candidate-level verification alone does not sufficiently reduce recruiter workload at scale**. If a recruiter still has to open and review hundreds of candidate reports individually, much of the original burden remains.

The v0.3 revision therefore adds **Recruiter Triage / Attention Management** as a core V1 capability across the five-artifact product design.

## Product changes

1. **Recruiter Triage is now a core V1 capability.** ProofLayer must help recruiters manage large candidate pools by identifying **which candidates require human attention and why**, rather than requiring recruiters to inspect every completed candidate report equally.

2. **A Candidate Review Queue is now part of the V1 recruiter workflow.** Completed candidates are organized into transparent review states such as:
   - `NEEDS_REVIEW`
   - `READY_FOR_INTERVIEW_REVIEW`
   - `INSUFFICIENT_EVIDENCE`
   - `INCOMPLETE`
   - `NOT_YET_ASSESSED`

3. **Triage is explicitly separated from the hiring decision.** ProofLayer may prioritize recruiter attention and surface unresolved evidence, but it must not autonomously hire, reject, or determine the final candidate disposition.

4. **Attention reasons are now required.** When a candidate is surfaced for review, ProofLayer should explain the reason in concise, evidence-linked language, such as an unresolved critical skill, claim/evidence mismatch, insufficient evidence coverage, or relevant assessment signal.

5. **The product now addresses recruiter workload at two levels.**
   - **Candidate level:** understand what the candidate demonstrated and inspect the underlying evidence.
   - **Candidate-pool level:** determine where the recruiter should spend attention next.

6. **Triage must not become an opaque universal candidate score or leaderboard.** The system should prioritize attention using transparent evidence states, requirement importance, evidence coverage, confidence, completion, and relevant review signals.

7. **The Verification Engine now produces triage-ready output.** Evidence aggregation is followed by a structured triage state and attention reason that can feed the Candidate Review Queue.

8. **The technical architecture now includes a dedicated Triage module and persistence model.** V1 architecture includes `TriageAssessment` and `TriageReason`, along with queue APIs and recruiter-facing triage workflows.

9. **Testing now includes recruiter-scale triage behavior.** Synthetic and deterministic tests must verify that evidence states produce valid review states, that attention reasons are traceable, and that unassessed skills are not silently treated as failed.

10. **The candidate experience remains intentionally unchanged in its core design.** Candidates still experience a short, adaptive, video-assisted verification followed by **Glows and Grows** feedback. Recruiter triage happens after the candidate session and remains hidden from the candidate.

11. **The recruiter journey is now queue-first rather than report-first.** The recruiter should first be able to see which candidates need attention and why, then drill into the underlying evidence when necessary.

12. **The build plan now includes triage before final reporting.** The implementation sequence explicitly introduces deterministic recruiter triage and the Candidate Review Queue before advanced AI/reporting workflows are completed.

## Important product boundary

Recruiter triage is an **attention-management mechanism**, not a hiring-decision mechanism.

The intended flow is:

```text
Candidate Verification
        ↓
Evidence
        ↓
Triage State + Attention Reason
        ↓
Candidate Review Queue
        ↓
Human Recruiter Review
        ↓
Human Interview / Hiring Decision
```

The core v0.3 product principle is therefore:

> **ProofLayer should reduce both candidate assessment effort and unnecessary recruiter review effort — while keeping the final hiring judgment human.**
