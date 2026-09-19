package com.prooflayer.ai;

import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.skillmap.domain.Importance;
import com.prooflayer.skillmap.domain.RequiredOrPreferred;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class JobAnalysisMapperTest {

    @Test
    void shouldMapRequirementsToDomain() {
        JobAnalysisOutput output = new JobAnalysisOutput(List.of(new JobAnalysisOutput.Requirement(
                "Java",
                "HIGH",
                true,
                "MID_LEVEL",
                List.of("fundamentals", "application"),
                "Strong Java experience building backend services."
        )));
        String jd = "Strong Java experience building backend services. Spring Boot is preferred.";
        var fixture = JobAnalysisMapper.toSkillMapFixture(output, jd);
        assertThat(fixture.items()).hasSize(1);
        assertThat(fixture.items().getFirst().skillName()).isEqualTo("Java");
        assertThat(fixture.items().getFirst().requiredOrPreferred()).isEqualTo(RequiredOrPreferred.REQUIRED);
        assertThat(fixture.items().getFirst().importance()).isEqualTo(Importance.HIGH);
        assertThat(fixture.items().getFirst().expectedRoleLevel()).isEqualTo(RoleLevel.MID_LEVEL);
        assertThat(fixture.items().getFirst().competencyAreas()).contains("fundamentals");
    }

    @Test
    void shouldPreserveSourceExcerpt() {
        String excerpt = "Strong Java experience building backend services.";
        String jd = "We need " + excerpt + " PostgreSQL is a plus.";
        JobAnalysisOutput output = new JobAnalysisOutput(List.of(new JobAnalysisOutput.Requirement(
                "Java",
                "HIGH",
                true,
                "MID_LEVEL",
                List.of("language"),
                excerpt
        )));
        var fixture = JobAnalysisMapper.toSkillMapFixture(output, jd);
        assertThat(fixture.items().getFirst().sourceExcerpt()).isEqualTo(excerpt);
    }

    @Test
    void dropsInventedSourceExcerpt() {
        JobAnalysisOutput output = new JobAnalysisOutput(List.of(new JobAnalysisOutput.Requirement(
                "Java",
                "HIGH",
                true,
                "MID_LEVEL",
                List.of("language"),
                "The candidate must be world-class at Java."
        )));
        var fixture = JobAnalysisMapper.toSkillMapFixture(output, "Build Java APIs.");
        assertThat(fixture.items().getFirst().sourceExcerpt()).isNull();
    }
}
