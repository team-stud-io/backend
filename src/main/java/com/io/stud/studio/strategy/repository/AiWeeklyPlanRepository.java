package com.io.stud.studio.strategy.repository;

import com.io.stud.studio.strategy.entity.AiWeeklyPlan;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AiWeeklyPlanRepository extends JpaRepository<AiWeeklyPlan, Long> {

    @EntityGraph(attributePaths = {"subjectPlans"})
    Optional<AiWeeklyPlan> findByStrategyIdAndWeekNumber(Long strategyId, int weekNumber);

    List<AiWeeklyPlan> findByStrategyIdOrderByWeekNumberAsc(Long strategyId);
}
