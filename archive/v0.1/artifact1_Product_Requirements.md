# ProofLayer
## Product Requirements Document — v0.1

**Working product name:** ProofLayer  
**Product category:** AI-powered skill verification layer for hiring  
**Document status:** Foundational product definition  
**Version:** v0.1  
**Primary objective:** Define exactly what ProofLayer is, what it does, what it does not do, and what must be true before engineering begins.

---

# 1. Executive Definition

## 1.1 What is ProofLayer?

ProofLayer is a short, adaptive, AI-assisted skill verification layer positioned between resume screening and human interviews.

A recruiter provides a **job description**, **role level**, and **candidate resume**.

ProofLayer identifies the most important technical claims made by the candidate, determines which claims matter most for the role, and conducts a **5–10 minute adaptive verification experience** designed to gather evidence about whether the candidate actually understands those skills.

The output is not simply a score.

The output is:

> **Evidence-backed signals about the candidate's demonstrated technical understanding.**

The recruiter receives:

- verified strengths
- verification gaps
- evidence from candidate responses
- confidence levels
- skill-by-skill assessment
- suggested interview focus areas

The candidate receives:

- strengths
- areas for improvement
- learning recommendations
- a transparent explanation of what they demonstrated

---

# 2. Core Problem

Modern hiring workflows have a serious signal problem.

A large number of candidates now optimize resumes for:

- ATS compatibility
- keyword matching
- recruiter search
- job-description alignment
- visually polished formatting
- AI-assisted resume writing

This creates an increasingly difficult situation:

```text
Large applicant pool
        ↓
ATS filtering
        ↓
Keyword-rich resumes
        ↓
Recruiter screening
        ↓
Interview
        ↓
Candidate's actual skill level becomes visible
```

The problem is discovered late.

A candidate may have:

- excellent keywords
- impressive project descriptions
- multiple technologies listed
- strong-looking achievements

while possessing only shallow knowledge of the technologies claimed.

At the same time, candidates who genuinely possess the skills may be forced to complete long assessments simply to prove basic competence.

---

# 3. Problem Statement

## 3.1 Recruiter problem

Recruiters and hiring managers need a faster way to answer:

> "Does this candidate appear to understand the technical skills they claim to have, at the level required for this role?"

They do not want another 45–90 minute coding examination for every applicant.

They want enough reliable evidence to decide:

> **Should this candidate proceed to a human interview?**

---

## 3.2 Candidate problem

Candidates need a way to demonstrate competence without repeatedly spending:

- 30 minutes
- 45 minutes
- 60 minutes
- or more

on generic assessments that may not reflect their actual experience.

They also receive little useful feedback from conventional hiring systems.

ProofLayer should make the candidate experience feel like:

> "Show us what you actually know."

rather than:

> "Complete another tedious online test."

---

# 4. Product Thesis

The central hypothesis is:

> **A small number of intelligently sequenced, role-specific, resume-aware questions can produce more useful hiring evidence per candidate minute than a generic long-form assessment.**

ProofLayer therefore optimizes for:

# Maximum evidence per candidate minute

not:

- maximum number of questions
- maximum test duration
- maximum difficulty
- maximum surveillance
- maximum anti-cheating controls

---

# 5. Product Positioning

ProofLayer is **not**:

- an ATS
- a resume builder
- a traditional coding assessment platform
- a generic quiz platform
- an AI lie detector
- a webcam-monitoring system
- a browser-locking system
- a resume scoring tool
- a replacement for human interviews

ProofLayer **is**:

> A lightweight verification layer that converts resume claims into structured evidence before the interview.

---

# 6. Core Product Promise

## Recruiter promise

> **See evidence, not just resumes.**

## Candidate promise

> **Prove your skills without spending an hour on another assessment.**

## Product promise

> **Maximum evidence. Minimum candidate effort.**

---

# 7. Target Users

## 7.1 Primary user — Recruiter / Technical Recruiter

The first intended customer/user is a recruiter who:

- screens large applicant volumes
- receives resumes containing many technical skills
- needs a faster way to identify credible candidates
- collaborates with technical interviewers
- wants interview-ready evidence rather than additional administrative work

---

## 7.2 Secondary user — Hiring Manager / Technical Lead

The technical lead may:

- review candidate verification reports
- inspect evidence
- identify technical gaps
- use verification findings to structure the interview

---

## 7.3 Candidate

