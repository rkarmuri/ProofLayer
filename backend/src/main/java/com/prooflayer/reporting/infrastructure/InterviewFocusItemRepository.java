package com.prooflayer.reporting.infrastructure;

import com.prooflayer.reporting.domain.InterviewFocusItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface InterviewFocusItemRepository extends JpaRepository<InterviewFocusItem, UUID> {

    List<InterviewFocusItem> findByVerificationRequestIdOrderBySequenceAsc(UUID verificationRequestId);
}
