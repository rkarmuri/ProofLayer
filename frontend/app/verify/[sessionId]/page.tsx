"use client";

import { useEffect, useState } from "react";
import { useParams } from "next/navigation";
import { api } from "@/lib/api";

type Session = { status: string; sessionMode: string; mockNotice: string };
type Question = {
  id: string | null;
  text: string | null;
  sequence: number;
  totalQuestions: number;
  sessionComplete: boolean;
};
type Feedback = { glows: string[]; grows: string[] };

export default function CandidateSessionPage() {
  const params = useParams<{ sessionId: string }>();
  const sessionId = params.sessionId;
  const headers = { "X-ProofLayer-Session-Id": sessionId };
  const [step, setStep] = useState<"landing" | "consent" | "ready" | "question" | "done">("landing");
  const [session, setSession] = useState<Session | null>(null);
  const [question, setQuestion] = useState<Question | null>(null);
  const [answer, setAnswer] = useState("");
  const [feedback, setFeedback] = useState<Feedback | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api<Session>(`/api/v1/sessions/${sessionId}`, { headers })
      .then(setSession)
      .catch((err: Error) => setError(err.message));
  }, [sessionId]);

  async function consent() {
    await api(`/api/v1/sessions/${sessionId}/consent`, { method: "POST", headers });
    setStep("ready");
  }

  async function start() {
    await api(`/api/v1/sessions/${sessionId}/start`, { method: "POST", headers });
    setQuestion(await api<Question>(`/api/v1/sessions/${sessionId}/current-question`, { headers }));
    setStep("question");
  }

  async function submit() {
    await api(`/api/v1/sessions/${sessionId}/answers`, {
      method: "POST",
      headers,
      body: JSON.stringify({ answerText: answer, durationSeconds: 30 }),
    });
    setAnswer("");
    const current = await api<Question>(`/api/v1/sessions/${sessionId}/current-question`, { headers });
    if (current.sessionComplete) {
      await api(`/api/v1/sessions/${sessionId}/complete`, { method: "POST", headers });
      setFeedback(await api<Feedback>(`/api/v1/sessions/${sessionId}/feedback`, { headers }));
      setStep("done");
    } else {
      setQuestion(current);
    }
  }

  return (
    <main>
      <div className="mock-banner">
        Development mock: camera is not requested and no video evidence is collected. Session mode remains VIDEO_EVIDENCE_LIMITED.
      </div>
      {error ? <p className="error">{error}</p> : null}
      {step === "landing" ? (
        <div className="card">
          <h1>Verification session</h1>
          <p>{session?.mockNotice}</p>
          <p>This is a short typed mock of the candidate session.</p>
          <button type="button" onClick={() => setStep("consent")}>Continue</button>
        </div>
      ) : null}
      {step === "consent" ? (
        <div className="card">
          <h2>Consent</h2>
          <p>You agree to complete this mock skill verification. No camera permission is requested in this task.</p>
          <button type="button" onClick={() => consent().catch((err: Error) => setError(err.message))}>I consent</button>
        </div>
      ) : null}
      {step === "ready" ? (
        <div className="card">
          <h2>Device check (mock)</h2>
          <p>No microphone or camera check is performed.</p>
          <button type="button" onClick={() => start().catch((err: Error) => setError(err.message))}>Start session</button>
        </div>
      ) : null}
      {step === "question" && question ? (
        <div className="card">
          <h2>Question {question.sequence} of {question.totalQuestions}</h2>
          <p>{question.text}</p>
          <textarea value={answer} onChange={(event) => setAnswer(event.target.value)} />
          <p>
            <button type="button" onClick={() => submit().catch((err: Error) => setError(err.message))}>
              Submit typed answer
            </button>
          </p>
        </div>
      ) : null}
      {step === "done" && feedback ? (
        <div className="card">
          <h2>Glows and Grows</h2>
          <h3>Glows</h3>
          {feedback.glows.map((item) => <p key={item}>{item}</p>)}
          <h3>Grows</h3>
          {feedback.grows.map((item) => <p key={item}>{item}</p>)}
        </div>
      ) : null}
    </main>
  );
}
