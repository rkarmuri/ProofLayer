package com.prooflayer.ai.infrastructure;

import com.prooflayer.ai.domain.AiRun;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AiRunRepository extends JpaRepository<AiRun, UUID> {
}
