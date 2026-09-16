<!-- Canonical v0.3. Source: archive/v0.3. Supersedes docs v1.1 / artifact suites v0.1 and v0.2. Implement from this file, not from archive/v0.1 or archive/v0.2. -->

# ProofLayer — Artifact #1

## Product Requirements & Product Constitution v0.3

**Status:** Updated after recruiter feedback

**Purpose:** Define the product before engineering begins.

> **Artifact v0.3 update:** This document incorporates recruiter feedback collected after v0.2. The v0.3 changes below are authoritative and supersede any conflicting v0.2 statement later in the document.
>
> The major new requirement is **Recruiter Triage / Attention Management**: ProofLayer must reduce not only the time required to assess an individual candidate, but also the amount of recruiter attention required across a large candidate pool.

### Product feedback incorporated in v0.3

- **Video is now a required part of the candidate verification experience.** Candidate camera presence is required during the active assessment; answer video/audio is captured for evidence. This reduces, but does not eliminate, external assistance and copied-answer behavior.

- **Plagiarism/originality resistance is a first-class requirement.** ProofLayer uses individualized prompts, adaptive follow-ups, short answer windows, transcript similarity checks, repeated-answer detection, and evidence consistency checks. It does not promise perfect cheat detection.

- **Behavioral evidence is added.** Assessments include a small number of role-appropriate behavioral questions focused on observable behaviors such as ownership, collaboration, handling disagreement, learning from mistakes, and receptiveness to feedback. ProofLayer must not claim to diagnose personality or label someone as “arrogant.”

- **JD skill extraction becomes a core recruiter capability.** Uploading a job description produces a structured, recruiter-reviewable Skill Map similar in spirit to LinkedIn’s job skill understanding.

- **The product now serves the broader interview workflow.** Recruiters, HR managers, hiring managers, technical interviewers, and candidates can use the resulting evidence.

- **Candidate feedback is branded as “Glows and Grows.”** Glows = demonstrated strengths. Grows = areas to improve.

- **Recruiter triage becomes a core V1 capability.** ProofLayer must help recruiters manage large candidate pools by identifying which candidates require attention and why, rather than forcing recruiters to open and fully inspect every candidate report.

- **Triage is attention prioritization, not an automated hiring decision.** ProofLayer may organize the review queue using transparent evidence states and unresolved requirements, but recruiters remain responsible for human hiring decisions.

# 1. Product Definition

ProofLayer is an AI-powered pre-interview verification and recruiter attention-management layer that sits between resume/JD screening and the human interview.

It:

1. extracts key skills from a job description,
2. maps those requirements against candidate resume claims,
3. runs a short video-assisted adaptive verification covering technical and selected behavioral competencies,
4. evaluates the resulting evidence,
5. organizes candidates into transparent recruiter review queues, and
6. provides detailed evidence for human interview decisions.

Candidates receive **Glows and Grows** feedback.

The product therefore addresses two separate problems:

**Candidate-level problem:**  
“Can this candidate actually demonstrate what their resume claims?”

**Recruiter-scale problem:**  
“Which candidates and evidence require my attention when I have hundreds of applications?”

# 2. Core Problem

Recruiters receive large volumes of ATS-optimized resumes and need evidence that candidates can actually demonstrate the skills they claim.

At the same time, recruiter workload does not disappear simply because each candidate has an evidence report. If a recruiter receives hundreds of completed applications, opening and reviewing hundreds of individual reports can still create substantial burden.

Candidates, meanwhile, are often asked to complete long assessments that create friction and frequently return little useful feedback.

ProofLayer therefore needs to reduce both:

**Assessment effort per candidate**  
and  
**Human review effort across the candidate pool.**

# 3. Product Thesis

> A short, personalized, video-assisted and adaptive verification can produce more useful evidence per candidate minute than resume screening alone or a generic long-form test.

> When that evidence is aggregated into transparent attention queues, recruiters can focus human review on candidates and issues that actually require attention rather than manually inspecting every candidate to the same depth.

# 4. Product Promise

### Recruiter

**See evidence, not just resumes.**

And at scale:

**Spend attention where evidence requires it.**

### Candidate

**Show us what you know — and leave with useful feedback.**

### Candidate feedback brand

**Glows and Grows:** Glows are demonstrated strengths; Grows are areas to improve.

# 5. Users

- Recruiters
- HR managers
- Hiring managers
- Technical interviewers
- Candidates

