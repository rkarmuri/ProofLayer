package com.prooflayer.reporting.infrastructure;

import com.prooflayer.reporting.domain.ReportHighlight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReportHighlightRepository extends JpaRepository<ReportHighlight, UUID> {

    List<ReportHighlight> findByVerificationRequestIdOrderBySequenceAsc(UUID verificationRequestId);
}
