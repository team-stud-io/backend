package com.io.stud.studio.domain;

import com.io.stud.studio.common.entity.BaseTimeEntity;
import com.io.stud.studio.session.entity.AiTutorSession;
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
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "TUTOR_MESSAGES",
        uniqueConstraints = @UniqueConstraint(columnNames = {"session_id", "message_date"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TutorMessage extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private AiTutorSession session;

    @Column(name = "message_date", nullable = false)
    private LocalDate messageDate;

    @Column(name = "tutor_name", nullable = false, length = 50)
    private String tutorName;

    @Lob
    @Column(name = "content", nullable = false)
    private String content;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_reflection_id")
    private DailyReflection sourceReflection;

    @Builder
    public TutorMessage(AiTutorSession session, LocalDate messageDate, String tutorName, String content,
                         DailyReflection sourceReflection) {
        this.session = session;
        this.messageDate = messageDate;
        this.tutorName = tutorName;
        this.content = content;
        this.sourceReflection = sourceReflection;
    }

    public void updateContent(String tutorName, String content, DailyReflection sourceReflection) {
        this.tutorName = tutorName;
        this.content = content;
        this.sourceReflection = sourceReflection;
    }
}
