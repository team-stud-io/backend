package com.io.stud.studio.strategy.repository;

import com.io.stud.studio.strategy.entity.AiSubjectStrategy;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AiSubjectStrategyRepository extends JpaRepository<AiSubjectStrategy, Long> {

    List<AiSubjectStrategy> findByStrategyIdOrderByIdAsc(Long strategyId);

    Optional<AiSubjectStrategy> findByStrategyIdAndSubjectTutorId(Long strategyId, Long subjectTutorId);
}
