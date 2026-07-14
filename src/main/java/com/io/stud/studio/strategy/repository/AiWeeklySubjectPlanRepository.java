package com.io.stud.studio.strategy.repository;

import com.io.stud.studio.strategy.entity.AiWeeklySubjectPlan;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AiWeeklySubjectPlanRepository extends JpaRepository<AiWeeklySubjectPlan, Long> {

    List<AiWeeklySubjectPlan> findByWeeklyPlanIdOrderByIdAsc(Long weeklyPlanId);
}
