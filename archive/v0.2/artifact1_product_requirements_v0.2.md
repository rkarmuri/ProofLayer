# ProofLayer — Artifact #1
## Product Requirements & Product Constitution v0.2

**Status:** Updated after recruiter feedback
**Purpose:** Define the product before engineering begins.

> **Artifact v0.2 update:** This document incorporates recruiter feedback collected after v0.1. The v0.2 changes below are authoritative and supersede any conflicting v0.1 statement later in the document.

### Product feedback incorporated in v0.2
- **Video is now a required part of the candidate verification experience.** Candidate camera presence is required during the active assessment; answer video/audio is captured for evidence. This reduces (but does not eliminate) external assistance and copied-answer behavior.
- **Plagiarism/originality resistance is a first-class requirement.** ProofLayer uses individualized prompts, adaptive follow-ups, short answer windows, transcript similarity checks, repeated-answer detection, and evidence consistency checks. It does not promise perfect cheat detection.
- **Behavioral evidence is added.** Assessments include a small number of role-appropriate behavioral questions focused on observable behaviors such as ownership, collaboration, handling disagreement, learning from mistakes, and receptiveness to feedback. ProofLayer must not claim to diagnose personality or label someone as “arrogant.”
- **JD skill extraction becomes a core recruiter capability.** Uploading a job description produces a structured, recruiter-reviewable skill map similar in spirit to LinkedIn’s job skill understanding.
- **The product now serves the full interview workflow:** recruiters, HR managers, hiring managers, technical interviewers, and candidates.
- **Candidate feedback is branded as “Glows and Grows.”** Glows = demonstrated strengths. Grows = areas to improve.

# 1. Product Definition

ProofLayer is an AI-powered interview verification layer that sits between resume/JD screening and the human interview. It extracts key skills from a job description, maps those requirements against the candidate’s resume, and runs a short video-assisted adaptive verification covering technical and selected behavioral competencies.

It produces evidence for recruiters, HR managers, hiring managers and interviewers, while giving candidates **Glows and Grows** feedback.

# 2. Core Problem

Recruiters receive large volumes of ATS-optimized resumes and need evidence that candidates can actually demonstrate the skills they claim. Candidates, meanwhile, are asked to complete long assessments that create friction and often return little useful feedback.

# 3. Product Thesis

> A short, personalized, video-assisted and adaptive verification can produce more useful evidence per candidate minute than resume screening alone or a generic long-form test.

# 4. Product Promise

### Recruiter
**See evidence, not just resumes.**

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

# 6. Hiring Workflow Position

```text
Application
   ↓
ATS / recruiter screen
   ↓
ProofLayer
   ├── JD Skill Map
   ├── Resume Claim Map
   ├── Video-assisted verification
   ├── Technical evidence
   └── Behavioral evidence
   ↓
Human interview
   ↓
Hiring decision
```

# 7. Core V1 Workflow

1. Recruiter uploads JD.
2. AI extracts and organizes key skills, requirements and expected level.
3. Recruiter reviews/edits the Skill Map.
4. Recruiter uploads candidate resume.
5. AI extracts claims and maps them to JD skills.
6. Verification Planner selects technical and behavioral targets.
7. Candidate receives a short verification invitation.
8. Candidate enables camera/microphone and completes adaptive questions.
9. Video/audio is captured with explicit consent and controlled retention.
10. Answers are transcribed and evaluated for evidence.
11. Originality/similarity signals are generated without claiming perfect cheat detection.
12. Recruiter receives an evidence-first report.
13. Candidate receives Glows and Grows.
14. Interviewers can use evidence to focus the live interview.

# 8. Candidate Time Budget

Target: **5–10 minutes**.

The product optimizes for **maximum evidence per candidate minute**, not question count.

# 9. Assessment Composition

A typical session contains approximately 6–8 adaptive questions:

- 4–6 technical verification prompts
- 1–2 behavioral prompts
- adaptive follow-ups as needed

