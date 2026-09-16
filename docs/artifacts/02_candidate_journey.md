<!-- Canonical v0.3. Source: archive/v0.3. Supersedes docs v1.1 / artifact suites v0.1 and v0.2. Implement from this file, not from archive/v0.1 or archive/v0.2. -->

# ProofLayer — Candidate Journey
## Product Artifact #2 — V1 Candidate Experience Specification
**Product:** ProofLayer  

**Artifact:** #2 — Candidate Journey  

**Version:** v0.3
**Status:** Product design / pre-engineering  

**Primary objective:** Define exactly what a candidate experiences during ProofLayer's 5–10 minute skill verification, what the assessment engine does behind the scenes, and what is intentionally hidden from the candidate.


> **Artifact v0.3 update:** This document incorporates the recruiter-scale triage feedback added to Artifacts #1, #3, #4, and #5. The v0.3 changes below are authoritative and supersede any conflicting earlier statement in this document.

### Product feedback carried into v0.3

- **Video remains required during the active assessment.** Candidate camera presence is required during the active verification; answer video/audio is captured for evidence with explicit consent.
- **Originality resistance remains a first-class requirement.** ProofLayer uses individualized prompts, adaptive follow-ups, bounded answer windows, similarity/repetition checks, and cross-answer consistency signals. It does not promise perfect cheat detection.
- **Behavioral evidence remains part of the short assessment.** Behavioral questions focus on observable professional behavior rather than personality diagnosis.
- **JD/resume grounding remains core.** Questions are based on the role, Skill Map, candidate claims, and evidence collected so far.
- **Recruiter triage occurs after candidate verification.** The candidate experience does not expose recruiter review states, attention reasons, rankings, or hiring decisions. Those belong to the post-assessment recruiter workflow.
- **Candidate feedback remains branded “Glows and Grows.”** The candidate receives learning-oriented feedback rather than a recruiter-facing disposition.
**---**

## 1. Purpose of This Artifact
Artifact #1 defined what ProofLayer is. Artifact #2 defines **how the candidate actually experiences it**.

The candidate should experience a simple interaction:

> **Question → Answer → Continue**

Underneath that simple interface, ProofLayer is continuously doing something more sophisticated:

> **Answer → Evidence extraction → Competency update → Next-best-question decision**

The product should feel conversational, respectful, relevant, and short. The sophistication should live in the verification engine rather than in a complicated UI.

![Candidate journey]\(candidate-journey.png)

**---**

# 2. Candidate Experience Principles
## 2.1 The candidate should feel like they are demonstrating experience, not taking an exam
Preferred framing:

> **Show us what you know.**

Avoid framing such as:

\- exam

\- interrogation

\- proctoring

\- cheating detection

\- lie detection

## 2.2 Minimum candidate effort
Target duration:

**5–10 minutes**

Desired median:

**\~6–7 minutes**

The product must not slowly become a 30–45 minute assessment.

## 2.3 Every question must have a purpose
A question is not included merely because an LLM generated an interesting question. Every question must map to a verification target.

## 2.4 Candidate-specific relevance
Questions should be influenced by:

\- job description

\- role level

\- candidate resume

\- candidate claims

\- previous answers

## 2.5 No fake certainty
The system must not imply that a candidate has been objectively proven “good” or “bad.” It gathers evidence and communicates the strength of that evidence.

## 2.6 Useful feedback is part of the product
The candidate should leave with something useful even when they are not advanced to the next stage.

**---**

