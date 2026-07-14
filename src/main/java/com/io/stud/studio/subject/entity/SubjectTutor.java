package com.io.stud.studio.subject.entity;

import com.io.stud.studio.common.entity.BaseTimeEntity;
import com.io.stud.studio.session.entity.AiTutorSession;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "SUBJECT_TUTORS")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubjectTutor extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private AiTutorSession session;

    @Column(name = "subject_category", nullable = false, length = 20)
    private String subjectCategory;

    @Column(name = "custom_subject_name", length = 100)
    private String customSubjectName;

    @Column(name = "detail_subject", length = 50)
    private String detailSubject;

    @Column(name = "exam_date")
    private LocalDate examDate;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private SubjectTutorStatus status;

    @OneToOne(mappedBy = "subjectTutor", cascade = CascadeType.ALL, orphanRemoval = true)
    private SubjectScope scope;

    @OneToOne(mappedBy = "subjectTutor", cascade = CascadeType.ALL, orphanRemoval = true)
    private SubjectContentStyle contentStyle;

    @OneToOne(mappedBy = "subjectTutor", cascade = CascadeType.ALL, orphanRemoval = true)
    private SubjectMaterial materials;

    @OneToMany(mappedBy = "subjectTutor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<UploadedImage> uploadedImages = new ArrayList<>();

    @OneToMany(mappedBy = "subjectTutor", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SubjectSchedule> schedules = new ArrayList<>();

    @Builder
    public SubjectTutor(AiTutorSession session, String subjectCategory, String customSubjectName,
                         String detailSubject, LocalDate examDate, int displayOrder, SubjectTutorStatus status) {
        this.session = session;
        this.subjectCategory = subjectCategory;
        this.customSubjectName = customSubjectName;
        this.detailSubject = detailSubject;
        this.examDate = examDate;
        this.displayOrder = displayOrder;
        this.status = status;
    }

    public void assignSession(AiTutorSession session) {
        this.session = session;
    }

    public void updateName(String customSubjectName, String detailSubject) {
        this.customSubjectName = customSubjectName;
        this.detailSubject = detailSubject;
    }

    public void updateDetailSubject(String detailSubject) {
        this.detailSubject = detailSubject;
    }

    public void updateExamDate(LocalDate examDate) {
        this.examDate = examDate;
    }

    public void changeStatus(SubjectTutorStatus status) {
        this.status = status;
    }
}
