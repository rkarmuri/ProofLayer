package com.prooflayer.support;

import com.prooflayer.candidate.domain.Candidate;
import com.prooflayer.evaluation.domain.DemonstratedLevel;
import com.prooflayer.evaluation.domain.EvidenceConfidence;
import com.prooflayer.evaluation.domain.SkillAssessment;
import com.prooflayer.evaluation.domain.SkillAssessmentStatus;
import com.prooflayer.evidence.domain.Evidence;
import com.prooflayer.evidence.domain.EvidenceStrength;
import com.prooflayer.evidence.domain.EvidenceType;
import com.prooflayer.job.domain.Job;
import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.resume.domain.Resume;
import com.prooflayer.skillmap.domain.Importance;
import com.prooflayer.skillmap.domain.RequiredOrPreferred;
import com.prooflayer.skillmap.domain.SkillMapItem;
import com.prooflayer.skillmap.domain.VerificationPriority;
import com.prooflayer.verification.domain.Answer;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import com.prooflayer.verification.domain.Question;
import com.prooflayer.verification.domain.QuestionType;
import com.prooflayer.verification.domain.SessionMode;
import com.prooflayer.verification.domain.VerificationRequest;
import com.prooflayer.verification.domain.VerificationRequestStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Instant;
import java.util.UUID;

public final class Entities {

    private Entities() {
    }

    public static <T> T withId(T entity, UUID id) {
        ReflectionTestUtils.setField(entity, "id", id);
        return entity;
    }

    public static Job job() {
        return withId(new Job("Java Backend Engineer", "Build APIs", RoleLevel.MID_LEVEL), UUID.randomUUID());
    }

    public static Candidate candidate() {
        return withId(new Candidate("Demo Candidate", "demo@example.com"), UUID.randomUUID());
    }

    public static Resume resume(Candidate candidate) {
        return withId(new Resume(candidate, "resume.txt", "text/plain", "mock://resume", "Java Spring"), UUID.randomUUID());
    }

    public static SkillMapItem skill(Job job, String name) {
        return withId(new SkillMapItem(
                job,
                name,
                RequiredOrPreferred.REQUIRED,
                Importance.HIGH,
                RoleLevel.MID_LEVEL,
                "core",
                VerificationPriority.HIGH,
                "JD excerpt"
        ), UUID.randomUUID());
    }

    public static VerificationRequest verification(Job job, Candidate candidate, Resume resume) {
        return withId(
                new VerificationRequest(job, candidate, resume, VerificationRequestStatus.CREATED),
                UUID.randomUUID()
        );
    }

    public static AssessmentSession session(VerificationRequest verification, AssessmentSessionStatus status) {
        return withId(
                new AssessmentSession(verification, status, SessionMode.VIDEO_EVIDENCE_LIMITED),
                UUID.randomUUID()
        );
    }

    public static Question question(AssessmentSession session, int sequence, String skillTarget) {
        return withId(
                new Question(session, sequence, "Question " + sequence, QuestionType.BASELINE, null),
                UUID.randomUUID()
        );
    }

    public static Answer answer(AssessmentSession session, Question question, String text) {
        return withId(
                new Answer(session, question, text, Instant.parse("2026-01-01T00:00:00Z"), 12, SessionMode.VIDEO_EVIDENCE_LIMITED),
                UUID.randomUUID()
        );
    }

    public static Evidence evidence(AssessmentSession session, Question question, Answer answer, String skillName) {
        return withId(new Evidence(
                session,
                question,
                answer,
                skillName,
                EvidenceType.DIRECT_CORRECTNESS,
                EvidenceStrength.STRONG,
                "Observed " + skillName
        ), UUID.randomUUID());
    }

    public static SkillAssessment assessment(
            VerificationRequest verification,
            SkillMapItem skill,
            DemonstratedLevel level,
            EvidenceConfidence confidence,
            SkillAssessmentStatus status
    ) {
        return withId(new SkillAssessment(verification, skill, "Claimed " + skill.getSkillName(), level, confidence, status), UUID.randomUUID());
    }
}
