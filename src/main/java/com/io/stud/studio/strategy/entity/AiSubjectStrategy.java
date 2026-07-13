package com.io.stud.studio.strategy.entity;

import com.io.stud.studio.subject.entity.SubjectTutor;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "AI_SUBJECT_STRATEGIES")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiSubjectStrategy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "strategy_id", nullable = false)
    private AiLearningStrategy strategy;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_tutor_id", nullable = false)
    private SubjectTutor subjectTutor;

    @Column(name = "subject_name", nullable = false, length = 100)
    private String subjectName;

    @Column(name = "display_rank", nullable = false)
    private int displayRank;

    @Column(name = "estimated_study_minutes", nullable = false)
    private int estimatedStudyMinutes;

    @Column(name = "progress_percent", nullable = false)
    private int progressPercent;

    @Column(name = "progress_badge_text", nullable = false, length = 50)
    private String progressBadgeText;

    @Column(name = "urgency_level", nullable = false, length = 20)
    private String urgencyLevel;

    @Column(name = "status_color", nullable = false, length = 20)
    private String statusColor;

    @Lob
    @Column(name = "card_description")
    private String cardDescription;

    @Column(name = "shortage_level", nullable = false, length = 30)
    private String shortageLevel;

    @Column(name = "shortage_title", nullable = false, length = 200)
    private String shortageTitle;

    @Lob
    @Column(name = "shortage_detail")
    private String shortageDetail;

    @Lob
    @Column(name = "improvement_direction")
    private String improvementDirection;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "weekly_review_insights", columnDefinition = "json")
    private List<String> weeklyReviewInsights;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "next_week_actions", columnDefinition = "json")
    private List<String> nextWeekActions;

    @Builder
    public AiSubjectStrategy(AiLearningStrategy strategy, SubjectTutor subjectTutor, String subjectName,
                             int displayRank, int estimatedStudyMinutes, int progressPercent,
                             String progressBadgeText, String urgencyLevel, String statusColor,
                             String cardDescription, String shortageLevel, String shortageTitle, String shortageDetail,
                             String improvementDirection, List<String> weeklyReviewInsights,
                             List<String> nextWeekActions) {
        this.strategy = strategy;
        this.subjectTutor = subjectTutor;
        this.subjectName = subjectName;
        this.displayRank = displayRank;
        this.estimatedStudyMinutes = estimatedStudyMinutes;
        this.progressPercent = progressPercent;
        this.progressBadgeText = progressBadgeText;
        this.urgencyLevel = urgencyLevel;
        this.statusColor = statusColor;
        this.cardDescription = cardDescription;
        this.shortageLevel = shortageLevel;
        this.shortageTitle = shortageTitle;
        this.shortageDetail = shortageDetail;
        this.improvementDirection = improvementDirection;
        this.weeklyReviewInsights = weeklyReviewInsights == null ? List.of() : weeklyReviewInsights;
        this.nextWeekActions = nextWeekActions == null ? List.of() : nextWeekActions;
    }
}