# 3. Complete Candidate Journey
\`\`\`text

Invitation

    ↓

Landing page

    ↓

Expectations / AI disclosure

    ↓

Start

    ↓

Baseline question

    ↓

Answer

    ↓

Evidence update

    ↓

Adaptive question

    ↓

Resume-grounded verification

    ↓

Scenario / reasoning

    ↓

Final high-value probe

    ↓

Completion

    ↓

Evidence finalized

    ↓

Candidate feedback


Post-assessment internal workflow
(not shown to candidate)

Final evidence
    ↓
Recruiter triage
    ↓
Candidate Review Queue

\`\`\`

The journey contains three simultaneous flows:

\`\`\`text

Candidate Flow

What the candidate sees

        \+

Assessment Flow

Which question is selected next

        \+

Evidence Flow

What the system is trying to establish

\`\`\`

The candidate should see only the candidate-facing flow.

Recruiter triage and the Candidate Review Queue occur after the candidate session is complete and are not exposed in the candidate UI.

**---**

# 4. Screen 1 — Invitation Landing Page
## Purpose
Set expectations, reduce anxiety, and explain the value of the interaction.

## Candidate sees
\`\`\`text

Technical Skill Verification

This short verification helps the hiring team

understand your technical experience beyond your resume.

Estimated time

5–10 minutes

Format

Short technical questions and scenarios

[ Begin Verification ]

\`\`\`

## Requirements
\- The role title should be visible.

\- Estimated duration should be visible.

\- The experience should be described as short.

\- The CTA should be unambiguous.

\- Avoid displaying an exact number of questions because the assessment is adaptive.

Preferred wording:

> **Approximately 6 questions**

or

> **A short series of technical questions**

## System behavior
Before the session begins, the backend should establish a unique assessment session and associate it with:

\- candidate

\- job

\- role level

\- assessment configuration

\- relevant verification targets

**---**

# 5. Screen 2 — Expectations and Disclosure
## Candidate sees
\`\`\`text

Before you start

• Answer in your own words.

• Some questions may ask you to explain your reasoning.

• Questions may change based on your previous answers.

• You do not need to write long answers.

• Take a moment to think before answering.

This usually takes 5–10 minutes.

[ Start ]

\`\`\`

## AI disclosure
ProofLayer should transparently disclose that AI is used in the verification process.

Recommended wording:

> **AI is used to generate and evaluate parts of this verification. Your responses are reviewed against role-specific technical criteria.**

The exact legal/privacy wording can be refined later for production deployment.

## Why this matters
The candidate is informed that:

\- questions may adapt

\- the evaluation is technical

\- the system uses AI

\- concise answers are sufficient

This makes adaptive behavior feel natural rather than deceptive.

**---**

# 6. Skills Visible to the Candidate
The candidate should know that the verification is based on the role and experience they submitted.

However, the MVP should **not expose the complete internal verification target list**.

Avoid showing:

\`\`\`text

We are testing:

Lambda concurrency

RDS Proxy

Java memory management

PostgreSQL connection pools

...

\`\`\`

That would teach the candidate exactly what the system is trying to verify.

Preferred wording:

> **Questions will be based on the role and the experience you provided.**

**---**

# 7. Question Screen
The question screen is intentionally simple.

![Example question screen]\(question-screen.png)

## Candidate sees
\`\`\`text

Question 3 of approximately 6

You mentioned building REST APIs using Java.

What are the main considerations you would make

when designing an API another service will consume?

[ Your answer... ]

A few concise sentences are enough.

[ Continue ]

\`\`\`

## UI requirements
The screen should include:

\- question

\- answer field

\- concise answer guidance

\- Continue/Submit CTA

\- approximate progress indicator

The screen should not include:

\- live score

\- correctness indicator

\- leaderboard

\- aggressive countdown

\- required candidate webcam presence during the active assessment

\- “cheating detected” messaging

\- irrelevant animations

**---**

# 8. Answer Modality — V1
## Decision
**Video is required for V1.** Candidate responses are primarily spoken/video responses with automatic transcription. Short text input may be used for clarification or structured responses where it materially improves accessibility.

The candidate should be encouraged to answer briefly in their own words.

Suggested guidance:

> **A few concise sentences are enough.**

## Why video-first?
Recruiter feedback indicates that visible candidate presence is important for trust in the assessment. Video is therefore part of the verification signal in V1. The product still avoids invasive surveillance: the camera is used for presence and recorded evidence, not biometric personality judgments.

It keeps the MVP:

\- cheap

\- technically simple

\- easy to test

\- accessible

\- easy to evaluate

\- fast for candidates

Interactive coding can be considered after the core evidence engine is validated. Video and spoken responses are now part of the core V1 experience.

**---**

# 9. Timing Design
## V1 decision
Do **not** use a large visible countdown timer.

A hard timer such as:

> **00:27 remaining**

can introduce unnecessary anxiety and may measure typing speed rather than knowledge.

Instead:

\- track elapsed time internally

\- display the expected assessment duration

\- use the global time budget inside the assessment engine

The system should know approximately how long the candidate has spent, but the UI should remain calm.

**---**

# 10. Answer Submission
Before submission, candidates may edit their answer.

Once they click **Continue**, the submitted answer becomes the official response for that question.

The backend should persist at least:

\- question ID

\- assessment session ID

\- submitted text

\- timestamp

\- question version

\- sequence number

The answer must remain immutable as an assessment artifact.

**---**

# 11. Question 1 — Baseline Question
The first question should establish baseline technical understanding.

It should be:

\- relevant to the role

\- approachable

\- technically meaningful

\- easy enough to reduce initial anxiety

Example:

> **What problem does dependency injection solve in a Java application?**

The first question should not normally begin with an obscure edge case or senior-level architecture problem.

## Hidden purpose
The baseline question establishes an initial evidence state:

\`\`\`text

Strong

Partial

Weak

Ambiguous

No evidence

\`\`\`

That state influences the next question.

**---**

# 12. Adaptive Questioning
The defining behavior of ProofLayer is that the next question may depend on the previous answer.

![Adaptive question loop]\(adaptive-loop.png)

Conceptually:

\`\`\`text

Question

   ↓

Candidate answer

   ↓

Evidence extraction

   ↓

Competency update

   ↓

Next-best-question decision

\`\`\`

After every meaningful response, the system should decide whether it should:

1\. probe this skill further

2\. mark the skill sufficiently verified

3\. clarify ambiguity

4\. move to another high-value skill

5\. finish the assessment

**---**

# 13. Strong Answer Branch
Example answer:

> Dependency injection allows objects to receive their dependencies instead of constructing them themselves, reducing coupling and making it easier to substitute mocks during testing.

The system should recognize this as relatively strong conceptual evidence.

Rather than asking three more basic questions about dependency injection, it should:

\`\`\`text

Strong evidence

      ↓

Mark competency sufficiently covered

      ↓

Move to next high-value verification target

\`\`\`

**Expertise should reduce candidate effort.**

**---**

# 14. Weak Answer Branch
Example:

> Dependency injection is when Spring automatically creates objects.

This indicates an incomplete or potentially confused understanding.

The system should not immediately classify the candidate as weak. Instead it should ask a targeted follow-up.

Example:

> **Suppose a service creates its database repository directly instead of receiving it as a dependency. What problem could that create when unit testing the service?**

The purpose is to determine whether the candidate can demonstrate understanding when given a practical framing.

**---**

# 15. Ambiguous Answer Branch
Example:

> It helps with scalability and maintainability.

This contains plausible language but weak evidence.

ProofLayer should request specificity:

> **Can you give one concrete example of how dependency injection would make a service easier to test?**

The system is converting vague language into evidence.

**---**

# 16. Resume-Grounded Verification
This is one of the strongest parts of the candidate journey.

Example resume claim:

> **Implemented secure S3 uploads using pre-signed URLs.**

ProofLayer can ask:

> **You mentioned using pre-signed URLs for S3 uploads. What problem were they solving in your implementation?**

Then, based on the response:

> **What controls would you consider to prevent an attacker from misusing a pre-signed URL?**

This converts:

\`\`\`text

Resume claim

      ↓

Understanding

      ↓

Practical reasoning

      ↓

Evidence confidence

\`\`\`

It is significantly stronger than asking the generic question:

> “What is a pre-signed URL?”

**---**

# 17. Scenario Questions
Scenario questions should test practical engineering reasoning.

Example:

> **Your Lambda-based API starts failing intermittently as traffic increases. What would you investigate first?**

The evaluator looks for reasoning rather than one magic keyword.

Possible evidence targets may include:

\- concurrency

\- timeouts

\- downstream capacity

\- connection limits

\- retry behavior

\- observability

The candidate does not need to mention every possible concept for the answer to be useful.

**---**

# 18. Cross-Skill Questions
Cross-skill questions are especially valuable because they allow ProofLayer to gather more evidence per minute.

Example:

\`\`\`text

Lambda

   \+

PostgreSQL

   \+

REST API

\`\`\`

Question:

> **Your Lambda-based API writes to PostgreSQL. Traffic suddenly increases tenfold. What could happen at the database layer, and what would you investigate?**

This can simultaneously probe:

\- Lambda concurrency

\- database connections

\- pooling

\- scalability

\- troubleshooting

\- system reasoning

This is exactly the type of question that supports the “maximum evidence per minute” principle.

**---**

# 19. Question Type Mix
A typical six-question assessment may contain:

\| Position | Type | Purpose |

\|---|---|---|

\| 1 | Fundamental | Establish baseline |

\| 2 | Application | Apply knowledge |

\| 3 | Resume-grounded | Verify a claimed skill |

\| 4 | Scenario | Test practical reasoning |

\| 5 | Adaptive follow-up | Close an evidence gap |

\| 6 | Cross-skill / synthesis | Assess engineering judgment |

The exact sequence is not fixed.

The verification engine should optimize it dynamically.

**---**

# 20. Difficulty Adaptation
Difficulty should depend on:

\`\`\`text

Role level

\+

Claim importance

\+

Previous evidence

\+

Candidate performance

\`\`\`

A senior candidate should not automatically receive difficult trivia simply because the role is senior.

Likewise, a candidate who demonstrates excellent knowledge should not be forced through unnecessary basic questions.

## Principle
> **Difficulty should reflect the evidence we need, not punishment for previous answers.**

**---**

# 21. Progress Indicator
Because the question count is adaptive, the UI should avoid misleading precision.

Prefer:

> **Verification progress**

or:

> **About halfway through**

A simple visual indicator such as:

\`\`\`text

● ● ● ○ ○

\`\`\`

can communicate progress without implying a fixed six-question test.

**---**

# 22. Candidate Control
Candidates should be allowed to:

\- edit an answer before submission

\- pause briefly to think

\- indicate uncertainty

\- use a limited Skip action

They should not be forced to fabricate an answer.

**---**

# 23. “I Don't Know”
ProofLayer should explicitly permit responses such as:

> **I'm not sure.**

This is useful evidence.

The evaluator should distinguish:

\`\`\`text

Honest uncertainty

≠

Incorrect confident answer

\`\`\`

The first can reflect healthy self-awareness. The second can indicate a stronger misconception.

**---**

# 24. Skip
A limited Skip action can be supported in V1.

Internally:

\`\`\`text

Skip

≠

Incorrect

Skip

≠

Zero

Skip

\=

No evidence obtained

\`\`\`

This is important for fair interpretation.

A candidate who does not know a specific technology should not automatically be treated the same as a candidate who provides an incorrect technical explanation.

**---**

# 25. No Immediate Correctness Feedback
After submission, the candidate should **not** see:

\- Correct / Incorrect

\- score

\- confidence

\- skill percentage

\- “Excellent”

\- “Weak answer”

The candidate should simply move forward.

Why?

Immediate feedback would reveal what the system is looking for and could cause later responses to become artificially optimized.

**---**

# 26. No Gotcha Questions
ProofLayer should avoid questions that depend primarily on obscure trivia, syntax memorization, or intentionally confusing wording.

We are trying to measure:

\- understanding

\- application

\- reasoning

\- troubleshooting

\- trade-offs

not:

\- memorization of obscure facts

\- ability to guess what the examiner wants

**---**

# 27. Candidate Use of External AI
ProofLayer should assume that a candidate **may** use another tool.

The product should not depend on browser lockdown or cheating detection.

Instead it should use:

\- resume-specific prompts

\- adaptive follow-ups

\- scenario variation

\- reasoning questions

\- consistency checks

\- practical examples

If a candidate submits a polished generic answer, ProofLayer should seek additional evidence.

Example:

\`\`\`text

Generic answer

      ↓

“Why?”

      ↓

“Give a concrete example.”

      ↓

“What trade-off did you make?”

\`\`\`

The goal is **capability verification**, not AI policing.

**---**

# 28. Candidate Questions / Clarifications
Candidates should be able to request limited clarification without receiving the hidden competency target.

Example candidate request:

> “What do you mean by downstream system?”

Allowed response:

> “The service or system your application depends on when processing the request.”

Disallowed response:

> “We're testing whether you understand database connection exhaustion.”

The clarification mechanism should explain wording, not reveal the rubric.

**---**

# 29. Handling Resume Contradictions
Suppose the resume says:

> “Designed highly scalable AWS architectures.”

But the candidate consistently demonstrates only basic AWS knowledge.

The system should not confront the candidate with:

> “Your resume says you are an expert.”

Instead, it should continue gathering evidence naturally.

Internal result:

> **Claim substantially stronger than demonstrated evidence.**

This is more precise and less accusatory.

**---**

# 30. Assessment End Conditions
The assessment does not need to reach a fixed number of questions.

It may finish when:

### A. Sufficient evidence exists
High-priority competencies have enough support.

### B. Time budget is nearly exhausted
The system should prioritize the most valuable remaining probe.

### C. Remaining claims have low verification value
Further questions would not materially improve the result.

### D. The evidence ceiling is reached
The system has gathered enough evidence to conclude that the remaining claims cannot be meaningfully established within the short assessment.

**---**

# 31. Final Question
The final question should have high information value.

Avoid:

> “Is there anything else you'd like to tell us?”

Prefer:

> **Given the system you described, what would you change first if traffic suddenly increased tenfold?**

The final question should ideally test:

\- synthesis

\- prioritization

\- trade-offs

\- practical judgment

**---**

# 32. Completion Screen
Candidate sees:

\`\`\`text

Verification complete

Thank you for taking the time to complete the

technical verification.

Your responses have been submitted successfully.

You'll receive feedback on what you demonstrated

and areas you may want to strengthen.

[ View My Feedback ]

\`\`\`

The completion page should be calm and positive.

It should not display a hiring outcome unless the hiring workflow explicitly allows it later.

## Hidden post-completion system behavior

After completion, ProofLayer finalizes the assessment evidence and makes that evidence available to the recruiter workflow.

Conceptually:

```text
Candidate completes
        ↓
