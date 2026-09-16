"use client";

import { useEffect, useState } from "react";
import { api } from "@/lib/api";

type Job = { id: string; title: string; roleLevel: string };

export default function RecruiterPage() {
  const [jobs, setJobs] = useState<Job[]>([]);
  const [error, setError] = useState<string | null>(null);

  async function load() {
    setJobs(await api<Job[]>("/api/v1/jobs"));
  }

  useEffect(() => {
    load().catch((err: Error) => setError(err.message));
  }, []);

  async function createDemoJob() {
    setError(null);
    const job = await api<Job>("/api/v1/jobs", {
      method: "POST",
      body: JSON.stringify({
        title: "Java Backend Engineer",
        description: "Mock Java backend role used for the local vertical slice.",
        roleLevel: "MID_LEVEL",
      }),
    });
    window.location.href = `/recruiter/jobs/${job.id}`;
  }

  return (
    <main>
      <h1>Recruiter</h1>
      <p>Create a demo job, then walk the mock verification flow.</p>
      {error ? <p className="error">{error}</p> : null}
      <p>
        <button type="button" onClick={() => createDemoJob().catch((err: Error) => setError(err.message))}>
          Create demo Java backend job
        </button>
      </p>
      <div className="card">
        <h2>Jobs</h2>
        {jobs.length === 0 ? <p>No jobs yet.</p> : null}
        {jobs.map((job) => (
          <p key={job.id}>
            <a href={`/recruiter/jobs/${job.id}`}>{job.title}</a> ({job.roleLevel})
          </p>
        ))}
      </div>
    </main>
  );
}
