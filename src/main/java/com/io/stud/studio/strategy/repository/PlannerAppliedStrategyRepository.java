package com.io.stud.studio.strategy.repository;

import com.io.stud.studio.strategy.entity.PlannerAppliedStrategy;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlannerAppliedStrategyRepository extends JpaRepository<PlannerAppliedStrategy, Long> {

    boolean existsByStrategyIdAndTargetTypeAndWeekNumberAndSubjectTutorId(
            Long strategyId, String targetType, Integer weekNumber, Long subjectTutorId);
}
