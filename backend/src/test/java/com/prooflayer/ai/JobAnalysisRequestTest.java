package com.prooflayer.ai;

import com.prooflayer.job.domain.RoleLevel;
import com.prooflayer.support.Entities;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class JobAnalysisRequestTest {

    @Test
    void shouldBuildAnalyzeJobRequest() {
        var job = Entities.job();
        JobAnalysisRequest request = JobAnalysisRequest.from(job);
        assertThat(request.jobTitle()).isEqualTo("Java Backend Engineer");
        assertThat(request.roleLevel()).isEqualTo(RoleLevel.MID_LEVEL.name());
        assertThat(request.jobDescription()).isEqualTo("Build APIs");
    }
}
