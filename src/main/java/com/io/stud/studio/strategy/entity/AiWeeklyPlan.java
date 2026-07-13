package com.io.stud.studio.strategy.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "AI_WEEKLY_PLANS")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiWeeklyPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "strategy_id", nullable = false)
    private AiLearningStrategy strategy;

    @Column(name = "week_number", nullable = false)
    private int weekNumber;

    @Column(name = "week_title", nullable = false, length = 100)
    private String weekTitle;

    @Column(name = "period_text", nullable = false, length = 50)
    private String periodText;

    @Column(name = "duration_days", nullable = false)
    private int durationDays;

    @Column(name = "status_badge_text", nullable = false, length = 50)
    private String statusBadgeText;

    @Column(name = "streak_banner_text", length = 100)
    private String streakBannerText;

    @Column(name = "weekly_goal", nullable = false, length = 500)
    private String weeklyGoal;

    @Column(name = "total_progress_percent", nullable = false)
    private int totalProgressPercent;

    @JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    @Column(name = "exam_ddays", columnDefinition = "json")
    private List<ExamDdayInfo> examDdays;

    @OneToMany(mappedBy = "weeklyPlan", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AiWeeklySubjectPlan> subjectPlans = new ArrayList<>();

    @Builder
    public AiWeeklyPlan(AiLearningStrategy strategy, int weekNumber, String weekTitle, String periodText,
                        int durationDays, String statusBadgeText, String streakBannerText, String weeklyGoal,
                        int totalProgressPercent, List<ExamDdayInfo> examDdays) {
        this.strategy = strategy;
        this.weekNumber = weekNumber;
        this.weekTitle = weekTitle;
        this.periodText = periodText;
        this.durationDays = durationDays;
        this.statusBadgeText = statusBadgeText;
        this.streakBannerText = streakBannerText;
        this.weeklyGoal = weeklyGoal;
        this.totalProgressPercent = totalProgressPercent;
        this.examDdays = examDdays == null ? List.of() : examDdays;
    }
}
