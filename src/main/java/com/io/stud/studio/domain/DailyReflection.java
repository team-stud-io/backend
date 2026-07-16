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
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "DAILY_REFLECTIONS",
        uniqueConstraints = @UniqueConstraint(columnNames = {"session_id", "reflection_date"}))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class DailyReflection extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private AiTutorSession session;

    @Column(name = "reflection_date", nullable = false)
    private LocalDate reflectionDate;

    @Column(name = "content", nullable = false, length = 400)
    private String content;

    @Builder
    public DailyReflection(AiTutorSession session, LocalDate reflectionDate, String content) {
        this.session = session;
        this.reflectionDate = reflectionDate;
        this.content = content;
    }
}