The candidate is not initially the paying customer, but candidate experience is a first-class product requirement.

The candidate must:

- understand what is being requested
- complete the process quickly
- not feel tricked
- not feel unnecessarily surveilled
- receive useful feedback
- understand that the assessment measures demonstrated skill, not personal worth

---

# 8. Initial Target Role

The MVP should initially focus on:

## Technical software engineering roles

Recommended initial niche:

> **Java Backend / Java Software Engineer**

Why:

- clear technical competency structure
- rich interview ecosystem
- easy to generate scenario-based questions
- strong distinction between superficial and genuine knowledge
- aligns well with our ability to test the product ourselves

Expansion later:

- Python backend
- JavaScript/TypeScript
- AWS
- DevOps
- Data Engineering
- QA Automation
- Cloud Engineering
- other technical roles

The initial product must **not** attempt to support every profession.

---

# 9. Initial Role Levels

ProofLayer v1 supports:

- Junior
- Mid-level
- Senior

The system must treat role level as an explicit input.

The same skill must generate different evidence requirements depending on level.

### Example

**Junior Java**

Expected:

- terminology
- fundamentals
- basic application

**Mid-level Java**

Expected:

- application
- debugging
- design reasoning
- practical trade-offs

**Senior Java**

Expected:

- architecture
- trade-offs
- failure analysis
- scaling
- design judgment
- deeper reasoning

ProofLayer must never assume:

> "Knowing the definition means senior-level competency."

---

# 10. Product Entry Point in the Hiring Funnel

ProofLayer sits here:

```text
Candidate applies
       ↓
ATS / Recruiter screening
       ↓
Resume + JD + role level
       ↓
      PROOFLAYER
       ↓
Verification evidence
       ↓
Human technical interview
       ↓
Hiring decision
```

ProofLayer is therefore a **pre-interview verification layer**.

It should not replace the ATS or final interview.

---

# 11. Primary MVP Workflow

## Recruiter flow

```text
1. Create verification request
2. Enter/upload job description
3. Select role level
4. Upload candidate resume
5. ProofLayer analyzes requirements
6. ProofLayer extracts candidate claims
7. ProofLayer prioritizes claims
8. ProofLayer creates verification plan
9. Recruiter sends candidate invitation
10. Candidate completes assessment
11. ProofLayer evaluates responses
12. Recruiter receives evidence report
13. Recruiter decides interview / reject / review
```

---

# 12. Candidate Flow

```text
Invitation
   ↓
Assessment introduction
   ↓
Consent / acknowledgement
   ↓
Question 1
   ↓
Question 2
   ↓
Adaptive follow-up
   ↓
Scenario question
   ↓
Deepening question
   ↓
Final verification question
   ↓
Completion
   ↓
Candidate feedback
```

Target duration:

## 5–10 minutes

Desired median:

## ~6–7 minutes

Maximum recommended assessment:

## 10 minutes

The product should never silently evolve into a 30–45 minute test.

---

# 13. Assessment Design Principle

The assessment is not a set of independent questions.

It is a **verification conversation**.

Each question should gather evidence that influences what happens next.

Conceptually:

```text
Question
   ↓
Answer
   ↓
Interpretation
   ↓
Evidence
   ↓
Next best question
```

This is one of the most important properties of ProofLayer.

---

# 14. Resume Claim Model

A resume should not be treated as a simple list of keywords.

ProofLayer must interpret resume statements as **claims**.

Example:

> "Designed and deployed scalable REST APIs using Java, AWS Lambda and PostgreSQL."

Potential claims:

```text
Java
REST API development
AWS Lambda
AWS deployment
PostgreSQL
Scalability
Production experience
Architecture/design responsibility
```

Each claim receives metadata.

Example conceptual structure:

```text
Claim
├── Skill
├── Claim text
├── Claim source
├── Claimed proficiency
├── Claimed responsibility
├── Claimed environment
├── Claimed production relevance
├── Importance to role
└── Verification priority
```

---

# 15. Claim Strength

Claims differ in strength.

For example:

### Weak claim

> "Familiar with AWS Lambda."

### Moderate claim

> "Used AWS Lambda to develop APIs."

### Strong claim

> "Designed and optimized production Lambda-based services handling high traffic."

The stronger the claim, the stronger the evidence we should seek.

ProofLayer must not allocate equal verification effort to every resume statement.

---

