package com.io.stud.studio.strategy.repository;

import com.io.stud.studio.strategy.entity.AiStrategyGenerationJob;
import com.io.stud.studio.strategy.entity.AiStrategyGenerationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.Optional;

public interface AiStrategyGenerationJobRepository extends JpaRepository<AiStrategyGenerationJob, Long> {

    Optional<AiStrategyGenerationJob> findFirstBySessionIdAndStatusInOrderByCreatedAtDesc(
            Long sessionId, Collection<AiStrategyGenerationStatus> statuses);
}
