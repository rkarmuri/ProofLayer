#!/usr/bin/env python3
"""Update the progress Word guide with v0.3 recruiter triage."""

from datetime import datetime, timezone

from docx import Document
from docx.oxml import OxmlElement
from docx.text.paragraph import Paragraph

PATH = "docs/progress/ProofLayer_System_and_Progress_Guide.docx"


def set_text(paragraph, text):
    runs = paragraph.runs
    if not runs:
        paragraph.add_run(text)
        return
    runs[0].text = text
    for run in runs[1:]:
        run.text = ""


def insert_after(paragraph, text, style):
    new_el = OxmlElement("w:p")
    paragraph._p.addnext(new_el)
    new_para = Paragraph(new_el, paragraph._parent)
    new_para.style = style
    new_para.add_run(text)
    return new_para


def add_table_row(table, cells):
    row = table.add_row()
    for cell, value in zip(row.cells, cells):
        cell.text = value


def main():
    doc = Document(PATH)
    p = doc.paragraphs

    set_text(
        p[10],
        "The current implementation is intentionally incremental. Tasks 1–3 established "
        "the repository, persistence model, and a mock recruiter → candidate → report loop. "
        "Task 4 hardened backend unit tests (122 tests green against Compose Postgres, including "
        "the vertical-slice path). v0.3 Phase 8A then added deterministic Recruiter Triage: "
        "a queue-first attention layer after evidence, still with no auto-hire or auto-reject. "
        "Real LLM/Ollama remains after triage.",
    )
    set_text(
        p[18],
        "The central architectural rule is simple: the application owns authentication/authorization "
        "boundaries, session state, clocks, question limits, persistence, workflow, hard stops, and "
        "triage state. AI owns interpretation, extraction, generation, evaluation, and summarization. "
        "This prevents the LLM from becoming the application state machine or owning the review queue.",
    )
    set_text(
        p[19],
        "5. What Tasks 1–4.5 Actually Built",
    )
    set_text(
        p[20],
        "6. What Works Today in the Mock Product",
    )
    set_text(
        p[28],
        "Recruiters land on a review queue first (attention state + reasons), then drill into the "
        "evidence report. They can inspect a skill, read the candidate-submitted answer, see interview "
        "focus, and record a human decision. Opening the report before the session is complete still "
        "shows triage; the report itself is withheld until completion.",
    )
    set_text(
        p[30],
        "No real AI, STT, video recording, originality engine, or behavioral AI is in this implementation. "
        "Triage is deterministic rules on persisted assessments and evidence, not a live model.",
    )
    set_text(
        p[33],
        "Figure 3. End-to-end mock flow: fixture intelligence, then deterministic triage, then the recruiter queue and report.",
    )
    set_text(
        p[40],
        "Figure 5. Conceptual relationship view. Flyway V4 now persists triage assessments and reasons. "
        "Later work still adds media, transcript, originality, and behavioral structures.",
    )
    set_text(
        p[48],
        "This means “not assessed” is not “failed,” and confidence is not a probability that the candidate "
        "is telling the truth. v0.3 triage organizes recruiter attention with an explicit review state and "
        "evidence-linked reasons. The recruiter still gets inspectable evidence and interview focus, not an "
        "opaque hire score or leaderboard.",
    )
    set_text(
        p[61],
        "This is intentional. The team has a deterministic application skeleton—including recruiter "
        "triage—before introducing the less predictable AI and media layers.",
    )
    set_text(
        p[68],
        "This guide is based on the ProofLayer Product Requirements, Candidate Journey, Recruiter Journey, "
        "Verification Engine, and Technical Architecture/Build Plan v0.3, plus the Cursor implementation "
        "through Tasks 1–4 and Phase 8A Recruiter Triage (September 2026). Canonical docs live in "
        "docs/artifacts/. Role work is on feature/java-backend-engineer; main/develop currently hold "
        "product overview until a tested role is merged.",
    )

    # Insert triage subsection after the last section-6 bullet (p[30]), last-first.
    anchor = p[30]
    extras = [
        (
            "Heading 2",
            "Recruiter Triage / Attention Management (v0.3 Phase 8A)",
        ),
        (
            "Normal",
            "Canonical specification is now v0.3. Recruiter Triage is attention management: it tells "
            "the recruiter who needs human review and why. It does not replace hiring judgment and "
            "must not emit hire/reject.",
        ),
        (
            "Normal",
            "Rules run after completion artifacts are persisted. They consume skill assessments and "
            "evidence already written to PostgreSQL. FakeAiProvider still supplies fixture assessments; "
            "the model never owns queue state.",
        ),
        (
            "List Bullet",
            "NOT_YET_ASSESSED — invited or created; no session evidence yet.",
        ),
        (
            "List Bullet",
            "INCOMPLETE — the candidate started and has not finished. Incomplete is not a failed skill.",
        ),
        (
            "List Bullet",
            "INSUFFICIENT_EVIDENCE — important requirements were unassessed or skipped. Not an automatic reject.",
        ),
        (
            "List Bullet",
            "NEEDS_REVIEW — an important skill remains unresolved; every row has a reason that cites evidence ids.",
        ),
        (
            "List Bullet",
            "READY_FOR_INTERVIEW_REVIEW — important skills have meaningful coverage. Still not a hiring recommendation.",
        ),
        (
            "List Bullet",
            "APIs: GET /api/v1/jobs/{jobId}/review-queue and GET /api/v1/verifications/{verificationId}/triage. Candidates cannot read queue, triage, report, skill map, or decisions.",
        ),
        (
            "List Bullet",
            "UI: /recruiter/jobs/{jobId} is queue-first; /recruiter/verifications/{id} is triage plus evidence drill-down.",
        ),
    ]
    node = anchor
    for style, text in extras:
        node = insert_after(node, text, style)

    # Locked decisions: add triage row if not already present
    locked = doc.tables[0]
    if not any("Triage" in row.cells[0].text for row in locked.rows):
        add_table_row(
            locked,
            [
                "Recruiter triage",
                "Transparent review state + evidence-linked reasons. Organizes attention; never an auto-hire, auto-reject, or unexplained universal score.",
            ],
        )

    milestones = doc.tables[1]
    milestones.rows[4].cells[0].text = "Task 4 — Backend Test Hardening"
    milestones.rows[4].cells[1].text = "COMPLETE"
    milestones.rows[4].cells[2].text = (
        "Meaningful backend unit tests; JaCoCo C0/C1 reports on ./mvnw test; 122 tests green including "
        "VerticalSliceApiTest. No repository-wide coverage gate."
    )
    add_table_row(
        milestones,
        [
            "Phase 8A — Recruiter Triage",
            "COMPLETE (mock AI)",
            "Flyway V4 triage_assessments/reasons; deterministic TriageRules; review-queue and triage APIs; "
            "queue-first recruiter UI; NOT_ASSESSED ≠ failed; no hire/reject from triage. Canonical spec v0.3.",
        ],
    )

    recruiter = doc.tables[2].rows[1].cells[1]
    recruiter.text = (
        "Creates job → edits Skill Map → adds candidate → launches verification → review queue "
        "(state + reasons) → drills into evidence report → prepares interview → records human decision."
    )

    nxt = doc.tables[3]
    nxt.rows[1].cells[0].text = "Done — Tasks 1–4 + Phase 8A"
    nxt.rows[1].cells[1].text = (
        "Repository, domain, mock E2E, backend tests, and deterministic recruiter triage are in the "
        "Java Backend Engineer feature branch."
    )
    nxt.rows[2].cells[0].text = "Task 5 — Local LLM / Ollama"
    nxt.rows[2].cells[1].text = (
        "Swap FakeAiProvider behind AiProvider. Triage must keep consuming persisted assessments and "
        "evidence so the model never owns the queue."
    )

    doc.core_properties.modified = datetime.now(timezone.utc)
    doc.core_properties.subject = (
        "Visual explanation of ProofLayer architecture, v0.3 recruiter triage, and implementation progress"
    )
    doc.save(PATH)
    print("updated", PATH)


if __name__ == "__main__":
    main()