# 16. Job Requirement Model

The job description should also be converted into structured requirements.

Each requirement should include:

- skill
- importance
- required/preferred status
- role relevance
- expected level
- likely verification value

Example:

```text
Java              Required   High
Spring Boot       Required   High
REST              Required   High
AWS               Required   High
Kafka             Preferred  Medium
Docker            Preferred  Low
Kubernetes        Preferred  Low
React             Irrelevant
```

---

# 17. Claim-to-Requirement Matching

ProofLayer compares:

```text
Candidate claims
        +
Job requirements
        ↓
Relevant verification targets
```

The assessment should focus primarily on:

1. required skills
2. important skills
3. high-risk claims
4. claims where resume strength exceeds demonstrated evidence
5. skills central to the role

Low-value skills should not consume candidate time.

---

# 18. Verification Priority

Each skill/claim receives a verification priority.

Suggested conceptual categories:

### HIGH

- essential to role
- strongly claimed
- difficult to infer from resume
- high impact if candidate lacks it

### MEDIUM

- relevant
- useful
- secondary to core competencies

### LOW

- nice-to-have
- not essential to hiring decision

### IGNORE

- unrelated to role
- insufficient value to verify

---

# 19. Assessment Length Budget

ProofLayer should treat candidate time as a scarce resource.

Conceptually:

```text
Assessment budget = 5–10 minutes
```

The engine allocates that budget.

Example:

```text
Java                2 questions
Spring Boot         1 question
AWS                  2 questions
PostgreSQL           1 question
```

The exact allocation is adaptive.

A candidate demonstrating strong evidence early may require fewer probes.

A candidate showing uncertainty may receive a deeper follow-up in the same competency.

---

# 20. Question Types

ProofLayer v1 should support a limited number of question formats.

## Type A — Explain

Tests conceptual understanding.

Example:

> Why does dependency injection improve testability?

---

## Type B — Apply

Tests whether the candidate can apply knowledge.

Example:

> How would you structure a service that depends on an external API?

---

## Type C — Scenario

Tests practical reasoning.

Example:

> Your API latency suddenly increases in production. What would you investigate first?

---

## Type D — Decision + explanation

Tests judgment.

Example:

> Would you choose Lambda or a long-running service for this workload? Why?

---

## Type E — Follow-up

Tests depth and consistency.

Example:

> You mentioned database connection exhaustion. Why can this become more problematic with Lambda concurrency?

---

## Type F — Resume-grounded

Tests the candidate's own claimed experience.

Example:

> You mentioned implementing S3 uploads. How did you control access to uploaded files?

---

# 21. Question Design Requirement

Every question must have an explicit purpose.

Internally, each question should map to:

```text
Skill
Competency
Evidence target
Question type
Difficulty
Expected signals
Common misconceptions
Follow-up conditions
Evaluation criteria
```

No question should exist merely because the LLM generated something interesting.

---

# 22. Verification Chain

A competency should generally be tested through a progression such as:

```text
Fundamental understanding
        ↓
Application
        ↓
Reasoning
        ↓
Scenario
        ↓
Follow-up
```

Not every competency requires all levels.

The engine should select the smallest useful chain.

---

# 23. Adaptive Assessment

The next question may depend on the previous answer.

Example:

```text
Q1:
Explain dependency injection.

        ↓

Strong answer
        ↓
Ask application question

Weak answer
        ↓
Ask basic clarification / alternate evidence question

Ambiguous answer
        ↓
Ask targeted follow-up
```

The assessment therefore does not have to be identical for every candidate.

This is a key differentiator.

---

# 24. Anti-Cheating Philosophy

ProofLayer must explicitly reject the idea that it can guarantee a cheat-free environment.

Candidates can potentially:

- open another browser
- use another device
- use an LLM
- ask another person
- search the internet

The product should therefore optimize for:

# Making cheating less useful

rather than:

# Attempting perfect cheating prevention

---

# 25. Anti-Cheating Design Techniques

## 25.1 Resume-specific questions

Ask about claims from the candidate's own resume.

## 25.2 Adaptive follow-ups

A copied generic answer may not survive follow-up.

## 25.3 Scenario variation

Use realistic variations instead of static memorized questions.

## 25.4 Reasoning requirement

Ask why, not merely what.

## 25.5 Consistency

Use later questions to validate earlier reasoning.

## 25.6 Specificity

