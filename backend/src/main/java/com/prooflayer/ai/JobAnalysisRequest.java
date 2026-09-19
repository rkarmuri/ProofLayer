package com.prooflayer.ai;

import com.prooflayer.job.domain.Job;

public record JobAnalysisRequest(String jobTitle, String roleLevel, String jobDescription) {

    public static JobAnalysisRequest from(Job job) {
        return new JobAnalysisRequest(job.getTitle(), job.getRoleLevel().name(), job.getDescription());
    }
}
