package com.io.stud.studio.domain;

import com.io.stud.studio.common.entity.BaseUpdatedAtEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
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
@Table(name = "SUBJECT_MATERIALS")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SubjectMaterial extends BaseUpdatedAtEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "subject_tutor_id", nullable = false, unique = true)
    private SubjectTutor subjectTutor;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "material_types", columnDefinition = "json")
    private List<String> materialTypes;

    @Column(name = "textbook_publisher", length = 100)
    private String textbookPublisher;

    @Column(name = "problem_book_name", length = 200)
    private String problemBookName;

    @Column(name = "print_page_count", length = 50)
    private String printPageCount;

    @Builder
    public SubjectMaterial(SubjectTutor subjectTutor, List<String> materialTypes, String textbookPublisher,
                            String problemBookName, String printPageCount) {
        this.subjectTutor = subjectTutor;
        this.materialTypes = materialTypes;
        this.textbookPublisher = textbookPublisher;
        this.problemBookName = problemBookName;
        this.printPageCount = printPageCount;
    }

    public void update(List<String> materialTypes, String textbookPublisher, String problemBookName,
                        String printPageCount) {
        this.materialTypes = materialTypes;
        this.textbookPublisher = textbookPublisher;
        this.problemBookName = problemBookName;
        this.printPageCount = printPageCount;
    }
}
