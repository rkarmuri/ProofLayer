package com.prooflayer.candidate.infrastructure;

import com.prooflayer.candidate.domain.Candidate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface CandidateRepository extends JpaRepository<Candidate, UUID> {

    Optional<Candidate> findByEmailIgnoreCase(String email);
}