Evidence finalized
        ↓
Triage state generated
        ↓
Candidate enters recruiter review queue
```

None of these recruiter-facing states should be displayed to the candidate.

**---**

# 32A. Behavioral Verification
A short assessment should include **1–2 behavioral questions**, weighted according to the role.

The purpose is not to decide whether someone is “arrogant,” “nice,” or has a particular personality. Instead, ProofLayer gathers evidence of observable professional behaviors such as:

\- ownership of mistakes

\- handling disagreement

\- collaboration

\- receiving or seeking feedback

\- learning from failure

\- communicating trade-offs

\- responsible decision-making

Behavioral questions should be grounded in the candidate’s claimed experience where possible.

Example:

> “Tell us about a technical decision you made that turned out to be wrong. What did you do after you realized it?”

Strong evidence should come from concrete actions, reflection, accountability, and learning rather than polished self-description.

# 32B. Video and Originality Signals
The candidate keeps their webcam enabled during the active assessment. ProofLayer may record answer segments and assessment-session video according to the product’s retention policy and recruiter/customer configuration.

The system may detect and record operational signals such as:

\- camera disconnected

\- microphone disconnected

\- answer submission timing

\- repeated or near-identical answers

\- transcript similarity across candidates

\- abrupt answer-style changes

\- unsupported claims exposed by follow-up questions

These are **signals for evidence review**, not automatic accusations of cheating.

The product must not infer dishonesty merely from eye movement, gaze direction, facial expression, accent, appearance, or other biometric/appearance characteristics.

# 33. Candidate Feedback — Glows and Grows
Candidate feedback is a core feature, branded **Glows and Grows**.

## Example
\`\`\`text

YOUR SKILL SNAPSHOT

Java              Strong

REST APIs         Strong

AWS               Moderate

PostgreSQL        Developing

\----------------------------------

You demonstrated strong understanding of:

REST API design and dependency management.

You could strengthen:

AWS concurrency and database connection management.

Suggested topics:

• Lambda concurrency

• RDS Proxy

• Connection pooling

\`\`\`

The feedback should emphasize learning rather than hiring judgment.

**---**

# 34. Candidate Feedback — What They Should Not See
The candidate should not see:

\- recruiter comments

\- interviewer notes

\- hiring recommendation

\- internal claim priority

\- hidden evaluation rubric

\- internal confidence thresholds

\- “suspicious” flags

\- system prompts

\- other candidates

The candidate report is a **learning-oriented summary**.

**---**

# 35. Candidate Journey vs. Hidden Engine
\| Candidate sees | ProofLayer does internally |

\|---|---|

\| Question | Selects verification target |

\| Answer field | Captures immutable answer |

\| Continue | Updates evidence state |

\| Next question | Chooses next-best question |

\| Progress | Tracks time and coverage |

\| Completion | Finalizes evidence model |

\| Feedback | Generates learning summary |

This separation is intentional.

**---**

# 36. Internal State After Every Answer
After each answer, the engine should conceptually update:

\`\`\`text

Candidate answer

       ↓

Evidence extraction

       ↓

Competency state update

       ↓

Claim confidence update

       ↓

Remaining verification gaps

       ↓

Time remaining

       ↓

Next-best-question decision

\`\`\`

The system should not simply call:

> “Generate another question.”

It should instead decide:

> **“What evidence is most valuable to obtain next?”**

Only then should a question be generated.

**---**

# 37. Three-Layer Assessment Logic
ProofLayer candidate experience should ultimately be powered by three conceptual layers.

## Layer 1 — Evidence State
What has the candidate demonstrated so far?

## Layer 2 — Verification Planner
What important uncertainty remains?

## Layer 3 — Question Generator
What is the clearest candidate-facing question that will reduce that uncertainty?

This is stronger than using one LLM prompt to decide everything.

**---**

# 38. Why We Separate Planner and Generator
Suppose the system knows:

> “We need better evidence of the candidate's understanding of Lambda concurrency.”

The planner determines the objective.

The generator determines the wording.

That gives us:

\`\`\`text

Verification objective

        ↓

Question generation

\`\`\`

Rather than:

\`\`\`text

LLM: “Ask another question.”

\`\`\`

This will be important when we later test and control AI behavior.

**---**

# 39. Candidate Emotional Journey
The intended emotional progression is:

### Stage 1 — Confidence
> “This seems manageable.”

### Stage 2 — Engagement
> “These questions actually relate to my experience.”

### Stage 3 — Value
> “I learned something useful from this.”

The candidate should not leave feeling:

> “I was tricked by an AI test.”

**---**

# 40. Candidate Trust Contract
ProofLayer implicitly makes four promises to candidates:

1\. **We will respect your time.**

2\. **We will ask relevant questions.**

3\. **We will not pretend we can detect every instance of cheating.**

4\. **We will give you useful feedback on what you demonstrated.**

These promises should influence UX, product copy, and technical design.

**---**

# 41. V1 Candidate Experience — Locked Decisions
\| Decision | V1 |

\|---|---|

\| Primary modality | Video + spoken response |

\| Duration | 5–10 minutes |

\| Typical questions | \~6–8 |

\| Question style | Adaptive |

\| Resume-aware | Yes |

\| Job-aware | Yes |

\| Role-level-aware | Yes |

\| Visible countdown | No |

\| Progress indicator | Yes, approximate |

\| Immediate correctness | No |

\| Candidate feedback | Yes |

\| AI disclosure | Yes |

\| Skip | Limited |

\| “I don't know” | Allowed |

\| Webcam | Required during active assessment |

\| Screen monitoring | No |

\| Browser lockdown | No |

\| Interactive coding | No |

\| Voice | Yes — spoken/video responses are the default V1 answer modality |

\| Video | Yes |

\| Candidate hiring decision | No |

**---**

# 42. Candidate Journey Non-Goals
Artifact #2 does not design:

\- recruiter dashboards

\- recruiter scoring dashboards

\- candidate comparison

\- ATS integration

\- technical interviewer workflows

\- billing

\- enterprise administration

\- portable verification passports

\- real-time live interviewer/video sessions

\- coding environments

\- anti-cheating surveillance
- recruiter triage or candidate queue state
- recruiter ranking or disposition

Those belong to later artifacts or the post-assessment recruiter workflow.

**---**

# 43. Future Candidate Experience Possibilities
After the core video-assisted experience is validated, potential extensions include:

\- voice-based answers

\- live technical conversation

\- code snippets

\- interactive debugging

\- multimodal technical scenarios

\- candidate verification history

\- reusable verified skills profile

\- candidate-controlled portable verification passport

These should remain separate from the MVP until the text verification model proves effective.

**---**

# 44. Core Candidate Journey In One Sentence
> **ProofLayer should feel like a calm 5–10 minute technical conversation in which each answer naturally leads to the next relevant question, while the underlying engine gathers evidence about the skills that matter most for the role. Recruiter triage happens after the candidate experience and remains invisible to the candidate.**

**---**

# 45. Artifact #2 Definition of Done
Artifact #2 is complete when the product team can answer every one of these questions without guessing:

\- What does the candidate see first?

\- What does the candidate see before beginning?

\- What is disclosed about AI?

\- What does each question screen contain?

\- Can the candidate edit answers?

\- Can the candidate skip?

\- What happens when the answer is strong?

\- What happens when it is weak?

\- What happens when it is ambiguous?

\- How does the system choose the next question?

\- How does resume-specific verification work?

\- How do scenario questions work?

\- How is progress displayed?

\- What happens when the assessment is complete?

\- What feedback does the candidate receive?

\- What information is kept hidden?

\- What happens if the candidate uses an external LLM?

\- What does the product explicitly refuse to claim?

At this point, the candidate journey is sufficiently defined to move into the recruiter-facing experience.


**---

# 46. Post-Assessment Triage Boundary

Artifact #2 defines only the candidate-facing experience.

After the candidate completes the verification, the system continues with an internal recruiter-facing workflow:

```text
Candidate completes
        ↓
Evidence finalized
        ↓
Recruiter triage
        ↓
Candidate Review Queue
        ↓
Human recruiter review
```

The candidate should not see:

- `NEEDS_REVIEW`
- `READY_FOR_INTERVIEW_REVIEW`
- `INSUFFICIENT_EVIDENCE`
- `INCOMPLETE`
- `NOT_YET_ASSESSED`
- recruiter attention reasons
- recruiter notes
- recruiter decisions
- candidate ranking or leaderboard position

The candidate receives only their learning-oriented **Glows and Grows** feedback and any product-approved completion messaging.

This separation prevents the candidate experience from becoming coupled to recruiter workflow logic.

**---**

# 47. Transition to Artifact #3
Artifact #2 defines what **enters** the evidence engine: the candidate's responses.

Artifact #3 will define what **comes out** for the recruiter.

The bridge is:

\`\`\`text

Candidate

   ↓

Answers

   ↓

Evidence

   ↓

Skill verification

   ↓

Triage state

   ↓

Candidate Review Queue

   ↓

Recruiter report

\`\`\`

The next artifact should therefore define the recruiter experience **screen by screen**, with particular attention to one central requirement:

> **A recruiter should be able to identify which candidates require attention, understand why, and then drill into the evidence when something needs investigation.**
