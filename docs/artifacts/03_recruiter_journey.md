<!-- Canonical v0.3. Source: archive/v0.3. Supersedes docs v1.1 / artifact suites v0.1 and v0.2. Implement from this file, not from archive/v0.1 or archive/v0.2. -->

# ProofLayer — Artifact #3**## Recruiter Journey & Experience Specification**Product:** ProofLayer  

Artifact: #3 — Recruiter Journey  

**Version:** v0.3  

**Status:** Product design specification  

**Purpose:** Define the recruiter-facing workflow, screens, decision support, evidence model, and V1 behavior that sits between candidate verification and human interview.

> **Artifact v0.3 update:** This document incorporates recruiter feedback collected after v0.1. The v0.2 changes below are authoritative and supersede any conflicting v0.1 statement later in the document.

## Product feedback incorporated in v0.2

\- **Video is now a required part of the candidate verification experience.** Candidate camera presence is required during the active assessment; answer video/audio is captured for evidence. This reduces (but does not eliminate) external assistance and copied-answer behavior.

\- **Plagiarism/originality resistance is a first-class requirement.** ProofLayer uses individualized prompts, adaptive follow-ups, short answer windows, transcript similarity checks, repeated-answer detection, and evidence consistency checks. It does not promise perfect cheat detection.

\- **Behavioral evidence is added.** Assessments include a small number of role-appropriate behavioral questions focused on observable behaviors such as ownership, collaboration, handling disagreement, learning from mistakes, and receptiveness to feedback. ProofLayer must not claim to diagnose personality or label someone as “arrogant.”

\- **JD skill extraction becomes a core recruiter capability.** Uploading a job description produces a structured, recruiter-reviewable skill map similar in spirit to LinkedIn’s job skill understanding.

\- **The product now serves the full interview workflow:** recruiters, HR managers, hiring managers, technical interviewers, and candidates.

\- **Candidate feedback is branded as “Glows and Grows.”** Glows = demonstrated strengths. Grows = areas to improve.

- **Recruiter triage becomes a core V1 capability.** ProofLayer should help recruiters manage large candidate pools by identifying which candidates require human attention and why, rather than requiring recruiters to open and fully inspect every completed candidate report.

- **Triage is attention prioritization, not an automated hiring decision.** ProofLayer can organize candidates into transparent review states based on evidence coverage, unresolved requirements, completion, confidence, and review signals. The recruiter remains responsible for the hiring decision.

# 1. Artifact Objective**

Artifact #2 defined what the **candidate experiences**.

Artifact #3 defines what the **recruiter experiences**.

The recruiter should not have to interpret a complicated AI report. ProofLayer should answer three questions quickly:

1\. **What did this candidate actually demonstrate?**

2\. **Where is the resume claim stronger than the evidence?**

3\. **What should I investigate in the interview?**

The recruiter's experience should therefore optimize for:

> **Decision speed first. Evidence depth second.**

The recruiter should be able to understand the high-level candidate signal in approximately 30–60 seconds, then drill into the underlying evidence when necessary.

# 2. Recruiter Product Promise**## Primary promise**

> **See evidence, not just resumes — and spend attention where it matters.**## Secondary promise**

> **Know what to ask before the interview.**

ProofLayer does not replace the recruiter, hiring manager, or technical interviewer.

It reduces uncertainty before the interview and gives the human interviewer a stronger starting point.

# 3. Recruiter Position in the Hiring Funnel**