Prefer evidence involving decisions, trade-offs, debugging and actual workflow.

---

# 26. Explicit Non-Goals for V1

ProofLayer v1 will NOT build:

- webcam monitoring
- facial recognition
- screen recording
- browser lockdown
- keystroke tracking
- invasive proctoring
- AI-generated cheating accusations
- plagiarism detection as a central product
- a generic 45-minute coding platform
- full IDE/browser coding environment
- video interviews
- voice interviews
- candidate personality scoring
- lie detection
- employment eligibility decisions
- automated hiring/rejection decisions
- a full ATS
- a resume builder
- a job board

These may never be needed.

---

# 27. Evidence Model

The system should not merely produce:

> 82/100

It should produce evidence.

For each verified skill:

```text
Skill
├── Evidence observed
├── Evidence strength
├── Missing evidence
├── Misconceptions
├── Confidence
└── Supporting answers
```

---

# 28. Evidence Levels

A useful internal model is:

### Level 0 — Resume claim only

No assessment evidence.

### Level 1 — Recognition

Candidate can identify/define the concept.

### Level 2 — Explanation

Candidate can explain how/why it works.

### Level 3 — Application

Candidate can apply it to a practical scenario.

### Level 4 — Diagnosis

Candidate can troubleshoot or reason about failure.

### Level 5 — Trade-off judgment

Candidate can discuss alternatives and engineering trade-offs.

The appropriate target level depends on role seniority.

---

# 29. Example: AWS Lambda Evidence Ladder

### Level 1

> "Lambda runs code without managing servers."

### Level 2

Candidate explains:

- invocation
- event-driven execution
- runtime behavior

### Level 3

Candidate can design:

> API Gateway → Lambda → S3

### Level 4

Candidate can reason about:

- concurrency
- timeouts
- cold starts
- downstream failures
- connection management

### Level 5

Candidate can discuss:

- architectural trade-offs
- concurrency controls
- cost/performance
- failure isolation
- alternative architectures

The report should communicate the highest reliably demonstrated level, not merely keyword recognition.

---

# 30. Scoring Model

ProofLayer should avoid one-dimensional scoring.

The internal evaluation should consider at least four dimensions:

## 30.1 Knowledge

Does the candidate understand the concept?

## 30.2 Application

Can the candidate apply the concept?

## 30.3 Reasoning

Can the candidate explain why?

## 30.4 Evidence confidence

How strongly do the responses support the resume claim?

---

# 31. Confidence Is Separate From Competency

This distinction is essential.

A candidate can produce:

> a strong answer to one question

without giving us enough evidence to conclude:

> they have strong production experience.

Therefore:

```text
Competency signal
≠
Evidence confidence
```

Example:

```text
AWS Lambda
Competency signal: Strong
Evidence confidence: Medium

Reason:
Only one practical scenario was successfully demonstrated.
Production experience was not strongly verified.
```

---

# 32. No "Lie Detection"

The report must never say:

> "Candidate is lying."

It may say:

- "Claim not sufficiently verified."
- "Limited supporting evidence."
- "Evidence is weaker than the resume claim."
- "Candidate demonstrated conceptual understanding but limited practical depth."
- "The claimed experience could not be confidently established."

This is both more accurate and more defensible.

---

# 33. Recruiter Report

The recruiter report should prioritize decisions over analytics.

## Top section

```text
Candidate
Role
Verification duration
Overall verification status
Evidence confidence
Interview recommendation signal
```

---

## Skill summary

| Skill | Resume claim | Demonstrated level | Evidence confidence |
|---|---|---|---|
| Java | Strong | Strong | High |
| Spring Boot | Strong | Strong | High |
| AWS | Strong | Moderate | Medium |
| PostgreSQL | Intermediate | Limited | Low |

---

# 34. Evidence Detail

Recruiters should be able to inspect:

- question
- candidate answer
- competency tested
- evidence observed
- missing evidence
- evaluator reasoning
- confidence

The recruiter should never have to trust a black-box score.

---

# 35. Interview Preparation Output

The recruiter report should include:

## Suggested interview focus

Example:

```text
1. Probe AWS concurrency and downstream database behavior.
2. Verify PostgreSQL connection-management experience.
3. Candidate demonstrated strong Java fundamentals.
```

This allows ProofLayer to improve the interview itself.

The product therefore becomes:

> **Pre-interview verification + interview intelligence**

