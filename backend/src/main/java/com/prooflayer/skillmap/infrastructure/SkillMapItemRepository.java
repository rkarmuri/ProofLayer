package com.prooflayer.skillmap.infrastructure;

import com.prooflayer.skillmap.domain.SkillMapItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SkillMapItemRepository extends JpaRepository<SkillMapItem, UUID> {

    List<SkillMapItem> findByJobIdOrderBySkillNameAsc(UUID jobId);

    Optional<SkillMapItem> findByJobIdAndSkillNameIgnoreCase(UUID jobId, String skillName);

    boolean existsByJobId(UUID jobId);
}