\`\`\`text

Candidate applies

       |

       v

 ATS / Initial screening

       |

       v

 Recruiter selects candidate(s)

       |

       v

 +-------------------------+

 \|       PROOFLAYER        |

 \|                         |

 \| JD + Role + Resume      |

 \|          |              |

 \|          v              |

 \| Verification            |

 \|          |              |

 \|          v              |

 \| Evidence Report         |

 +-------------------------+

       |

       v

Recruiter / Hiring Manager Review

       |

       +-------> Interview

       |

       +-------> Review / Hold

       |

       +-------> Do Not Advance

\`\`\`

ProofLayer is a **pre-interview verification layer**, not the final decision layer.

# 4. Core Recruiter Workflow**

The V1 recruiter journey is:

\`\`\`text

Create job / verification request

          |

          v

Provide JD

          |

          v

Select role level

          |

          v

Add candidate resume

          |

          v

Review extracted requirements & claims

          |

          v

Launch verification

          |

          v

Candidate completes assessment

          |

          v

Recruiter receives result

          |

          v

Review 30-second summary

          |

          v

Inspect skill evidence

          |

          v

Inspect individual answers if needed

          |

          v

Review interview focus

          |

          v

Recruiter makes human decision

\`\`\`

# 5. Recruiter Mental Model**

The recruiter should not need to understand how the LLM works.

They should think in this sequence:

\`\`\`text

Resume claim

      |

      v

Was it relevant to the job?

      |

      v

Was it verified?

      |

      v

What evidence supports it?

      |

      v

How confident are we?

      |

      v

What should I ask next?

\`\`\`

The interface should mirror this mental model.

# 6. Recruiter Landing Dashboard**

The first recruiter screen should answer:

\- What verification requests exist?

\- Which candidates are waiting?

\- Which candidates completed?

\- Which candidates need review?

Example:

\`\`\`text

\------------------------------------------------------------

PROOFLAYER

Dashboard                           [+ New Verification]

\------------------------------------------------------------

ACTIVE VERIFICATIONS

Java Backend Engineer — 12 candidates

\--------------------------------------

Completed       8

In progress     2

Waiting         2

\------------------------------------------------------------

RECENT CANDIDATES

Candidate             Status          Signal

\------------------------------------------------------------

Candidate A           Completed       Strong evidence

Candidate B           Completed       Moderate evidence

Candidate C           Completed       Limited evidence

Candidate D           In progress     —

\------------------------------------------------------------

\`\`\`

The dashboard is intentionally operational rather than analytical.

Recruiters should not be forced to inspect a data visualization before knowing what needs attention.

# 7. Creating a Verification Request**

The recruiter starts with:

## Step 1 — Job Description**

Input:

\- job title

\- job description

\- optional team/context

## Step 2 — Role Level**

Required V1 selection:

\- Junior

\- Mid-level

\- Senior

Explicit selection is preferable to allowing the AI to infer seniority.

## Step 3 — Candidate Resume**

Recruiter uploads or pastes a resume.

## Step 4 — Review**

ProofLayer generates an initial verification plan for recruiter review.

# 8. Recruiter Verification Setup Screen**

The setup screen should show the recruiter what ProofLayer understood before any candidate is contacted.

Example:

\`\`\`text

\------------------------------------------------------------

CREATE VERIFICATION

Role

Java Backend Engineer

Level

[ Mid-level ]

Job requirements detected

HIGH PRIORITY

✓ Java

✓ Spring Boot

✓ REST APIs

✓ AWS

MEDIUM PRIORITY

✓ PostgreSQL

✓ Docker

LOW PRIORITY

Kafka

Terraform

Candidate claims detected

✓ Built REST APIs using Java

✓ Developed Spring Boot services

✓ Worked with AWS Lambda

✓ Implemented PostgreSQL integrations

✓ Used Docker in development

                 [Review Verification Plan]

\------------------------------------------------------------

\`\`\`

The recruiter does not need to edit every AI-generated field.

The purpose of this screen is **trust and correction**, not configuration burden.

# 9. Verification Plan Review**

ProofLayer should create an internal plan such as:

\`\`\`text

TARGET 1

Java fundamentals

Importance: High

Expected level: Mid-level

TARGET 2

Spring Boot / REST application

Importance: High

Expected level: Mid-level

TARGET 3

AWS Lambda practical understanding

Importance: High

Expected level: Mid-level

TARGET 4

PostgreSQL practical reasoning

Importance: Medium

Expected level: Mid-level

\`\`\`

Recruiter may eventually be able to:

\- include a target

\- exclude a target

\- mark a target as mandatory

\- change priority

For V1, these controls should remain minimal.

# 10. Recruiter Should Not Design Questions Manually**

A key product principle:

> **Recruiters define what matters. ProofLayer determines how to verify it.**

The recruiter should not have to write:

\- question text

\- follow-up questions

\- answer keys

\- scoring rubrics

That is part of the engine.

This is essential to keeping ProofLayer useful at scale.

# 11. Candidate Invitation**

After the verification plan is ready, the recruiter sees:

\`\`\`text

VERIFICATION READY

Candidate: Maria K.

Role: Java Backend Engineer

Estimated candidate time: 5–10 minutes

Verification targets: 4

[ Send Verification ]

\`\`\`

The recruiter may eventually customize invitation text, but V1 should provide a default.

# 12. Candidate Status Tracking**

Each candidate should have a clear state.

Recommended states:

\`\`\`text

Not sent

Sent

Opened

Started

In progress

Completed

Expired

Cancelled

\`\`\`

The recruiter should not need to understand internal session mechanics.

**---**# 13. Waiting State**

A waiting candidate should not appear as a problem.

Example:

\`\`\`text

Candidate B

Status: Waiting for candidate

Invitation sent: Aug 19, 2026

\`\`\`

If reminders are added later, they should be intentionally separate from the verification engine.

**---**# 14. In-Progress State**

Example:

\`\`\`text

Candidate C

Status: In progress

Started: 10:42 AM

[ View session status ]

\`\`\`

The recruiter should not see candidate answers while the assessment is active unless there is a deliberate future requirement for live interviewer supervision.

V1 should keep the process independent.

**---**# 15. Completed Candidate — Recruiter Result**

When the candidate completes the assessment, ProofLayer first updates the job-level Candidate Review Queue, then makes the candidate result available as a drill-down report.

The recruiter should be able to understand the triage state before opening the full report.

Example:

\`\`\`text

\------------------------------------------------------------

Maria K.

Java Backend Engineer

VERIFICATION COMPLETE

7 min 14 sec

Overall evidence

STRONG

Strong evidence

✓ Java fundamentals

✓ REST API design

✓ Spring dependency management

Verification gaps

△ AWS Lambda concurrency

△ PostgreSQL connection management

Interview focus

→ Investigate production AWS experience

→ Probe database connection handling

\------------------------------------------------------------

\`\`\`

This is the key recruiter summary.

**---**# 16. Overall Signal**

V1 should avoid an overly precise score such as:

> 87.4%

because it creates false precision.

Instead use evidence categories.

Recommended:

**### Strong evidence**

The assessment produced substantial, consistent evidence supporting the candidate's relevant claims.

**### Moderate evidence**

The candidate demonstrated meaningful understanding but some claims remain partially verified.

**### Limited evidence**

Relevant understanding was demonstrated inconsistently or only at a basic level.

**### Insufficient evidence**

The assessment did not gather enough evidence to confidently evaluate one or more critical skills.

These labels describe **evidence strength**, not human worth or guaranteed job performance.

**---**# 14A. Stakeholder Views**

ProofLayer should not require every interview stakeholder to consume the same report. The underlying evidence is shared, but the presentation is role-specific.

\| Stakeholder | Primary view | Main question |

\|---|---|---|

\| Recruiter | Candidate summary | Should this candidate move forward? |

\| HR manager | Hiring-process summary | Is the process moving consistently and are there notable evidence gaps? |

\| Hiring manager | Skill evidence | Can this candidate perform the required work? |

\| Technical interviewer | Interview focus | What technical areas should I probe next? |

\| Candidate | Glows and Grows | What did I demonstrate and what should I improve? |

The same underlying evidence should power each view; the product should not create separate contradictory assessments for different stakeholders.

**# 17. Skill Verification Matrix**

The recruiter should see a compact matrix.

\| Skill | Resume Claim | Demonstrated | Evidence Confidence |

\|---|---|---|---|

\| Java | Strong | Strong | High |

\| Spring Boot | Strong | Strong | High |

\| REST APIs | Strong | Strong | High |

\| AWS Lambda | Strong | Moderate | Medium |

\| PostgreSQL | Intermediate | Limited | Low |

This table is the recruiter's first diagnostic view.

**---**# 18. The Difference Between Claim and Demonstrated Level**

This is one of the most important ideas in the product.

Example:

\`\`\`text

Resume claim

AWS Lambda — Strong

        |

        v

Assessment evidence

AWS Lambda — Moderate

        |

        v

Interpretation

The candidate demonstrated conceptual understanding,

but practical depth was not fully established.

\`\`\`

We should never represent this as:

> "The resume is fake."

The product only reports the evidence it obtained.

**---**# 19. Evidence Confidence**

Confidence should be independent from demonstrated skill.

Example:

\`\`\`text

AWS Lambda

Demonstrated level: Strong

Evidence confidence: Medium

Why?

The candidate gave strong answers to two scenarios,

but the assessment did not directly establish production-scale

experience.

\`\`\`

This is much more defensible than one score.

**---**# 20. Recruiter Evidence Drill-Down**

When a recruiter clicks a skill, they should see the underlying evidence.

Example:

\`\`\`text

\------------------------------------------------------------

AWS Lambda

Resume claim

"Designed and optimized serverless APIs using AWS Lambda."

Demonstrated level

Moderate

Evidence confidence

Medium

\------------------------------------------------------------

QUESTION

Your Lambda-based API begins timing out intermittently as

traffic increases. What would you investigate first?

CANDIDATE ANSWER

"I would check Lambda timeout settings, concurrency,

and the downstream database because concurrent invocations

may increase database connection usage."

EVIDENCE OBSERVED

✓ Understands concurrency can affect downstream systems

✓ Identifies database connections as a scaling concern

△ Did not explain how the connection problem would be diagnosed

△ Did not discuss concurrency controls

ASSESSMENT

Partial practical understanding

\------------------------------------------------------------

\`\`\`

This is where the recruiter gets actual signal.

**---**# 21. Evidence Should Always Trace Back to an Answer**

The recruiter must be able to follow:

\`\`\`text

Skill

  ↓

Evidence

  ↓

Candidate answer

  ↓

Question

  ↓

Verification target

\`\`\`

This creates an internal audit trail.

A recruiter should never have to ask:

> "Where did this rating come from?"

**---**# 22. Candidate Answers Should Be Preserved**

The original candidate answer should be retained exactly as submitted.

The evaluator's summary is supplementary.

The recruiter should always have access to the original response.

This prevents the product from becoming a second-hand interpretation of the candidate.

**---**# 23. Evidence vs Evaluation**

The UI should visually distinguish:

**### Candidate said**

The raw answer.

**### Evidence observed**

What the system identified from it.

**### Interpretation**

What that evidence suggests.

Example:

\`\`\`text

CANDIDATE SAID

"I would use RDS Proxy to help manage connections."

EVIDENCE OBSERVED

Recognizes database connection-management concerns.

INTERPRETATION

Partial evidence of practical Lambda/PostgreSQL understanding.

\`\`\`

This separation is crucial for transparency.

**---**# 24. Interview Focus Section**

Every completed candidate should have:

**# Interview Focus**

This should be one of the most valuable recruiter outputs.

Example:

\`\`\`text

1\. AWS practical depth

Ask the candidate to explain how they would handle

connection exhaustion when Lambda concurrency increases.

2\. PostgreSQL experience

Probe how connection pooling was handled in production.

3\. Java fundamentals

No major gaps observed; use normal interview questions.

\`\`\`

This turns ProofLayer into a bridge to the human interview.

**---**# 25. Interview Question Suggestions**

We should not simply say:

> "Ask about AWS."

Instead provide targeted questions based on observed evidence.

Example:

> "You mentioned RDS Proxy in your verification. Can you describe a production situation where it changed how you managed database connections?"

The recruiter may use the exact suggestion or ask their own question.

**---**# 26. Recruiter Summary vs Evidence View**

The product should have two mental layers.

**## Layer 1 — 30-second summary**

\- overall evidence signal

\- strengths

\- gaps

\- interview focus

**## Layer 2 — Evidence inspection**

\- claim

\- question

\- answer

\- evidence

\- missing evidence

\- confidence

This keeps the primary workflow fast without hiding the reasoning.

**---**# 27. Candidate Pool & Comparison View**

A recruiter will need to work with multiple candidates for the same job.

V1 should provide a **queue-first candidate pool view** rather than requiring the recruiter to open candidates one by one.

Example:

\| Candidate | Review State | Overall Evidence | Core Skills | Key Attention Reason |

\|---|---|---|---|---|

\| A | Strong | Strong | AWS depth | Interview |

\| B | Moderate | Strong Java | PostgreSQL | Review |

\| C | Limited | Basic | Several core gaps | Review |

The system must not encourage ranking candidates solely by an AI number.

The primary purpose of the candidate pool view is **attention management**, not candidate ranking.

Comparison should emphasize **evidence, review state, and explicit reasons for attention**.

**---**# 28. Candidate Detail Header**

Every recruiter report should clearly identify:

\- candidate name

\- job title

\- verification date

\- assessment duration

\- status

\- evidence signal

Example:

\`\`\`text

Maria K.

Java Backend Engineer

Verified Aug 19, 2026 · 7m 14s

STRONG EVIDENCE

\`\`\`

**---**# 29. Recruiter Action Bar**

Recommended V1 actions:

\`\`\`text

[ Interview ]   [ Review ]   [ Do Not Advance ]

\`\`\`

These are recruiter decisions, not ProofLayer's decisions.

The chosen action may optionally be recorded for future product analytics.

**---**# 30. Important: ProofLayer Should Not Force a Recommendation**

The system may say:

> "Evidence is strong."

It should not say:

> "Hire this candidate."

Likewise:

> "Limited evidence of AWS depth"

is acceptable.

> "Reject candidate"

is too strong for the product's role.

**---**# 31. Recruiter Notes**

V1 can optionally provide a notes field:

\`\`\`text

Recruiter notes

____________________________________

____________________________________

\`\`\`

This lets the human preserve contextual information without altering AI evidence.

Recruiter notes must be clearly distinguished from ProofLayer-generated evidence.

**---**# 32. Evidence Categories**

The report should distinguish several useful evidence types.

**### Direct evidence**

The candidate directly demonstrated the competency.

**### Applied evidence**

The candidate applied the concept to a scenario.

**### Diagnostic evidence**

The candidate reasoned through a failure/problem.

**### Trade-off evidence**

The candidate compared approaches and discussed consequences.

**### Resume-only evidence**

Claim exists but was not directly verified.

These categories could be represented internally and exposed selectively in the UI.

**---**# 33. What Recruiters Should See When a Claim Was Not Tested**

Example:

\`\`\`text

Docker

Resume claim: Yes

Verification status: Not assessed

Reason: Lower priority for this role and insufficient time budget.

\`\`\`

This prevents the recruiter from assuming:

> "Docker is missing from the report, therefore the candidate failed Docker."

Not tested does not mean failed.

**---**# 34. Important Status Vocabulary**

Avoid ambiguous labels like:

> "Bad"

> "Failed"

> "Fake"

Use:

\- Demonstrated

\- Partially demonstrated

\- Limited evidence

\- Not verified

\- Not assessed

\- Evidence gap

\- Strong evidence

\- Moderate evidence

\- Insufficient evidence

**---**# 35. Recruiter Report Example**

\`\`\`text

\============================================================

PROOFLAYER VERIFICATION REPORT

Candidate: Maria K.

Role: Java Backend Engineer

Level: Mid-level

Assessment: Completed in 7m 14s

OVERALL EVIDENCE

STRONG

\------------------------------------------------------------

CORE SKILLS

Java               STRONG          HIGH CONFIDENCE

Spring Boot        STRONG          HIGH CONFIDENCE

REST APIs          STRONG          HIGH CONFIDENCE

AWS Lambda         MODERATE        MEDIUM CONFIDENCE

PostgreSQL         LIMITED         LOW CONFIDENCE

\------------------------------------------------------------

STRONGEST EVIDENCE

• Clear Java fundamentals

• Strong REST API reasoning

• Good understanding of dependency injection

• Can explain practical service design decisions

\------------------------------------------------------------

EVIDENCE GAPS

• Limited depth around Lambda concurrency

• Could not fully explain connection-management behavior

• Production PostgreSQL experience remains uncertain

\------------------------------------------------------------

INTERVIEW FOCUS

1\. Probe Lambda + database scaling.

2\. Ask for a concrete production PostgreSQL example.

3\. Explore how the candidate handles downstream failures.

[ Interview ]   [ Review ]   [ Do Not Advance ]

\============================================================

\`\`\`

**---**# 36. Handling Weak Candidates**

A weak result should still be useful.

Example:

\`\`\`text

OVERALL EVIDENCE

LIMITED

What was demonstrated

• Basic Java terminology

• Basic REST understanding

Evidence gaps

• Could not explain dependency injection in practice

• Limited understanding of exception handling

• AWS knowledge remained mostly conceptual

\`\`\`

The recruiter gets a clear picture without the system humiliating the candidate.

**---**# 37. Handling Strong Candidates**

For a strong candidate:

\`\`\`text

OVERALL EVIDENCE

STRONG

Evidence highlights

• Strong Java fundamentals

• Strong Spring understanding

• Practical AWS reasoning

• Clear debugging approach

• Comfortable discussing trade-offs

Interview focus

Validate architecture ownership and system-scale experience.

\`\`\`

The system should recognize where the candidate is already well-supported and avoid generating unnecessary weaknesses.

**---**# 38. Handling Resume Overstatement**

Example:

Resume:

> "Architected highly scalable AWS systems."

Assessment:

\- candidate understands Lambda basics

\- limited architectural reasoning

\- weak discussion of scaling trade-offs

Recruiter report should say:

> **The resume claim indicates strong architectural ownership; the verification produced limited evidence of senior-level architecture reasoning.**

This is stronger and more responsible than calling it fraudulent.

**---**# 39. Handling Resume Understatement**

The reverse is also important.

Candidate may say:

> "Worked with AWS Lambda."

But demonstrate very strong architecture reasoning.

The report may say:

> **Candidate demonstrated stronger practical AWS reasoning than the resume description alone suggests.**

This creates upside for good candidates and prevents ProofLayer from becoming purely a fraud-catching system.

**---**# 40. Recruiter Trust Model**

The system should earn recruiter trust progressively.

\`\`\`text

AI summary

    ↓

Evidence visible

    ↓

Original answer visible

    ↓

Verification target visible

    ↓

Recruiter gains confidence

\`\`\`

The more consequential the conclusion, the easier it should be to inspect its evidence.

**---**# 41. Explainability Requirement**

Every material skill assessment should be explainable through:

\`\`\`text

What was claimed?

What was asked?

What was answered?

What evidence was observed?

What was missing?

Why is confidence high/medium/low?

\`\`\`

The system should not rely on an opaque statement such as:

> "AI score = 71."

**---**# 42. Recruiter Permission Boundaries**

A recruiter should be able to see:

\- candidate details required for hiring

\- resume

\- verification status

\- questions

\- candidate answers

\- evidence

\- AI-generated verification summaries

\- candidate-facing feedback where appropriate

Internal technical prompts or hidden evaluator instructions should never be exposed.

**---**# 43. What the Recruiter Should NOT See**

Do not expose:

\- system prompts

\- chain-of-thought

\- hidden reasoning traces

\- internal model metadata that is irrelevant to hiring

\- sensitive candidate attributes not required for evaluation

\- unsupported claims of cheating

\- hidden candidate-session manipulation

The recruiter should receive **evidence and concise rationale**, not private model reasoning.

**---**# 44. Candidate Data Lifecycle**

Recruiter workflow should conceptually follow:

\`\`\`text

Resume uploaded

      ↓

Claims extracted

      ↓

Verification generated

      ↓

Candidate assessed

      ↓

Answers stored

      ↓

Evidence generated

      ↓

Recruiter reviews

      ↓

Hiring workflow continues

\`\`\`

Retention rules, deletion, export, and production privacy requirements should be defined before real customer deployment.

**---**# 45. Recruiter Notifications**

For V1, keep notifications simple.

Useful events:

\- candidate completed verification

\- verification expired

\- verification failed to complete due to a technical problem

Do not notify recruiters for every candidate interaction.

**---**# 46. Recruiter Dashboard Prioritization**

The dashboard should help recruiters prioritize:

1\. Completed candidates needing review

2\. Strong evidence candidates ready for interview

3\. Candidates with evidence gaps that need human review

4\. Candidates still waiting

The product should not overwhelm recruiters with notifications.

**---**# 47. Candidate Comparison Philosophy**

When multiple candidates are compared, ProofLayer should emphasize:

\- evidence strength

\- core competency coverage

\- verification gaps

\- interview focus

It should avoid creating a single universal leaderboard.

A candidate with stronger evidence in AWS may still be less suitable for a role where Java architecture is more important.

Role relevance must remain central.

**---**# 48. Role-Specific Interpretation**

The same candidate evidence may produce different recruiter views for different roles.

Example:

Candidate knows Kafka very well.

For a Java Backend role where Kafka is optional:

> Useful secondary evidence.

For a Distributed Systems role where Kafka is mandatory:

> Important core evidence.

The report must always be contextual to the job. It should also expose whether the evidence came from spoken video responses, text clarification, behavioral responses, or technical responses.

**---**# 49. Recruiter Journey — Happy Path**

\`\`\`text

Recruiter creates verification

        ↓

Reviews detected requirements

        ↓

Sends candidate invitation

        ↓

Candidate completes in 7 minutes

        ↓

Candidate enters Candidate Review Queue

        ↓

Recruiter sees review state + reason

        ↓

Opens candidate summary

        ↓

30-second summary says:

"Strong overall evidence"

        ↓

Recruiter sees:

Java strong

Spring strong

AWS moderate

        ↓

Clicks AWS

        ↓

Reads candidate answer

        ↓

Sees evidence gap:

Lambda concurrency

        ↓

Uses suggested interview question

        ↓

Selects Interview

\`\`\`

This is the ideal V1 journey.

**---**# 50. Recruiter Journey — Ambiguous Result**

\`\`\`text

Candidate completes

        ↓

Overall: Moderate

        ↓

Recruiter sees:

Strong Java

Strong REST

Unclear AWS

        ↓

Recruiter opens AWS evidence

        ↓

Candidate gave technically plausible answers

but limited practical depth

        ↓

Interview focus suggests:

"Ask for a concrete production incident"

        ↓

Recruiter selects Review

\`\`\`

ProofLayer should make uncertainty useful rather than hiding it.

**---**# 51. Recruiter Journey — Strong Evidence but Resume Is Thin**

\`\`\`text

Resume claims modest experience

        ↓

Candidate gives strong answers

        ↓

ProofLayer reports:

"Evidence exceeds resume description"

        ↓

Recruiter gains a positive signal

        ↓

Interview explores actual ownership

\`\`\`

This prevents the product from becoming purely a filter.

**---**# 52. Recruiter Journey — Weak Evidence**

\`\`\`text

Candidate completes

        ↓

Triage state: NEEDS REVIEW or INSUFFICIENT EVIDENCE

        ↓

Critical skill gaps identified

        ↓

Recruiter inspects answers

        ↓

Recruiter decides whether the role's requirements

allow moving forward

\`\`\`

ProofLayer provides evidence; it does not force a rejection.

**---**# 53. The 30-Second Recruiter Test**

We should consider the following a UX acceptance criterion:

> A recruiter unfamiliar with the candidate should understand the candidate's primary strengths, major evidence gaps, and interview focus within approximately 30–60 seconds of opening the completed report.

If the recruiter must read several pages to understand the outcome, the report has failed its primary job.

**---**# 54. The 3-Click Evidence Test**

Another UX acceptance criterion:

> From the completed candidate summary, the recruiter should reach the original candidate answer behind a questionable skill in no more than approximately three interactions.

Expected path:

\`\`\`text

Candidate report

   ↓

AWS

   ↓

Evidence

   ↓

Original answer

\`\`\`

**---**# 55. Recruiter UI Information Hierarchy**

The hierarchy should be:

\`\`\`text

1\. Candidate + role

        ↓

2\. Overall evidence signal

        ↓

3\. Core skill matrix

        ↓

4\. Strengths / gaps

        ↓

5\. Interview focus

        ↓

6\. Detailed evidence

        ↓

7\. Original answers

\`\`\`

This is intentionally top-down.

**---**# 56. Visual Design Principles**

The recruiter interface should feel:

\- professional

\- calm

\- information-dense but not cluttered

\- credible

\- neutral

\- evidence-oriented

Avoid:

\- gamification

\- giant AI brain graphics

\- excessive animation

\- dramatic "risk" indicators

\- red/green judgments everywhere

\- inflated confidence visuals

The interface should feel closer to a professional hiring tool than an AI demo.

**---**# 57. Color Semantics**

Color should not be the only indicator of status.

Use labels and text in addition to any visual treatment.

Example:

\`\`\`text

STRONG EVIDENCE

MODERATE EVIDENCE

LIMITED EVIDENCE

NOT VERIFIED

\`\`\`

Accessibility should not depend on color alone.

**---**# 58. Report Language**

Preferred language:

\- demonstrated

\- evidence

\- verified

\- partially demonstrated

\- limited evidence

\- not assessed

\- interview focus

\- confidence

Avoid:

\- fake candidate

\- liar

\- cheater

\- bad candidate

\- failed person

\- AI says reject

**---**# 59. V1 Recruiter Capabilities**

The recruiter must be able to:

\- create a verification request

\- provide JD

\- select role level

\- upload candidate resume

\- review detected skills/claims

\- launch verification

\- track candidate status

\- receive completion signal

\- open candidate report

\- review skill evidence

\- inspect original answers

\- view interview focus

\- record a human decision

**---**# 60. V1 Recruiter Capabilities That Are Deferred**

Do not require these for the initial version:

\- ATS integrations

\- bulk CSV candidate upload

\- opaque automated candidate ranking across hundreds of candidates

\- team permissions

\- complex organization hierarchy

\- recruiter collaboration

\- calendar integration

\- automated interview scheduling

\- custom assessment templates

\- large question banks maintained manually

\- benchmark dashboards

\- candidate rediscovery

\- reusable verification passport

Note: a basic **Candidate Review Queue is not deferred**; it is part of V1 because it is required to demonstrate recruiter attention reduction at scale.

More advanced bulk ingestion, ATS integrations, collaboration, and sophisticated comparison workflows can be added after the core workflow is validated.

**---**# 61. Recruiter Dashboard V1 Information Architecture**

\`\`\`text

PROOFLAYER

│

├── Dashboard

│

├── Verifications

│   ├── Active

│   ├── Completed

│   └── Archived

│

├── Candidates

│

└── Settings

\`\`\`

Keep the V1 navigation small.

**---**# 62. Verification Detail Page**

A verification corresponds to a job + candidate context.

The page should contain:

\`\`\`text

Verification

├── Candidate

├── Role

├── Status

├── Assessment summary

├── Skill evidence

├── Candidate answers

├── Interview focus

└── Recruiter action

\`\`\`

**---**# 63. Recruiter Evidence Model**

Conceptually:

\`\`\`text

Candidate

   |

   +---- Resume Claim

   \|          |

   \|          v

   \|     Verification Target

   \|          |

   \|          v

   \|        Question

   \|          |

   \|          v

   \|        Answer

   \|          |

   \|          v

   \|        Evidence

   \|          |

   \|          v

   +---- Skill Assessment

              |

              v

        Interview Focus

\`\`\`

This chain should remain visible in the product architecture even when the UI hides intermediate details.

**---**# 64. Recruiter Report Quality Rules**

A report should never:

1\. provide a conclusion without evidence

2\. call a candidate dishonest without evidence and an appropriate human review process

3\. turn one weak answer into a universal skill failure

4\. treat an unassessed skill as a failed skill

5\. reward verbosity as a proxy for expertise

6\. punish concise but correct responses

7\. infer unrelated personal characteristics

8\. use an opaque score as the primary explanation

**---**# 65. Interview Handoff**

One of ProofLayer's highest-value outputs is the transition from AI verification to human interview.

The handoff should look like:

\`\`\`text

ProofLayer found:

Strong:

Java

REST

Spring

Uncertain:

AWS Lambda

PostgreSQL

Recommended interview probes:

1\. Lambda concurrency + DB connections

2\. Production PostgreSQL troubleshooting

3\. Ownership of architecture decisions

\`\`\`

The technical interviewer can then spend interview time on high-value uncertainty instead of repeating basic questions.

**---**# 66. Recruiter Experience Philosophy**

ProofLayer should make recruiters feel:

> "I know what this candidate demonstrated."

not:

> "The AI gave this candidate an 82, so I guess they are good."

The difference is fundamental.

**---**# 67. North-Star Recruiter Outcome**

The recruiter should leave the report thinking:

> **"I know whether this candidate's claimed skills have enough evidence to justify spending interview time on them, and I know what to investigate next."**

That is the exact value ProofLayer is supposed to provide.

**---**# 68. V1 Acceptance Criteria**

The recruiter journey is considered successful when all of the following are true:

\- Recruiter can create a verification request with JD + role level + resume.

\- ProofLayer shows the recruiter what requirements and claims it extracted.

\- Recruiter can launch the verification without designing questions manually.

\- Candidate completion produces a recruiter-facing report.

\- Recruiter sees a concise evidence summary first.

\- Each major skill assessment can be traced to underlying evidence.

\- Original candidate answers can be inspected.

\- Unverified skills are clearly marked as not assessed rather than failed.

\- Interview focus suggestions are generated from evidence gaps.

\- Recruiter can record a human decision.

\- The interface does not force an automatic hire/reject decision.

\- The report remains understandable without exposing internal AI reasoning traces.

**---**# 69. Product Questions Deferred to Artifact #4**

Artifact #3 intentionally does not finalize:

\- exact evidence scoring formula

\- exact adaptive decision algorithm

\- question-selection algorithm

\- evaluator rubric implementation

\- claim graph schema in technical detail

\- confidence calculation

\- model selection

\- prompt architecture

\- evaluation benchmark

Those belong to:

**# Artifact #4 — Verification Engine Design**

Artifact #4 will define **how ProofLayer converts claims into questions, answers into evidence, and evidence into transparent recruiter triage states.**---**# 70. Locked Recruiter Journey Decisions — V1**

\| Decision | V1 |

\|---|---|

\| Primary user | Recruiter / technical recruiter |

\| Secondary reviewer | Hiring manager / technical lead |

\| Entry point | JD + role level + candidate resume |

\| Question authoring | AI-generated |

\| Recruiter question writing | Not required |

\| Candidate result | Evidence-based verification |

\| Recruiter primary view | 30–60 second summary |

\| Detailed view | Skill → evidence → answer |

\| Score | Not primary |

\| Evidence confidence | Yes |

\| Original answers | Yes |

\| Interview focus | Yes |

\| Human decision | Yes |

\| Automatic hire | No |

\| Automatic rejection | No |

\| Cheating accusation | No |

\| ATS integration | Deferred |

\| Bulk workflows | Deferred |

\| Candidate comparison | Basic only / later |

\| Team collaboration | Deferred |

**---**# 71. Recruiter Journey in One Diagram**

\`\`\`text

                    RECRUITER

                        |

                        v

              +-------------------+

              \| JD + Role + Resume|

              +---------+---------+

                        |

                        v

              +-------------------+

              \| Requirement &     |

              \| Claim Extraction   |

              +---------+---------+

                        |

                        v

              +-------------------+

              \| Verification Plan |

              +---------+---------+

                        |

                        v

              +-------------------+

              \| Candidate          |

              \| Verification       |

              +---------+---------+

                        |

                        v

              +-------------------+

              \| Evidence Engine   |

              +---------+---------+

                        |

                        v

       +------------------------------------+

       \|       RECRUITER REPORT             |

       \|                                    |

       \| Summary                            |

       \| Skill Matrix                       |

       \| Evidence                           |

       \| Interview Focus                    |

       +----------------+-------------------+

                        |

            +-----------+-----------+

            \|           |           |

            v           v           v

        Interview     Review     Do Not Advance

\`\`\`

**---**# 72. Final Recruiter Experience Definition**

ProofLayer's recruiter journey is defined as:

> **A recruiter provides the job context and candidate resume, reviews a lightweight AI-generated verification plan, sends the candidate a short verification experience, then receives an evidence-first report that explains what the candidate demonstrated, where evidence is limited, and what should be explored in the human interview.**

The recruiter should not become an AI operator.

The recruiter should remain a hiring professional who is given **better evidence and better questions**.

**---**# 73. Transition to Artifact #4**

Artifacts #1–#3 now establish:

\`\`\`text

Artifact #1

WHAT ProofLayer is

        ↓

Artifact #2

WHAT the candidate experiences

        ↓

Artifact #3

WHAT the recruiter receives

        ↓

Artifact #4

HOW the verification engine creates the evidence

\`\`\`

Artifact #4 is therefore the technical/product heart of ProofLayer.

It should define:

\- claim graph

\- competency model

\- verification targets

\- question taxonomy

\- question selection

\- adaptive branching

\- evidence extraction

\- evidence rubric

\- confidence model

\- scoring model

\- anti-cheating-by-design mechanisms

\- stopping conditions

\- evaluator architecture

\- AI prompts/interfaces

\- quality controls

\- synthetic test candidates

\- failure modes

\- evaluation metrics

The central question for Artifact #4 will be:

> **How do we reliably turn six or seven short answers into evidence that a recruiter can actually trust?**