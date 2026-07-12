package com.io.stud.studio.strategy.repository;

import com.io.stud.studio.strategy.entity.AiLearningStrategy;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AiLearningStrategyRepository extends JpaRepository<AiLearningStrategy, Long> {

    @EntityGraph(attributePaths = {"subjectStrategies"})
    Optional<AiLearningStrategy> findFirstBySessionIdOrderByCreatedAtDesc(Long sessionId);
}
