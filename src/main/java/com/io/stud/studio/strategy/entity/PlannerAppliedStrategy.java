package com.io.stud.studio.strategy.entity;

import com.io.stud.studio.common.entity.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
        name = "PLANNER_APPLIED_STRATEGIES",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_planner_applied_strategy_target",
                columnNames = {"strategy_id", "target_type", "week_number", "subject_tutor_id"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PlannerAppliedStrategy extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "strategy_id", nullable = false)
    private AiLearningStrategy strategy;

    @Column(name = "target_type", nullable = false, length = 20)
    private String targetType;

    @Column(name = "week_number")
    private Integer weekNumber;

    @Column(name = "subject_tutor_id")
    private Long subjectTutorId;

    @Builder
    public PlannerAppliedStrategy(AiLearningStrategy strategy, String targetType, Integer weekNumber,
                                  Long subjectTutorId) {
        this.strategy = strategy;
        this.targetType = targetType;
        this.weekNumber = weekNumber;
        this.subjectTutorId = subjectTutorId;
    }
}
