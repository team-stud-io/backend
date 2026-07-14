package com.io.stud.studio.strategy.entity;

import com.io.stud.studio.common.entity.BaseTimeEntity;
import com.io.stud.studio.session.entity.AiTutorSession;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "AI_LEARNING_STRATEGIES")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiLearningStrategy extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private AiTutorSession session;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "generation_job_id", nullable = false, unique = true)
    private AiStrategyGenerationJob generationJob;

    @Column(name = "title", nullable = false, length = 200)
    private String title;

    @Column(name = "saved", nullable = false)
    private boolean saved;

    @Column(name = "total_study_minutes", nullable = false)
    private int totalStudyMinutes;

    @Column(name = "completed_item_count", nullable = false)
    private int completedItemCount;

    @Column(name = "study_streak_days", nullable = false)
    private int studyStreakDays;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "exam_badges", columnDefinition = "json")
    private List<String> examBadges;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "summary_metrics", columnDefinition = "json")
    private List<StrategySummaryMetric> summaryMetrics;

    @Column(name = "ai_diagnosis", nullable = false, length = 500)
    private String aiDiagnosis;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "insights", columnDefinition = "json")
    private List<String> insights;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "strategy_directions", columnDefinition = "json")
    private List<String> strategyDirections;

    @Lob
    @Column(name = "raw_response_json", columnDefinition = "LONGTEXT")
    private String rawResponseJson;

    @OneToMany(mappedBy = "strategy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AiSubjectStrategy> subjectStrategies = new ArrayList<>();

    @OneToMany(mappedBy = "strategy", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AiWeeklyPlan> weeklyPlans = new ArrayList<>();

    @Builder
    public AiLearningStrategy(AiTutorSession session, AiStrategyGenerationJob generationJob, String title,
                              int totalStudyMinutes, int completedItemCount, int studyStreakDays,
                              List<String> examBadges, List<StrategySummaryMetric> summaryMetrics,
                              String aiDiagnosis, List<String> insights,
                              List<String> strategyDirections, String rawResponseJson) {
        this.session = session;
        this.generationJob = generationJob;
        this.title = title;
        this.totalStudyMinutes = totalStudyMinutes;
        this.completedItemCount = completedItemCount;
        this.studyStreakDays = studyStreakDays;
        this.examBadges = examBadges == null ? List.of() : examBadges;
        this.summaryMetrics = summaryMetrics == null ? List.of() : summaryMetrics;
        this.aiDiagnosis = aiDiagnosis;
        this.insights = insights == null ? List.of() : insights;
        this.strategyDirections = strategyDirections == null ? List.of() : strategyDirections;
        this.rawResponseJson = rawResponseJson;
        this.saved = false;
    }

    public void saveStrategy() {
        this.saved = true;
    }
}
