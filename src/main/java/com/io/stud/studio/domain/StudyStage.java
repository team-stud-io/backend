package com.io.stud.studio.domain;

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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "STUDY_STAGES")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class StudyStage extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private AiTutorSession session;

    @Column(name = "stage_number", nullable = false)
    private int stageNumber;

    @Column(name = "stage_name", nullable = false, length = 100)
    private String stageName;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @OneToMany(mappedBy = "stage", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DailyTodo> dailyTodos = new ArrayList<>();

    @Builder
    public StudyStage(AiTutorSession session, int stageNumber, String stageName,
                       LocalDate startDate, LocalDate endDate) {
        this.session = session;
        this.stageNumber = stageNumber;
        this.stageName = stageName;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public void addDailyTodo(DailyTodo dailyTodo) {
        this.dailyTodos.add(dailyTodo);
        dailyTodo.assignStage(this);
    }
}
