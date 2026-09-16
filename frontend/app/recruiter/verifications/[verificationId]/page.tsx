"use client";

import { Suspense, useEffect, useState } from "react";
import { useParams, useSearchParams } from "next/navigation";
import { api } from "@/lib/api";

type Evidence = {
  id: string;
  skillName: string;
  evidenceText: string;
  questionText: string;
  answerText: string;
};

type Report = {
  candidateName: string;
  roleTitle: string;
  overallEvidence: string;
  sessionMode: string;
  strengths: string[];
  gaps: string[];
  interviewFocus: string[];
  skillMatrix: {
    skillName: string;
    resumeClaim: string;
    demonstratedLevel: string;
    confidence: string;
    status: string;
  }[];
  evidence: Evidence[];
  decision?: string;
};

type Triage = {
  state: string;
  attentionSummary: string;
  reasons: {
    reasonCode: string;
    reasonText: string;
    skillName: string | null;
    evidenceIds: string[];
  }[];
};

export default function RecruiterReportPage() {
  return (
    <Suspense fallback={<main><p>Loading report…</p></main>}>
      <RecruiterReportBody />
    </Suspense>
  );
}

function RecruiterReportBody() {
  const params = useParams<{ verificationId: string }>();
  const searchParams = useSearchParams();
  const verificationId = params.verificationId;
  const evidenceId = searchParams.get("evidenceId");
  const [report, setReport] = useState<Report | null>(null);
  const [triage, setTriage] = useState<Triage | null>(null);
  const [selected, setSelected] = useState<Evidence | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [reportPending, setReportPending] = useState(false);
  const recruiterHeaders = { "X-ProofLayer-Actor": "RECRUITER" };

  async function load() {
    setError(null);
    const nextTriage = await api<Triage>(`/api/v1/verifications/${verificationId}/triage`, { headers: recruiterHeaders });
    setTriage(nextTriage);
    try {
      const nextReport = await api<Report>(`/api/v1/verifications/${verificationId}/report`, { headers: recruiterHeaders });
      setReport(nextReport);
      setReportPending(false);
      const highlighted = nextReport.evidence.find((item) => item.id === evidenceId) ?? null;
      setSelected(highlighted);
    } catch (err) {
      setReport(null);
      setSelected(null);
      const message = err instanceof Error ? err.message : "";
      if (message.includes("after the session is completed")) {
        setReportPending(true);
        return;
      }
      throw err;
    }
  }

  useEffect(() => {
    load().catch((err: Error) => setError(err.message));
  }, [verificationId, evidenceId]);

  async function decide(decision: string) {
    setReport(await api<Report>(`/api/v1/verifications/${verificationId}/decision`, {
      method: "POST",
      headers: recruiterHeaders,
      body: JSON.stringify({ decision, notes: "Recorded from recruiter UI" }),
    }));
  }

  return (
    <main>
      <p><a href="/recruiter">Back to jobs</a></p>
      {error ? <p className="error">{error}</p> : null}
      {triage ? (
        <div className="card">
          <h1>Triage</h1>
          <p>{triage.state}</p>
          <p>{triage.attentionSummary}</p>
          <p>This state organizes recruiter attention. It is not a hiring recommendation.</p>
          {triage.reasons.map((reason) => (
            <p key={`${reason.reasonCode}-${reason.skillName}`}>
              {reason.reasonCode}{reason.skillName ? ` · ${reason.skillName}` : ""} — {reason.reasonText}
            </p>
          ))}
        </div>
      ) : null}
      {reportPending ? (
        <div className="card">
          <h2>Evidence report</h2>
          <p>The evidence report is available after the candidate completes verification. Triage above is attention state only, not a hiring decision.</p>
        </div>
      ) : null}
      {report ? (
        <>
          <div className="card">
            <h2>Evidence report</h2>
            <p>{report.candidateName} · {report.roleTitle}</p>
            <p>Overall evidence: {report.overallEvidence}</p>
            <p>Session mode: {report.sessionMode} (mock — no video collected)</p>
            <p>Decision: {report.decision ?? "none"}</p>
            <div className="row">
              <button type="button" onClick={() => decide("INTERVIEW").catch((err: Error) => setError(err.message))}>Interview</button>
              <button type="button" onClick={() => decide("REVIEW").catch((err: Error) => setError(err.message))}>Review</button>
              <button type="button" onClick={() => decide("DO_NOT_ADVANCE").catch((err: Error) => setError(err.message))}>Do not advance</button>
            </div>
          </div>
          <div className="card">
            <h2>Strengths</h2>
            {report.strengths.map((item) => <p key={item}>{item}</p>)}
            <h2>Gaps</h2>
            {report.gaps.map((item) => <p key={item}>{item}</p>)}
          </div>
          <div className="card">
            <h2>Skill matrix</h2>
            {report.skillMatrix.map((row) => (
              <p key={row.skillName}>
                {row.skillName}: claim {row.resumeClaim}; demonstrated {row.demonstratedLevel}; confidence {row.confidence}; {row.status}
              </p>
            ))}
          </div>
          <div className="card">
            <h2>Interview focus</h2>
            {report.interviewFocus.map((item) => <p key={item}>{item}</p>)}
          </div>
          <div className="card">
            <h2>Evidence</h2>
            {report.evidence.map((item) => (
              <p key={item.id}>
                <button type="button" onClick={() => setSelected(item)}>{item.skillName}</button>
                {" — "}
                {item.evidenceText}
              </p>
            ))}
            {selected ? (
              <div>
                <h3>Drill-down</h3>
                <p><strong>Question</strong>: {selected.questionText}</p>
                <p><strong>Candidate answer</strong>: {selected.answerText}</p>
                <p><strong>Evidence</strong>: {selected.evidenceText}</p>
              </div>
            ) : null}
          </div>
        </>
      ) : null}
    </main>
  );
}
