"use client";

import { useEffect, useState } from "react";
import { useParams } from "next/navigation";
import { api } from "@/lib/api";

type SkillItem = {
  id: string;
  skillName: string;
  verificationPriority: string;
  requiredOrPreferred: string;
};
type Candidate = { id: string; name: string; email: string };
type Resume = { id: string };
type Verification = { id: string; sessionId: string; status: string };
type TriageReason = {
  reasonCode: string;
  reasonText: string;
  skillName: string | null;
  severity: string;
  evidenceIds: string[];
  answerIds: string[];
};
type TriageRow = {
  verificationId: string;
  candidateName: string;
  candidateId: string;
  state: string;
  attentionSummary: string;
  confidence: string;
  triageVersion: string;
  reasons: TriageReason[];
};

const recruiterHeaders = { "X-ProofLayer-Actor": "RECRUITER" };

export default function RecruiterJobPage() {
  const params = useParams<{ jobId: string }>();
  const jobId = params.jobId;
  const [job, setJob] = useState<{ title: string; description: string; roleLevel: string } | null>(null);
  const [skills, setSkills] = useState<SkillItem[]>([]);
  const [candidates, setCandidates] = useState<Candidate[]>([]);
  const [queue, setQueue] = useState<TriageRow[]>([]);
  const [filter, setFilter] = useState<string>("");
  const [name, setName] = useState("Demo Candidate");
  const [email, setEmail] = useState(`candidate+${Date.now()}@example.com`);
  const [verification, setVerification] = useState<Verification | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function load() {
    setJob(await api(`/api/v1/jobs/${jobId}`));
    const skillMap = await api<{ items: SkillItem[] }>(`/api/v1/jobs/${jobId}/skill-map`);
    setSkills(skillMap.items);
    setCandidates(await api<Candidate[]>(`/api/v1/jobs/${jobId}/candidates`));
    const path = filter
      ? `/api/v1/jobs/${jobId}/review-queue?state=${filter}`
      : `/api/v1/jobs/${jobId}/review-queue`;
    setQueue(await api<TriageRow[]>(path, { headers: recruiterHeaders }));
  }

  useEffect(() => {
    load().catch((err: Error) => setError(err.message));
  }, [jobId, filter]);

  async function analyze() {
    const skillMap = await api<{ items: SkillItem[] }>(`/api/v1/jobs/${jobId}/analyze`, { method: "POST" });
    setSkills(skillMap.items);
  }

  async function bumpPriority(item: SkillItem) {
    const next = item.verificationPriority === "HIGH" ? "MEDIUM" : "HIGH";
    const skillMap = await api<{ items: SkillItem[] }>(`/api/v1/jobs/${jobId}/skill-map`, {
      method: "PATCH",
      body: JSON.stringify({ items: [{ id: item.id, verificationPriority: next }] }),
    });
    setSkills(skillMap.items);
  }

  async function addCandidate() {
    const candidate = await api<Candidate>(`/api/v1/jobs/${jobId}/candidates`, {
      method: "POST",
      body: JSON.stringify({ name, email }),
    });
    const resume = await api<Resume>(`/api/v1/jobs/${jobId}/candidates/${candidate.id}/resume`, { method: "POST" });
    const created = await api<Verification>("/api/v1/verifications", {
      method: "POST",
      body: JSON.stringify({ jobId, candidateId: candidate.id, resumeId: resume.id }),
    });
    const invited = await api<Verification>(`/api/v1/verifications/${created.id}/invite`, { method: "POST" });
    setVerification(invited);
    await load();
  }

  return (
    <main>
      <p><a href="/recruiter">Back</a></p>
      {error ? <p className="error">{error}</p> : null}
      {job ? (
        <div className="card">
          <h1>{job.title}</h1>
          <p>{job.roleLevel}</p>
          <p>{job.description}</p>
        </div>
      ) : null}
      <div className="card">
        <h2>Review queue</h2>
        <p>Triage organizes attention. It is not a hire or reject decision.</p>
        <div className="row">
          <button type="button" onClick={() => setFilter("")}>All</button>
          <button type="button" onClick={() => setFilter("NEEDS_REVIEW")}>Needs review</button>
          <button type="button" onClick={() => setFilter("READY_FOR_INTERVIEW_REVIEW")}>Ready for interview review</button>
          <button type="button" onClick={() => setFilter("INSUFFICIENT_EVIDENCE")}>Insufficient evidence</button>
          <button type="button" onClick={() => setFilter("INCOMPLETE")}>Incomplete</button>
          <button type="button" onClick={() => setFilter("NOT_YET_ASSESSED")}>Not yet assessed</button>
        </div>
        {queue.length === 0 ? <p>No candidates in this queue.</p> : null}
        {queue.map((row) => (
          <div key={row.verificationId} className="card">
            <p>
              <strong>{row.candidateName}</strong> — {row.state}
            </p>
            <p>{row.attentionSummary}</p>
            <p>Confidence: {row.confidence} · {row.triageVersion}</p>
            {row.reasons.map((reason) => (
              <p key={`${row.verificationId}-${reason.reasonCode}-${reason.skillName}`}>
                {reason.severity} · {reason.reasonCode}
                {reason.skillName ? ` · ${reason.skillName}` : ""} — {reason.reasonText}
                {reason.evidenceIds.length > 0 ? (
                  <>
                    {" "}
                    {reason.evidenceIds.map((evidenceId) => (
                      <a
                        key={evidenceId}
                        href={`/recruiter/verifications/${row.verificationId}?evidenceId=${evidenceId}`}
                      >
                        Evidence {evidenceId.slice(0, 8)}
                      </a>
                    ))}
                  </>
                ) : null}
              </p>
            ))}
            <p>
              <a href={`/recruiter/verifications/${row.verificationId}`}>Open evidence report</a>
            </p>
          </div>
        ))}
      </div>
      <div className="card">
        <h2>Skill map</h2>
        <button type="button" onClick={() => analyze().catch((err: Error) => setError(err.message))}>
          Generate mock skill map
        </button>
        {skills.map((item) => (
          <p key={item.id}>
            {item.skillName} — {item.requiredOrPreferred} — priority {item.verificationPriority}{" "}
            <button type="button" onClick={() => bumpPriority(item).catch((err: Error) => setError(err.message))}>
              Toggle priority
            </button>
          </p>
        ))}
      </div>
      <div className="card">
        <h2>Candidate</h2>
        <label>Name</label>
        <input value={name} onChange={(event) => setName(event.target.value)} />
        <label>Email</label>
        <input value={email} onChange={(event) => setEmail(event.target.value)} />
        <p>
          <button type="button" onClick={() => addCandidate().catch((err: Error) => setError(err.message))}>
            Add candidate, attach mock resume, create and invite verification
          </button>
        </p>
        {candidates.map((candidate) => (
          <p key={candidate.id}>{candidate.name} ({candidate.email})</p>
        ))}
        {verification ? (
          <p>
            Session: <a href={`/verify/${verification.sessionId}`}>{verification.sessionId}</a>
          </p>
        ) : null}
      </div>
    </main>
  );
}
