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
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.List;

@Entity
@Table(name = "SUBJECT_CONTENT_STYLES")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubjectContentStyle extends BaseUpdatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_tutor_id", nullable = false, unique = true)
    private SubjectTutor subjectTutor;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "exam_focus", columnDefinition = "json")
    private List<String> examFocus;

    @Column(name = "essay_ratio_percent")
    private Integer essayRatioPercent;

    @Column(name = "difficulty_level", length = 10)
    private String difficultyLevel;

    @Lob
    @Column(name = "teacher_memo")
    private String teacherMemo;

    @Column(name = "mock_exam_similarity", length = 20)
    private String mockExamSimilarity;

    @Column(name = "priority_material", length = 20)
    private String priorityMaterial;

    @Column(name = "textbook_memorization_importance")
    private Integer textbookMemorizationImportance;

    @Column(name = "supplementary_variation", length = 10)
    private String supplementaryVariation;

    @Column(name = "external_passage_frequency", length = 10)
    private String externalPassageFrequency;

    @Column(name = "memorization_vs_application", length = 20)
    private String memorizationVsApplication;

    @Column(name = "graph_problem_frequency", length = 20)
    private String graphProblemFrequency;

    @Column(name = "calculation_problem_ratio", length = 20)
    private String calculationProblemRatio;

    @Column(name = "concept_vs_principle", length = 20)
    private String conceptVsPrinciple;

    @Builder
    public SubjectContentStyle(SubjectTutor subjectTutor, List<String> examFocus, Integer essayRatioPercent,
                                String difficultyLevel, String teacherMemo, String mockExamSimilarity,
                                String priorityMaterial, Integer textbookMemorizationImportance,
                                String supplementaryVariation, String externalPassageFrequency,
                                String memorizationVsApplication, String graphProblemFrequency,
                                String calculationProblemRatio, String conceptVsPrinciple) {
        this.subjectTutor = subjectTutor;
        this.examFocus = examFocus;
        this.essayRatioPercent = essayRatioPercent;
        this.difficultyLevel = difficultyLevel;
        this.teacherMemo = teacherMemo;
        this.mockExamSimilarity = mockExamSimilarity;
        this.priorityMaterial = priorityMaterial;
        this.textbookMemorizationImportance = textbookMemorizationImportance;
        this.supplementaryVariation = supplementaryVariation;
        this.externalPassageFrequency = externalPassageFrequency;
        this.memorizationVsApplication = memorizationVsApplication;
        this.graphProblemFrequency = graphProblemFrequency;
        this.calculationProblemRatio = calculationProblemRatio;
        this.conceptVsPrinciple = conceptVsPrinciple;
    }

    public void update(List<String> examFocus, Integer essayRatioPercent, String difficultyLevel,
                        String teacherMemo, String mockExamSimilarity, String priorityMaterial,
                        Integer textbookMemorizationImportance, String supplementaryVariation,
                        String externalPassageFrequency, String memorizationVsApplication,
                        String graphProblemFrequency, String calculationProblemRatio, String conceptVsPrinciple) {
        this.examFocus = examFocus;
        this.essayRatioPercent = essayRatioPercent;
        this.difficultyLevel = difficultyLevel;
        this.teacherMemo = teacherMemo;
        this.mockExamSimilarity = mockExamSimilarity;
        this.priorityMaterial = priorityMaterial;
        this.textbookMemorizationImportance = textbookMemorizationImportance;
        this.supplementaryVariation = supplementaryVariation;
        this.externalPassageFrequency = externalPassageFrequency;
        this.memorizationVsApplication = memorizationVsApplication;
        this.graphProblemFrequency = graphProblemFrequency;
        this.calculationProblemRatio = calculationProblemRatio;
        this.conceptVsPrinciple = conceptVsPrinciple;
    }
}