The V1 product uses a common evidence model rather than building five separate product experiences.

Recruiters own the primary workflow.

Hiring managers and technical interviewers can consume shared evidence.

HR managers can access the resulting report where authorized.

# 6. Hiring Workflow Position

```text
Applications
     ↓
ATS / Initial Recruiter Screening
     ↓
ProofLayer
     │
     ├── JD Skill Map
     ├── Resume Claim Map
     ├── Candidate Verification
     │     ├── Technical Evidence
     │     └── Behavioral Evidence
     ├── Evidence Evaluation
     ├── Originality Signals
     └── Recruiter Triage
              ↓
       Candidate Review Queue
              ↓
       Human Recruiter Review
              ↓
       Human Interview
              ↓
       Hiring Decision
```

The critical addition is that ProofLayer produces both:

**candidate-level evidence**  
and  
**job-level attention management.**

# 7. Core V1 Workflow

### Job setup

1. Recruiter uploads a job description.
2. AI extracts and organizes key skills, requirements, competency areas, and expected role level.
3. ProofLayer generates a recruiter-reviewable **Skill Map**.
4. Recruiter reviews, edits, removes, adds, or reprioritizes skills before verification begins.

### Candidate verification

5. Recruiter uploads or attaches candidate resumes.
6. AI extracts candidate claims and maps them to JD skills.
7. Verification Planner selects technical and behavioral verification targets.
8. Candidate receives a short verification invitation.
9. Candidate provides consent and completes device setup.
10. Candidate completes a short video-assisted adaptive verification.
11. Video/audio is captured with explicit consent and controlled retention.
12. Answers are transcribed and evaluated for evidence.
13. Originality and session-integrity signals are generated without claiming perfect cheat detection.

### Evidence and triage

14. ProofLayer aggregates evidence against the JD Skill Map.
15. ProofLayer identifies demonstrated, partial, limited, unverified, and unassessed areas.
16. ProofLayer evaluates evidence confidence separately from demonstrated competency.
17. ProofLayer generates a **Candidate Review State**.
18. ProofLayer places the candidate into the appropriate **Recruiter Review Queue**.
19. Recruiter can open the underlying evidence to understand why the candidate requires attention.

### Completion

20. Recruiter reviews candidates through the queue rather than opening every candidate with equal depth.
21. Recruiter or hiring team makes the human interview decision.
22. Candidate receives **Glows and Grows** feedback.
23. Interviewers can use the evidence and unresolved areas to focus the live interview.

# 8. Recruiter Triage / Attention Management

Recruiter triage is a core V1 capability.

The goal is not to decide who gets hired.

The goal is to answer:

> **“Where should the recruiter spend human attention next?”**

For a large candidate pool, ProofLayer should transform:

```text
800 applications
        ↓
Candidate evidence
        ↓
Transparent triage
        ↓
Manageable review queues
        ↓
Focused human review
```

The recruiter should not need to open every full report simply to determine whether deeper inspection is necessary.

## Candidate Review States

ProofLayer may use transparent states such as:

### `NEEDS_REVIEW`

Evidence contains unresolved questions that require recruiter attention.

Examples:

- mixed evidence across important skills,
- resume claim stronger than demonstrated evidence,
- critical skill only partially demonstrated,
- meaningful evidence-confidence limitation,
- important originality/session-integrity signal requiring context review,
- conflicting evidence across answers.

### `READY_FOR_INTERVIEW_REVIEW`

The candidate has meaningful evidence across the important requirements and the report is sufficiently complete for a recruiter to review for interview progression.

This state is **not an automatic hiring recommendation**.

### `INSUFFICIENT_EVIDENCE`

Important requirements were not adequately verified.

This may occur because:

- the candidate did not demonstrate critical skills,
- the candidate skipped relevant verification,
- evidence was too limited to support a conclusion,
- verification could not adequately assess a critical requirement.

**Insufficient evidence must not automatically be interpreted as lack of ability.**

### `INCOMPLETE`

The candidate did not complete the verification.

### `NOT_YET_ASSESSED`

The candidate has a resume/claim record but has not yet completed verification.

## Triage principles

Triage should be based on transparent evidence states such as:

- JD requirement importance,
- evidence coverage,
- competency evidence,
- unresolved critical requirements,
- confidence,
- completion state,
- originality signals,
- session-integrity signals,
- unanswered or unassessed requirements.

Triage must **not** become a hidden universal candidate score.

ProofLayer should explain:

