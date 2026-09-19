package com.prooflayer.verification.infrastructure;

import com.prooflayer.verification.domain.Answer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AnswerRepository extends JpaRepository<Answer, UUID> {

    List<Answer> findByAssessmentSessionId(UUID assessmentSessionId);

    Optional<Answer> findByQuestionId(UUID questionId);

    boolean existsByQuestionId(UUID questionId);
}
