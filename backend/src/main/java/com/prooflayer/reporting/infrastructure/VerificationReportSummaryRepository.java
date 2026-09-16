package com.prooflayer.reporting.infrastructure;

import com.prooflayer.reporting.domain.VerificationReportSummary;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface VerificationReportSummaryRepository extends JpaRepository<VerificationReportSummary, UUID> {
}