**why a candidate is in a queue**, not merely place the candidate into an unexplained numerical ranking.

# 9. Recruiter Attention Model

The product should distinguish between:

### Candidate assessment

> “What evidence do we have about this candidate?”

and:

### Recruiter attention management

> “Which candidate or unresolved issue requires human attention next?”

This distinction is fundamental.

ProofLayer reduces recruiter burden by allowing the recruiter to operate at two levels:

**Pool level**

```text
Candidate Review Queue
        ↓
Which candidates need attention?
```

**Candidate level**

```text
Candidate Report
        ↓
What evidence supports that state?
```

The recruiter should be able to move from pool-level triage to underlying evidence without losing context.

# 10. Candidate Time Budget

Target: **5–10 minutes**

The product optimizes for:

**maximum useful evidence per candidate minute**

and

**minimum unnecessary recruiter review effort.**

The system should not increase candidate assessment length simply to generate more data.

# 11. Assessment Composition

A typical session contains approximately **6–8 total question turns**:

- 4–6 technical verification prompts
- 1–2 behavioral prompts
- adaptive follow-ups as needed

Behavioral questions count toward the same question-turn budget.

Video presence is required during the active assessment.

Answers are primarily spoken/video responses, with limited text clarification where appropriate.

The active assessment clock begins when the first assessment question is presented.

# 12. Technical Verification

Technical questions are derived from:

- JD Skill Map
- candidate resume claims
- role level
- evidence collected so far
- previously verified competencies
- unresolved requirements

Question progression can move from:

```text
Fundamentals
    ↓
Explanation
    ↓
Application
    ↓
Scenario
    ↓
Diagnosis
    ↓
Trade-off / deeper follow-up
```

ProofLayer should prefer the smallest number of questions that produces meaningful evidence.

# 13. Behavioral Verification

Behavioral questions focus on observable professional behavior:

- ownership
- accountability
- collaboration
- disagreement/conflict handling
- learning from mistakes
- feedback receptiveness
- responsible decision-making

ProofLayer should collect examples and reported behaviors.

It must not diagnose personality or infer traits that are not directly supported by the candidate's response.

ProofLayer must not label a candidate as:

- arrogant,
- dishonest,
- emotionally unstable,
- culturally unsuitable,
- or any similar personality judgment.

# 14. Video & Originality Requirement

Video is a V1 requirement because recruiter feedback indicates that visible candidate presence increases trust in the verification process.

ProofLayer reduces unsupported or copied-answer behavior through:

- candidate-specific prompts,
- resume/JD-grounded questions,
- adaptive follow-ups,
- short response windows,
- spoken answers/video evidence,
- transcript similarity checks,
- repeated-answer detection,
- cross-answer consistency checks.

These are **mitigation and review signals**, not proof of cheating.

ProofLayer must never claim perfect cheat detection.

# 15. AI JD Skill Extraction

Job-description upload must automatically produce a structured Skill Map containing at minimum:

- skill name,
- required/preferred,
- importance,
- expected role level,
- inferred competency areas,
- suggested verification priority.

Where practical, the Skill Map should also preserve the source JD excerpt supporting the extracted requirement.

The recruiter can review and edit the Skill Map before launching candidate verification.

# 16. Evidence Model

ProofLayer evaluates:

1. Knowledge
2. Explanation
3. Application
4. Reasoning
5. Diagnosis
6. Trade-off understanding
7. Behavioral evidence
8. Evidence confidence

Confidence is separate from competency.

A candidate may have:

- strong demonstrated evidence with high confidence,
- strong demonstrated evidence with limited confidence,
- partial evidence with high confidence,
- or insufficient evidence where no defensible conclusion can be made.

**Not assessed is not equivalent to failed.**

# 17. Recruiter Output

At the **job level**, the recruiter receives:

- Candidate Review Queue
- candidate review state
- unresolved requirements
- verification completion state
- evidence coverage
- relevant attention signals
- access to underlying candidate reports

At the **candidate level**, the recruiter receives:

- JD Skill Map
- candidate claim map
- verified strengths
- verification gaps
- skill-by-skill evidence
- confidence
- technical evidence
- behavioral evidence
- video/transcript evidence where permitted
- originality signals
- session-integrity signals
- interview focus recommendations

The recruiter should understand the candidate's overall evidence state quickly and be able to reach the underlying candidate-submitted answer/transcript with minimal navigation.

# 18. Candidate Output — Glows and Grows

### Glows

What the candidate demonstrated well.

