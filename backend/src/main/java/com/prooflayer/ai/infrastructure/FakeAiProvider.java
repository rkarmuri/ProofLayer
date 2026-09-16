package com.prooflayer.ai.infrastructure;

import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.AiProvider;
import com.prooflayer.ai.fixtures.EvidenceFixture;
import com.prooflayer.ai.fixtures.FeedbackFixture;
import com.prooflayer.ai.fixtures.FixtureCatalog;
import com.prooflayer.ai.fixtures.QuestionsFixture;
import com.prooflayer.ai.fixtures.RecruiterReportFixture;
import com.prooflayer.ai.fixtures.SkillAssessmentsFixture;
import com.prooflayer.ai.fixtures.SkillMapFixture;
import org.springframework.stereotype.Component;

/** Fixture-backed AI. Real LLM/Ollama (Task 5) is swapped in after deterministic triage. */
@Component
public class FakeAiProvider implements AiProvider {

    private final FixtureCatalog fixtures;

    public FakeAiProvider(FixtureCatalog fixtures) {
        this.fixtures = fixtures;
    }

    @Override
    public <T> T generateStructured(AiOperation operation, Object input, Class<T> outputType) {
        Object value = switch (operation) {
            case ANALYZE_JOB -> fixtures.load("demo-skill-map.json", SkillMapFixture.class);
            case BUILD_VERIFICATION_PLAN, GENERATE_QUESTION ->
                    fixtures.load("demo-questions.json", QuestionsFixture.class);
            case EVALUATE_ANSWER, EXTRACT_EVIDENCE -> fixtures.load("demo-evidence.json", EvidenceFixture.class);
            case GENERATE_CANDIDATE_FEEDBACK -> fixtures.load("demo-feedback.json", FeedbackFixture.class);
            case GENERATE_RECRUITER_SUMMARY, GENERATE_INTERVIEW_PROBES ->
                    fixtures.load("demo-recruiter-report.json", RecruiterReportFixture.class);
            case MATCH_CLAIMS_TO_REQUIREMENTS ->
                    fixtures.load("demo-skill-assessments.json", SkillAssessmentsFixture.class);
            default -> throw new UnsupportedOperationException("Fake provider does not implement " + operation);
        };
        return outputType.cast(value);
    }
}