rather than merely:

> assessment.

---

# 36. Candidate Feedback

Candidate feedback is mandatory.

The candidate should receive:

## What you demonstrated well

Example:

> You clearly explained dependency injection and connected it to testability.

## Areas to improve

Example:

> Your explanation of Lambda concurrency was incomplete.

## Suggested topics

Example:

- Lambda concurrency
- database connection management
- RDS Proxy
- connection pooling

The candidate must not receive recruiter-only judgments.

---

# 37. Candidate Privacy Principle

Only information necessary for assessment should be processed.

The product should avoid collecting unnecessary personal information.

The assessment should focus on:

- job requirements
- technical claims
- candidate responses
- verification evidence

The initial product should not request:

- political information
- religion
- health data
- financial information
- unrelated personal information
- sensitive demographic information

---

# 38. Human-in-the-Loop Principle

ProofLayer provides evidence to support a human hiring decision.

The system should not automatically determine:

> "Hire."

or:

> "Reject."

Its responsibility is:

> **"Here is what the candidate demonstrated, and here is how confident we are."**

The final hiring decision remains human.

---

# 39. AI Responsibility Boundaries

## AI may:

- parse resumes
- extract job requirements
- identify claims
- generate candidate-specific questions
- adapt follow-ups
- interpret answers
- identify evidence
- summarize strengths/gaps
- provide learning feedback

## Deterministic application logic should control:

- session state
- question count
- assessment time
- access
- candidate status
- data persistence
- workflow transitions
- permissions
- report availability
- audit history

The LLM should not become the entire application.

---

# 40. Multi-Agent Concept

The system should conceptually separate AI responsibilities.

## Agent 1 — Analyst

Answers:

> What does this role require?

and:

> What claims is this candidate making?

---

## Agent 2 — Examiner

Answers:

> What is the smallest number of questions needed to verify the most important claims?

---

## Agent 3 — Evaluator

Answers:

> What evidence did the candidate provide?

This separation should remain reflected in the architecture even if a single model is used initially.

---

# 41. Evidence Rubric Requirement

Every assessment target must have an internal rubric.

Example:

```text
Skill: AWS Lambda

Strong evidence:
- understands concurrency
- understands timeout behavior
- understands downstream resource constraints
- can reason about architecture

Partial evidence:
- understands invocation
- understands serverless model

Weak evidence:
- relies on generic definitions
- cannot explain failure scenarios

Common misconceptions:
- Lambda means no infrastructure concerns
- unlimited concurrency always means better performance
- database connections behave identically to long-lived services
```

The evaluator should reason against this rubric.

It should not merely compare answers to an unconstrained model-generated answer.

---

# 42. Structured AI Outputs

All major AI stages should return structured data rather than arbitrary prose.

Conceptually:

```text
ResumeAnalysis
JobAnalysis
Claim
Competency
VerificationTarget
Question
AnswerEvaluation
Evidence
SkillAssessment
CandidateFeedback
RecruiterReport
```

This requirement exists so that:

- results are testable
- data can be stored
- UI is predictable
- AI output can be validated
- models can be replaced later

---

# 43. Assessment Session State

The system should track:

```text
created
invited
started
in_progress
completed
expired
cancelled
```

Every assessment should have a unique session.

The system must know:

- when it started
- how long it took
- which questions were asked
- which answers were given
- which follow-ups were generated
- which evidence was extracted
- final outcome

---

# 44. Candidate Experience Requirements

The candidate UI must feel:

- fast
- clean
- professional
- non-threatening
- mobile-friendly where practical
- transparent

The experience should avoid unnecessary steps.

Desired flow:

```text
Welcome
↓
What to expect
↓
Start
↓
Question
↓
Answer
↓
Continue
↓
Completion
↓
Feedback
```

No unnecessary registration process should be required for the MVP unless security requires it.

---

# 45. Recruiter Experience Requirements

The recruiter should be able to understand the result within seconds.

The first screen should answer:

1. What did the candidate demonstrate?
2. What is questionable?
3. What should I investigate in the interview?

Detailed evidence should be one click away.

---

# 46. V1 Success Criteria

The MVP is successful if:

### Candidate

- completes assessment in under 10 minutes
- understands what is being tested
- receives useful feedback
- does not experience unnecessary complexity

### Recruiter

- understands report without AI interpretation assistance
- can identify strengths/gaps quickly
- can inspect underlying evidence
- can use findings to shape interview questions