Examples may include:

- strong explanation of a core concept,
- effective application of a technology,
- clear troubleshooting reasoning,
- strong ownership example.

### Grows

What the candidate should strengthen next.

Examples may include:

- deeper understanding of a fundamental concept,
- clearer reasoning around trade-offs,
- stronger troubleshooting methodology,
- more concrete examples in behavioral responses.

Feedback should be:

- specific,
- evidence-based,
- learning-oriented,
- respectful,
- useful after the assessment.

# 19. Human-in-the-Loop

ProofLayer supports hiring decisions; it does not autonomously decide who should be hired or rejected.

Recruiters and interviewers remain responsible for interpreting evidence in context.

Triage does **not** change this principle.

Triage determines:

> **where human attention should be spent**

not:

> **what the final hiring decision should be.**

Recruiters must be able to inspect the evidence supporting a candidate's review state.

# 20. Explicit Non-Goals for V1

- AI lie detection
- personality diagnosis
- automated “arrogance” scoring
- invasive biometric analysis
- facial emotion scoring
- eye/gaze-based candidate evaluation
- appearance-based evaluation
- accent-based evaluation
- guaranteed cheat prevention
- full ATS replacement
- long coding assessments
- opaque universal candidate scoring
- autonomous candidate rejection
- autonomous candidate hiring

# 21. Zero-Cost Prototype Constraint

The first working prototype must be buildable with **$0 paid infrastructure**.

Local/open-source components are preferred.

Video storage, transcription, AI providers, and file storage must use abstractions that allow later migration to production services.

The prototype should prioritize demonstrating:

- JD Skill Map,
- candidate verification,
- evidence generation,
- recruiter triage,
- candidate report,
- Glows and Grows.

# 22. North-Star Metric

## Verified Signal per Candidate Minute

The product should maximize the amount of useful, inspectable evidence produced for each minute of candidate effort.

A complementary product metric should be:

## Recruiter Attention Saved

This represents the reduction in unnecessary recruiter review effort created by triage and evidence-first workflows.

The metric should be measured through workflow efficiency rather than by assuming that an automated hiring decision is inherently better.

# 23. Product Constitution

1. **Maximize evidence per candidate minute.**

2. **Keep the active candidate assessment under 10 minutes.**

3. **Verify the skills that matter to the role.**

4. **Use video to strengthen evidence, not to surveil personality.**

5. **Use adaptive follow-ups rather than excessive question volume.**

6. **Evaluate technical understanding and observable professional behavior, not protected or irrelevant traits.**

7. **Never call a candidate a liar.**

8. **Never promise perfect cheat detection.**

9. **Evidence must be inspectable.**

10. **Confidence must be separate from competency.**

11. **Not assessed must not be treated as failed.**

12. **Candidate feedback must be useful and branded Glows and Grows.**

13. **JD Skill Map must be recruiter-reviewable.**

14. **Recruiter attention should be prioritized through transparent triage.**

15. **Triage must organize human attention, not replace human hiring judgment.**

16. **Do not use an unexplained universal candidate score as the basis for recruiter decisions.**

17. **Every important recruiter-facing signal should be traceable to underlying evidence or an explicit system state.**

18. **Serve the broader interview workflow, not only recruiters.**

19. **Keep AI responsibilities structured and testable.**

20. **Build the core product before adding peripheral features.**

# 24. V1 Definition of Done

ProofLayer v1 is product-complete when a recruiter can:

1. upload a JD,
2. review and edit the AI-generated Skill Map,
3. attach or upload candidate resumes,
4. launch short video-assisted adaptive verification,
5. collect technical and behavioral evidence,
6. generate originality and session-integrity signals,
7. aggregate evidence against the JD requirements,
8. receive a transparent **Candidate Review State** for each completed candidate,
9. view a **Recruiter Candidate Review Queue** that identifies candidates requiring human attention,
10. open the underlying candidate evidence from the queue,
11. use the evidence to prepare the human interview,
12. make the final human decision.

At the same time, the candidate must receive **Glows and Grows** feedback.

The core product value is therefore:

```text
Resume
  ↓
Claims
  ↓
Verification
  ↓
Evidence
  ↓
Triage
  ↓
Focused Recruiter Attention
  ↓
Human Interview
  ↓
Human Hiring Decision
```

ProofLayer succeeds when it does **both**:

**“Can this candidate demonstrate what they claim?”**

and

**“Which candidates actually require my attention?”**