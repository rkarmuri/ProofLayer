package com.prooflayer.persistence;

import com.prooflayer.candidate.domain.Candidate;
import com.prooflayer.candidate.infrastructure.CandidateRepository;
import com.prooflayer.job.domain.Job;
import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.job.infrastructure.JobRepository;
import com.prooflayer.resume.domain.Resume;
import com.prooflayer.resume.infrastructure.ResumeRepository;
import com.prooflayer.skillmap.domain.Importance;
import com.prooflayer.skillmap.domain.RequiredOrPreferred;
import com.prooflayer.skillmap.domain.SkillMapItem;
import com.prooflayer.skillmap.domain.VerificationPriority;
import com.prooflayer.skillmap.infrastructure.SkillMapItemRepository;
import com.prooflayer.support.AbstractPostgresIntegrationTest;
import com.prooflayer.verification.domain.Answer;
import com.prooflayer.verification.domain.AssessmentSession;
import com.prooflayer.verification.domain.AssessmentSessionStatus;
import com.prooflayer.verification.domain.Question;
import com.prooflayer.verification.domain.QuestionType;
import com.prooflayer.verification.domain.SessionMode;
import com.prooflayer.verification.domain.VerificationRequest;
import com.prooflayer.verification.domain.VerificationRequestStatus;
import com.prooflayer.verification.infrastructure.AnswerRepository;
import com.prooflayer.verification.infrastructure.AssessmentSessionRepository;
import com.prooflayer.verification.infrastructure.QuestionRepository;
import com.prooflayer.verification.infrastructure.VerificationRequestRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional
class DomainPersistenceTest extends AbstractPostgresIntegrationTest {

    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private CandidateRepository candidateRepository;
    @Autowired
    private ResumeRepository resumeRepository;
    @Autowired
    private SkillMapItemRepository skillMapItemRepository;
    @Autowired
    private VerificationRequestRepository verificationRequestRepository;
    @Autowired
    private AssessmentSessionRepository assessmentSessionRepository;
    @Autowired
    private QuestionRepository questionRepository;
    @Autowired
    private AnswerRepository answerRepository;
    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void flywayAppliedInitialDomainMigration() {
        Integer versionCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE version IN ('1', '2', '3', '4', '5') AND success = true",
                Integer.class
        );
        assertThat(versionCount).isEqualTo(5);
        Integer aiRuns = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM information_schema.tables WHERE table_name = 'ai_runs'",
                Integer.class
        );
        assertThat(aiRuns).isEqualTo(1);
    }

    @Test
    void persistsVerticalSliceGraph() {
        Job job = jobRepository.saveAndFlush(new Job(
                "Java Backend Engineer",
                "Build and operate Java services.",
                RoleLevel.MID_LEVEL
        ));
        Candidate candidate = candidateRepository.saveAndFlush(new Candidate("Alex Rivera", "alex+" + UUID.randomUUID() + "@example.com"));
        Resume resume = resumeRepository.saveAndFlush(new Resume(
                candidate,
                "alex-rivera.pdf",
                "application/pdf",
                "test://resumes/alex-rivera.pdf",
                "Java, Spring Boot, PostgreSQL"
        ));
        skillMapItemRepository.saveAllAndFlush(List.of(
                new SkillMapItem(
                        job,
                        "Java",
                        RequiredOrPreferred.REQUIRED,
                        Importance.HIGH,
                        RoleLevel.MID_LEVEL,
                        "language, concurrency",
                        VerificationPriority.HIGH,
                        "Strong Java required"
                ),
                new SkillMapItem(
                        job,
                        "Spring Boot",
                        RequiredOrPreferred.REQUIRED,
                        Importance.HIGH,
                        RoleLevel.MID_LEVEL,
                        "services, REST",
                        VerificationPriority.HIGH,
                        "Spring Boot services"
                ),
                new SkillMapItem(
                        job,
                        "PostgreSQL",
                        RequiredOrPreferred.PREFERRED,
                        Importance.MEDIUM,
                        RoleLevel.MID_LEVEL,
                        "data modeling",
                        VerificationPriority.MEDIUM,
                        "PostgreSQL experience preferred"
                )
        ));

        VerificationRequest request = verificationRequestRepository.saveAndFlush(new VerificationRequest(
                job,
                candidate,
                resume,
                VerificationRequestStatus.CREATED
        ));
        AssessmentSession session = assessmentSessionRepository.saveAndFlush(
                new AssessmentSession(request, AssessmentSessionStatus.CREATED, SessionMode.VIDEO_EVIDENCE_LIMITED)
        );
        Question question = questionRepository.saveAndFlush(new Question(
                session,
                1,
                "How would you design a Spring Boot service that talks to PostgreSQL?",
                QuestionType.APPLICATION,
                null
        ));
        Answer answer = answerRepository.saveAndFlush(new Answer(
                session,
                question,
                "I would use a connection pool and keep transactions short.",
                Instant.parse("2026-08-23T17:00:00Z"),
                42,
                SessionMode.VIDEO_STANDARD
        ));

        assertThat(job.getId()).isNotNull();
        assertThat(candidate.getId()).isNotNull();
        assertThat(resume.getCandidate().getId()).isEqualTo(candidate.getId());
        assertThat(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId())).hasSize(3);
        assertThat(skillMapItemRepository.findByJobIdOrderBySkillNameAsc(job.getId()).getFirst().getJob().getId()).isEqualTo(job.getId());
        assertThat(request.getJob().getId()).isEqualTo(job.getId());
        assertThat(request.getCandidate().getId()).isEqualTo(candidate.getId());
        assertThat(request.getResume().getId()).isEqualTo(resume.getId());
        assertThat(session.getVerificationRequest().getId()).isEqualTo(request.getId());
        assertThat(question.getAssessmentSession().getId()).isEqualTo(session.getId());
        assertThat(answer.getQuestion().getId()).isEqualTo(question.getId());
        assertThat(answer.getAssessmentSession().getId()).isEqualTo(session.getId());
        assertThat(answer.getCreatedAt()).isNotNull();
    }

    @Test
    void rejectsInvalidForeignKey() {
        assertThatThrownBy(() -> jdbcTemplate.update(
                """
                        INSERT INTO resumes (
                            id, candidate_id, original_filename, content_type, storage_reference, created_at, updated_at
                        ) VALUES (?, ?, 'missing.pdf', 'application/pdf', 'test://missing', now(), now())
                        """,
                UUID.randomUUID(),
                UUID.randomUUID()
        )).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void expectedTablesExist() {
        List<String> tables = jdbcTemplate.queryForList(
                """
                        SELECT table_name
                        FROM information_schema.tables
                        WHERE table_schema = 'public'
                          AND table_name IN (
                            'jobs', 'candidates', 'resumes', 'skill_map_items',
                            'verification_requests', 'assessment_sessions', 'questions', 'answers',
                            'triage_assessments', 'triage_reasons', 'triage_reason_evidence', 'triage_reason_answers'
                          )
                        ORDER BY table_name
                        """,
                String.class
        );
        assertThat(tables).contains(
                "answers",
                "assessment_sessions",
                "candidates",
                "jobs",
                "questions",
                "resumes",
                "skill_map_items",
                "verification_requests",
                "triage_assessments",
                "triage_reasons",
                "triage_reason_evidence",
                "triage_reason_answers"
        );
        assertThat(jdbcTemplate.queryForList(
                "SELECT table_name FROM information_schema.tables WHERE table_schema = 'public' AND table_name = 'evidence'",
                String.class
        )).contains("evidence");
    }
}
