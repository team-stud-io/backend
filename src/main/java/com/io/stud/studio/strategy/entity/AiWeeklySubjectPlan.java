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

@Entity
@Table(name = "AI_WEEKLY_SUBJECT_PLANS")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiWeeklySubjectPlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "weekly_plan_id", nullable = false)
    private AiWeeklyPlan weeklyPlan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_tutor_id", nullable = false)
    private SubjectTutor subjectTutor;

    @Column(name = "subject_name", nullable = false, length = 100)
    private String subjectName;

    @Column(name = "urgency_level", nullable = false, length = 20)
    private String urgencyLevel;

    @Column(name = "status_color", nullable = false, length = 20)
    private String statusColor;

    @Column(name = "first_cycle_goal", nullable = false, length = 300)
    private String firstCycleGoal;

    @Column(name = "summary_method", nullable = false, length = 300)
    private String summaryMethod;

    @Lob
    @Column(name = "more_description")
    private String moreDescription;

    @Column(name = "start_action_text", nullable = false, length = 100)
    private String startActionText;

    @org.hibernate.annotations.JdbcTypeCode(org.hibernate.type.SqlTypes.JSON)
    @Column(name = "tasks", columnDefinition = "json")
    private java.util.List<WeeklySubjectTask> tasks;

    @Builder
    public AiWeeklySubjectPlan(AiWeeklyPlan weeklyPlan, SubjectTutor subjectTutor, String subjectName,
                               String urgencyLevel, String statusColor, String firstCycleGoal, String summaryMethod,
                               String moreDescription, String startActionText, java.util.List<WeeklySubjectTask> tasks) {
        this.weeklyPlan = weeklyPlan;
        this.subjectTutor = subjectTutor;
        this.subjectName = subjectName;
        this.urgencyLevel = urgencyLevel;
        this.statusColor = statusColor;
        this.firstCycleGoal = firstCycleGoal;
        this.summaryMethod = summaryMethod;
        this.moreDescription = moreDescription;
        this.startActionText = startActionText;
        this.tasks = tasks == null ? java.util.List.of() : tasks;
    }
}
