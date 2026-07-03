package com.io.stud.studio.domain;

import com.io.stud.studio.common.entity.BaseCreatedAtEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "UPLOADED_IMAGES")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UploadedImage extends BaseCreatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_tutor_id", nullable = false)
    private SubjectTutor subjectTutor;

    @Column(name = "image_type", nullable = false, length = 20)
    private String imageType;

    @Column(name = "file_url", nullable = false, length = 500)
    private String fileUrl;

    @Column(name = "ai_analyzed", nullable = false)
    private boolean aiAnalyzed;

    @Builder
    public UploadedImage(SubjectTutor subjectTutor, String imageType, String fileUrl) {
        this.subjectTutor = subjectTutor;
        this.imageType = imageType;
        this.fileUrl = fileUrl;
        this.aiAnalyzed = false;
    }

    public void markAsAnalyzed() {
        this.aiAnalyzed = true;
    }
}