### Product

- generates relevant questions
- adapts meaningfully to answers
- produces consistent evaluations
- distinguishes strong vs weak evidence
- does not depend entirely on a single numeric score

---

# 47. North-Star Metric

The primary product metric should be:

# Verified Signal per Candidate Minute

Conceptually:

```text
Useful evidence generated
-------------------------
Candidate minutes spent
```

This captures both sides of the product.

A 60-minute assessment producing many answers may still be less useful than a 7-minute assessment producing strong evidence.

---

# 48. Secondary Metrics

Later we can track:

### Candidate

- completion rate
- average completion time
- abandonment rate
- candidate feedback usefulness

### Recruiter

- report open rate
- evidence inspection rate
- interview progression rate
- recruiter-reported usefulness

### Verification

- claim coverage
- evidence confidence
- follow-up usefulness
- false-positive rate
- false-negative rate

---

# 49. Quality Benchmark

Before expanding the product, we need a synthetic evaluation set.

At minimum:

```text
Candidate A
Genuinely strong

Candidate B
Strong resume, weak fundamentals

Candidate C
Keyword-stuffed resume

Candidate D
Strong theory, weak practical experience

Candidate E
Strong practical experience, weak terminology

Candidate F
Uses an LLM but genuinely understands concepts

Candidate G
Honest beginner

Candidate H
Experienced but poor written communication
```

The goal is not to "catch" candidates.

The goal is to test whether the system produces sensible evidence.

---

# 50. Critical Product Distinction

ProofLayer must not confuse:

> **poor communication**

with:

> **poor technical knowledge**

A candidate may know the subject but struggle to articulate an answer perfectly.

Therefore evaluation should consider:

- conceptual correctness
- reasoning
- relevant details
- consistency
- technical understanding

and should not unfairly reward:

- verbosity
- polished English
- corporate phrasing
- buzzwords

---

# 51. Another Critical Distinction

ProofLayer must not confuse:

> **lack of a specific technology**

with:

> **lack of engineering ability**

Example:

A candidate may not know Kafka but be excellent at distributed systems.

Therefore:

- role requirements matter
- competency mapping matters
- evidence should be interpreted in context

The product should avoid simplistic keyword judgments.

---

# 52. Assessment Fairness Principle

Questions should primarily evaluate competencies relevant to the role.

The system should avoid introducing unnecessary factors such as:

- communication style preference
- personality
- accent
- socioeconomic background
- unrelated life experience

The objective is technical evidence.

---

# 53. Failure Modes We Must Design For

## Resume parsing failure

The system misunderstands the resume.

Solution:

- maintain source text
- associate extracted claims with source sections
- allow future correction

---

## JD ambiguity

Job description does not clearly identify level.

Solution:

- recruiter explicitly selects level in MVP

---

## Bad question generation

Question is irrelevant or trivial.

Solution:

- every question must map to a verification target
- validate generated questions before presenting them

---

## Weak AI evaluation

Model rewards buzzwords.

Solution:

- structured rubric
- evidence requirements
- targeted evaluation
- test suite

---

## Candidate gives extremely short answers

System cannot establish evidence.

Solution:

adaptive follow-up

---

## Candidate gives extremely long answer

System consumes disproportionate evaluation effort.

Solution:

answer length guidance + time/turn constraints

---

## Candidate attempts to manipulate evaluator

System should not argue with candidate.

It should continue gathering evidence.

---

# 54. V1 Assessment Constraints

To protect the core value proposition, v1 should have hard constraints:

```text
Maximum assessment questions:
~6–8

Target duration:
5–10 minutes

Primary modality:
Text

Primary assessment style:
Adaptive technical verification

Primary output:
Evidence + confidence

Primary decision:
Interview support
```

Exact values may change after prototype testing, but the product should remain within this general envelope.

---

# 55. Explicit Product Decision: Text First

Voice is interesting.

Video is interesting.

Interactive coding is interesting.

But they should not be part of the initial product.

We first prove:

> **Can short adaptive text interactions verify technical claims effectively?**

If yes, later we add other modalities.

---

# 56. Explicit Product Decision: Coding Is Not the Center

ProofLayer v1 is not another live coding platform.

There may eventually be coding-based verification for specific skills.

But the initial concept is broader:

- explain
- reason
- diagnose
- decide
- apply
- discuss trade-offs

