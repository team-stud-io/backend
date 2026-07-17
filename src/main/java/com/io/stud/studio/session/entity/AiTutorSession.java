package com.io.stud.studio.session.entity;

import com.io.stud.studio.common.entity.BaseTimeEntity;
import com.io.stud.studio.subject.entity.SubjectTutor;
import com.io.stud.studio.user.entity.User;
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
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "AI_TUTOR_SESSIONS")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiTutorSession extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "exam_type", nullable = false, length = 20)
    private String examType;

    @Column(name = "semester", length = 10)
    private String semester;

    @Column(name = "exam_round", length = 10)
    private String examRound;

    @Lob
    @Column(name = "goal")
    private String goal;

    // 데모/개발용: 실제 자정을 기다리지 않고 "오늘"을 앞당겨 보기 위한 가상 날짜 이동일수.
    // resolveToday()가 이 값을 참조하는 유일한 지점이며, 홈 화면 관련 로직은 전부 이를 통해 오늘 날짜를 계산해야 한다.
    @Column(name = "demo_day_offset", nullable = false)
    private int demoDayOffset;

    @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SubjectTutor> subjectTutors = new ArrayList<>();

    @Builder
    public AiTutorSession(User user, String examType, String semester, String examRound, String goal) {
        this.user = user;
        this.examType = examType;
        this.semester = semester;
        this.examRound = examRound;
        this.goal = goal;
    }

    public void updateBasicInfo(String examType, String semester, String examRound, String goal) {
        this.examType = examType;
        this.semester = semester;
        this.examRound = examRound;
        this.goal = goal;
    }

    public void addSubjectTutor(SubjectTutor subjectTutor) {
        this.subjectTutors.add(subjectTutor);
        subjectTutor.assignSession(this);
    }

    public LocalDate resolveToday() {
        return LocalDate.now().plusDays(demoDayOffset);
    }

    public void advanceDay() {
        this.demoDayOffset++;
    }

    public void resetDemoDayOffset() {
        this.demoDayOffset = 0;
    }
}
