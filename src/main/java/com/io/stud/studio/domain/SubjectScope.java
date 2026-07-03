package com.io.stud.studio.domain;

import com.io.stud.studio.common.entity.BaseUpdatedAtEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "SUBJECT_SCOPES")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubjectScope extends BaseUpdatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_tutor_id", nullable = false, unique = true)
    private SubjectTutor subjectTutor;

    @Lob
    @Column(name = "exam_range", nullable = false)
    private String examRange;

    @Column(name = "progress_percent")
    private Integer progressPercent;

    @Column(name = "target_grade", length = 10)
    private String targetGrade;

    @Column(name = "prev_grade", length = 5)
    private String prevGrade;

    @Column(name = "confidence_level", length = 20)
    private String confidenceLevel;

    @Lob
    @Column(name = "weak_points")
    private String weakPoints;

    @Builder
    public SubjectScope(SubjectTutor subjectTutor, String examRange, Integer progressPercent,
                         String targetGrade, String prevGrade, String confidenceLevel, String weakPoints) {
        this.subjectTutor = subjectTutor;
        this.examRange = examRange;
        this.progressPercent = progressPercent;
        this.targetGrade = targetGrade;
        this.prevGrade = prevGrade;
        this.confidenceLevel = confidenceLevel;
        this.weakPoints = weakPoints;
    }

    public void update(String examRange, Integer progressPercent, String targetGrade,
                        String prevGrade, String confidenceLevel, String weakPoints) {
        this.examRange = examRange;
        this.progressPercent = progressPercent;
        this.targetGrade = targetGrade;
        this.prevGrade = prevGrade;
        this.confidenceLevel = confidenceLevel;
        this.weakPoints = weakPoints;
    }
}