Video presence is required during the active assessment. Answers are primarily spoken/video responses, with limited text clarification where appropriate.

# 10. Technical Verification

Technical questions are derived from:

- JD Skill Map
- candidate resume claims
- role level
- evidence collected so far

Question progression can move from fundamentals → application → scenario → deeper follow-up → trade-off.

# 11. Behavioral Verification

Behavioral questions focus on observable professional behavior:

- ownership
- accountability
- collaboration
- disagreement/conflict handling
- learning from mistakes
- feedback receptiveness
- responsible decision-making

ProofLayer must not claim to diagnose personality or label a candidate as arrogant. It reports evidence from examples.

# 12. Video & Originality Requirement

Video is a V1 requirement because recruiter feedback indicates that visible candidate presence increases trust in the verification process.

ProofLayer reduces unsupported/copy-pasted answers through:

- candidate-specific prompts
- adaptive follow-ups
- short response windows
- spoken answers/video evidence
- transcript similarity checks
- repeated-answer detection
- consistency checks

These are mitigation signals, not proof of cheating.

# 13. AI JD Skill Extraction

Job-description upload must automatically produce a structured Skill Map containing at minimum:

- skill name
- required/preferred
- importance
- expected role level
- inferred competency areas
- suggested verification priority

The recruiter can review and edit this map before launching candidate verification.

# 14. Evidence Model

ProofLayer evaluates:

1. Knowledge
2. Application
3. Reasoning
4. Behavioral evidence
5. Evidence confidence

Confidence is separate from competency.

# 15. Recruiter Output

The recruiter receives:

- JD Skill Map
- candidate claim map
- verified strengths
- verification gaps
- confidence
- technical evidence
- behavioral evidence
- video/transcript evidence where permitted
- interview focus recommendations

# 16. Candidate Output — Glows and Grows

### Glows
What the candidate demonstrated well.

### Grows
What the candidate should strengthen next.

Feedback should be specific and learning-oriented.

# 17. Human-in-the-Loop

ProofLayer supports hiring decisions; it does not autonomously decide who should be hired.

Recruiters and interviewers remain responsible for interpreting evidence in context.

# 18. Explicit Non-Goals for V1

- AI lie detection
- personality diagnosis
- automated “arrogance” scoring
- invasive biometric analysis
- guaranteed cheat prevention
- full ATS replacement
- long coding assessments
- webcam-based facial emotion scoring
- automatic hire/reject decisions

# 19. Zero-Cost Prototype Constraint

The first working prototype must be buildable with $0 paid infrastructure. Local/open-source components are preferred. Video storage and AI provider abstractions must allow later migration to production services.

# 20. North-Star Metric

# Verified Signal per Candidate Minute

The product should maximize the amount of useful, inspectable evidence produced for each minute of candidate effort.

# 21. Product Constitution

1. Maximum evidence per candidate minute.
2. Keep the candidate assessment under 10 minutes.
3. Verify the skills that matter to the role.
4. Use video to strengthen evidence, not to surveil personality.
5. Use adaptive follow-ups rather than excessive question volume.
6. Evaluate technical understanding and observable professional behavior, not protected or irrelevant traits.
7. Never call a candidate a liar.
8. Never promise perfect cheat detection.
9. Evidence must be inspectable.
10. Confidence must be separate from competency.
11. Candidate feedback must be useful and branded Glows and Grows.
12. JD Skill Map must be recruiter-reviewable.
13. Serve the broader interview workflow, not only recruiters.
14. Do not replace human hiring judgment.
15. Keep AI responsibilities structured and testable.
16. Build the core product before adding peripheral features.

# 22. V1 Definition of Done

ProofLayer v1 is product-complete when a recruiter can upload a JD, review the AI-generated Skill Map, attach a candidate resume, invite the candidate to a short video-assisted adaptive verification, review technical and behavioral evidence plus originality signals, and use the resulting report to prepare the human interview — while the candidate receives Glows and Grows feedback.
