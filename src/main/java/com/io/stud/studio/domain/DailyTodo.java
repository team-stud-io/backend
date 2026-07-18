package com.io.stud.studio.domain;

import com.io.stud.studio.common.entity.BaseTimeEntity;
import com.io.stud.studio.subject.entity.SubjectTutor;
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

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "DAILY_TODOS")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DailyTodo extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "stage_id", nullable = false)
    private StudyStage stage;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_tutor_id", nullable = false)
    private SubjectTutor subjectTutor;

    @Column(name = "content", nullable = false, length = 255)
    private String content;

    @Column(name = "todo_date", nullable = false)
    private LocalDate todoDate;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Column(name = "is_completed", nullable = false)
    private boolean completed;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @Column(name = "carried_over", nullable = false)
    private boolean carriedOver;

    @Column(name = "recommended_time_min")
    private Integer recommendedTimeMin;

    @Column(name = "recommended_time_max")
    private Integer recommendedTimeMax;

    @OneToMany(mappedBy = "todo", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TodoStudyTip> studyTips = new ArrayList<>();

    @Builder
    public DailyTodo(StudyStage stage, SubjectTutor subjectTutor, String content, LocalDate todoDate,
                      int displayOrder, Integer recommendedTimeMin, Integer recommendedTimeMax) {
        this.stage = stage;
        this.subjectTutor = subjectTutor;
        this.content = content;
        this.todoDate = todoDate;
        this.displayOrder = displayOrder;
        this.recommendedTimeMin = recommendedTimeMin;
        this.recommendedTimeMax = recommendedTimeMax;
        this.completed = false;
        this.carriedOver = false;
    }

    void assignStage(StudyStage stage) {
        this.stage = stage;
    }

    public void updateCompletion(boolean completed) {
        this.completed = completed;
        this.completedAt = completed ? LocalDateTime.now() : null;
    }

    public void markAsCarriedOver() {
        this.carriedOver = true;
    }

    public void carryOverTo(StudyStage newStage, LocalDate newTodoDate) {
        this.stage = newStage;
        this.todoDate = newTodoDate;
        this.carriedOver = true;
    }

    public void addStudyTip(TodoStudyTip studyTip) {
        this.studyTips.add(studyTip);
        studyTip.assignTodo(this);
    }
}
