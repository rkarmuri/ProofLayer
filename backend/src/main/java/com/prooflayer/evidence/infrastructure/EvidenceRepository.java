package com.prooflayer.evidence.infrastructure;

import com.prooflayer.evidence.domain.Evidence;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface EvidenceRepository extends JpaRepository<Evidence, UUID> {

    List<Evidence> findByAssessmentSessionId(UUID assessmentSessionId);

    List<Evidence> findByAnswerId(UUID answerId);
}
