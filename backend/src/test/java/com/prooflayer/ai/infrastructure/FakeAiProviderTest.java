package com.prooflayer.ai.infrastructure;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.prooflayer.ai.AiOperation;
import com.prooflayer.ai.fixtures.EvidenceFixture;
import com.prooflayer.ai.fixtures.FeedbackFixture;
import com.prooflayer.ai.fixtures.FixtureCatalog;
import com.prooflayer.ai.fixtures.QuestionsFixture;
import com.prooflayer.ai.fixtures.RecruiterReportFixture;
import com.prooflayer.ai.fixtures.SkillAssessmentsFixture;
import com.prooflayer.ai.fixtures.SkillMapFixture;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FakeAiProviderTest {

    private FakeAiProvider provider;

    @BeforeEach
    void setUp() {
        provider = new FakeAiProvider(new FixtureCatalog(new ObjectMapper()));
    }

    @Test
    void analyzeJobReturnsStableSkillMapFixture() {
        var first = provider.generateStructured(AiOperation.ANALYZE_JOB, "job", SkillMapFixture.class);
        var second = provider.generateStructured(AiOperation.ANALYZE_JOB, "other", SkillMapFixture.class);
        assertThat(first.items()).isNotEmpty();
        assertThat(first.items().getFirst().skillName()).isEqualTo(second.items().getFirst().skillName());
    }

    @Test
    void generateQuestionAndBuildPlanShareTheSameQuestionFixture() {
        var generated = provider.generateStructured(AiOperation.GENERATE_QUESTION, "v", QuestionsFixture.class);
        var planned = provider.generateStructured(AiOperation.BUILD_VERIFICATION_PLAN, "v", QuestionsFixture.class);
        assertThat(generated.questions()).isEqualTo(planned.questions());
        assertThat(generated.questions().getFirst().sequence()).isEqualTo(1);
    }

    @Test
    void evaluateAnswerReturnsStableEvidenceFixture() {
        var fixture = provider.generateStructured(AiOperation.EVALUATE_ANSWER, "q", EvidenceFixture.class);
        assertThat(fixture.bySequence()).containsKey("1");
        assertThat(fixture.bySequence().get("1").getFirst().skillName()).isNotBlank();
    }

    @Test
    void feedbackAndReportFixturesAreDeterministic() {
        var feedback = provider.generateStructured(AiOperation.GENERATE_CANDIDATE_FEEDBACK, "s", FeedbackFixture.class);
        var report = provider.generateStructured(AiOperation.GENERATE_RECRUITER_SUMMARY, "v", RecruiterReportFixture.class);
        var assessments = provider.generateStructured(AiOperation.MATCH_CLAIMS_TO_REQUIREMENTS, "v", SkillAssessmentsFixture.class);
        assertThat(feedback.glows()).isNotEmpty();
        assertThat(feedback.grows()).isNotEmpty();
        assertThat(report.strengths()).isNotEmpty();
        assertThat(assessments.assessments()).isNotEmpty();
    }

    @Test
    void unimplementedOperationsAreRejected() {
        assertThatThrownBy(() -> provider.generateStructured(AiOperation.ANALYZE_RESUME, "x", Object.class))
                .isInstanceOf(UnsupportedOperationException.class);
        assertThatThrownBy(() -> provider.generateStructured(AiOperation.PROPOSE_NEXT_ACTION, "x", Object.class))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