This helps test experienced engineers who can solve real engineering problems without needing to complete a LeetCode-style exercise.

---

# 57. Candidate Messaging

The product should frame the experience positively.

Preferred language:

> "Show us what you know."

> "A short skill verification tailored to this role."

> "Usually takes about 5–10 minutes."

Avoid:

> "Exam"

> "Test"

> "Proctoring"

> "Cheating detection"

> "Lie detection"

The candidate experience should communicate respect.

---

# 58. Recruiter Messaging

Preferred:

> "Verify the technical claims that matter most."

> "Evidence before interviews."

> "See what candidates can explain, apply and reason about."

Avoid:

> "Catch fake candidates."

> "Detect resume fraud."

> "Catch cheaters."

The system provides evidence; recruiters interpret it.

---

# 59. Recruiter Decision Categories

The MVP should support a simple workflow:

```text
Interview
Review
Do not advance
```

ProofLayer should not automatically make the decision.

It can provide a recommendation signal such as:

```text
Strong evidence
Moderate evidence
Limited evidence
Insufficient evidence
```

but the recruiter controls the outcome.

---

# 60. Auditability

Every important result should be traceable.

Recruiter should be able to answer:

> "Why did ProofLayer conclude this?"

Therefore:

```text
Skill assessment
      ↓
Evidence
      ↓
Candidate answer
      ↓
Question
      ↓
Verification target
```

should be traceable internally.

---

# 61. AI Model Independence

The architecture must not make the entire product permanently dependent on one model/provider.

AI interactions should sit behind an internal interface such as:

```text
ResumeAnalyzer
QuestionGenerator
QuestionPlanner
AnswerEvaluator
FeedbackGenerator
```

Later we should be able to substitute:

- local model
- hosted model
- stronger model
- cheaper model

without rewriting the business logic.

---

# 62. Zero-Cost Development Constraint

The prototype must be designed around:

## $0 initial software budget

This means:

- local development
- open-source tooling where practical
- local AI models where practical
- free/open-source database
- free development tools
- no paid observability platform
- no paid authentication dependency unless absolutely necessary

Paid services can be evaluated later.

---

# 63. Important Zero-Cost Trade-Off

Zero money does not mean:

> everything must run locally forever.

It means:

> **No paid infrastructure is required to validate the product concept.**

The product should eventually allow migration to hosted infrastructure without architectural redesign.

---

# 64. V1 Security Principles

Even the prototype must avoid irresponsible handling of candidate data.

Minimum principles:

- do not expose one candidate's answers to another
- enforce recruiter/candidate separation
- do not place secrets in frontend code
- store only required information
- keep internal evaluator data separate from candidate-facing feedback
- log meaningful assessment events
- avoid unnecessarily permanent personal data

Production security will require a deeper dedicated review.

---

# 65. Data Ownership Principle

Recruiters should own/operate the hiring workflow data they submit.

Candidates should have visibility into:

- what the assessment is
- what it measures
- what feedback was generated

The product should be transparent about AI involvement.

---

# 66. MVP Data Domains

At minimum we will eventually need entities representing:

```text
Recruiter
Candidate
Job
Resume
Requirement
Claim
Competency
VerificationTarget
Assessment
Question
Answer
Evidence
SkillAssessment
Feedback
Decision
```

The exact database schema will be designed in Artifact #5.

---

# 67. What Is NOT Yet Decided

The following intentionally remain open until later artifacts:

- exact frontend framework
- exact backend framework
- exact database
- exact local LLM
- exact AI prompt architecture
- authentication mechanism
- deployment platform
- email provider
- PDF parsing implementation
- detailed API routes
- database tables
- exact scoring formula
- exact question count
- UI visual design

These belong in later design stages.

---

# 68. Product Decisions That ARE Locked

For the MVP, the following are locked:

### Locked #1

ProofLayer is a **verification layer**, not a generic assessment platform.

### Locked #2

Assessment target is **5–10 minutes**.

### Locked #3

Assessment is primarily **adaptive**.

### Locked #4

Assessment is primarily **text-based** initially.

### Locked #5

Resume and JD influence the assessment.

### Locked #6

Questions should verify claims, not merely test generic trivia.

### Locked #7

Evidence matters more than a single score.

### Locked #8

Recruiters can inspect supporting evidence.

### Locked #9

Candidates receive useful feedback.

### Locked #10

The product does not claim to detect lying or guarantee prevention of cheating.

### Locked #11

Human recruiters remain responsible for hiring decisions.

### Locked #12

The prototype must be buildable for **$0**.

---

# 69. Product Principles / Constitution

These principles should later be placed in the repository and treated as engineering constraints.

```text
PROOFLAYER PRODUCT CONSTITUTION

1. Maximum evidence per candidate minute.
2. Never turn the product into a generic long assessment.
3. Verify claims that matter to the role.
4. Prefer adaptive questioning over question volume.
5. Evaluate understanding, not buzzwords.
6. Evidence must be inspectable.
7. Confidence must be represented separately from competency.
8. Never call a candidate a liar.
9. Never pretend cheating can be perfectly detected.
10. Do not replace the human hiring decision.
11. Candidate feedback is part of the product, not an optional feature.
12. AI must remain explainable enough to support recruiter judgment.
13. The system must distinguish technical ability from communication polish.
14. Do not over-collect candidate information.
15. Keep the candidate experience short and respectful.
16. Keep v1 narrow enough to validate the core hypothesis.
17. Avoid building features simply because competitors have them.
18. Every question must have a verification purpose.
19. Every assessment conclusion should be traceable to evidence.
20. The product should optimize for signal, not activity.
```

---

# 70. Core Product Hypothesis

The entire project should ultimately validate this:

> **A 5–10 minute personalized adaptive verification can give recruiters materially better evidence about a candidate's claimed technical skills than resume screening alone, while requiring dramatically less candidate effort than traditional technical assessments.**

This is the hypothesis we should test before expanding the product.

---

# 71. MVP Definition of Done

ProofLayer v1 can be considered product-complete when a recruiter can:

- create a verification request
- provide a job description
- select a role level
- upload a candidate resume
- see extracted claims
- initiate an assessment
- send the candidate into an assessment session
- candidate completes a short adaptive assessment
- answers are evaluated
- evidence is generated
- recruiter can inspect evidence
- candidate receives feedback
- recruiter receives interview-focus recommendations
- complete workflow works without paid infrastructure

---

# 72. What Would Make the MVP a Failure?

The MVP should be considered unsuccessful if:

- assessments consistently exceed 10 minutes
- questions are generic
- questions do not reflect the resume/JD
- recruiter cannot understand why a skill was rated
- reports are primarily opaque numerical scores
- candidates feel they are taking another long coding exam
- AI evaluation rewards polished language over technical substance
- the system makes unsupported claims that a candidate lied
- the product requires expensive infrastructure before proving value
- recruiters still need to manually reconstruct the entire evidence chain

---

# 73. Future Vision — Not MVP

Once the core workflow is validated, possible extensions include:

```text
Portable verified skills profile
        ↓
Candidate verification passport
        ↓
Reusable evidence
        ↓
Multiple employers
```

Additional future capabilities may include:

- voice-based assessment
- live technical conversations
- coding verification
- IDE-based practical tasks
- team-specific question libraries
- interviewer co-pilot
- candidate skill history
- verification expiration
- re-verification after time
- benchmark comparisons
- recruiter analytics
- enterprise integrations
- ATS integrations

None of these belong in the initial build unless validation proves they are necessary.

---

# 74. Final Product Definition

At the end of Artifact #1, ProofLayer is defined as:

> **An AI-powered pre-interview verification layer that takes a job description, role level and candidate resume; identifies the technical claims most relevant to the role; conducts a short adaptive evidence-gathering assessment; and produces transparent recruiter-facing evidence plus candidate-facing feedback.**

The product is optimized around:

# **Maximum evidence. Minimum candidate effort.**

---

# 75. Transition to Artifact #2

Artifact #1 establishes **what the product is**.

Artifact #2 should now answer a different question:

> **Exactly what does the candidate experience during those 5–10 minutes?**

We should design that journey down to the interaction level:

```text
Invitation
↓
Opening screen
↓
Candidate expectations
↓
Question presentation
↓
Answer interaction
↓
Adaptive transition
↓
Progress indicator
↓
Completion
↓
Feedback
```

For Artifact #2, we should not merely describe the journey. We should design **the actual candidate experience, screen by screen and decision by decision**, including what the candidate sees, what the AI sees, what happens after strong/weak/ambiguous answers, timing behavior, and what information is intentionally hidden from the candidate.