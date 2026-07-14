package com.io.stud.studio.strategy.entity;

import com.io.stud.studio.common.entity.BaseTimeEntity;
import com.io.stud.studio.session.entity.AiTutorSession;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "AI_STRATEGY_GENERATION_JOBS")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AiStrategyGenerationJob extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "session_id", nullable = false)
    private AiTutorSession session;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private AiStrategyGenerationStatus status;

    @Column(name = "progress_percent", nullable = false)
    private int progressPercent;

    @Column(name = "openai_response_id", length = 100)
    private String openAiResponseId;

    @Lob
    @Column(name = "input_snapshot", columnDefinition = "LONGTEXT")
    private String inputSnapshot;

    @Lob
    @Column(name = "error_message", columnDefinition = "LONGTEXT")
    private String errorMessage;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    @OneToOne(mappedBy = "generationJob", fetch = FetchType.LAZY)
    private AiLearningStrategy strategy;

    @Builder
    public AiStrategyGenerationJob(AiTutorSession session, String inputSnapshot) {
        this.session = session;
        this.inputSnapshot = inputSnapshot;
        this.status = AiStrategyGenerationStatus.WAITING;
        this.progressPercent = 0;
    }

    public void markAnalyzing() {
        this.status = AiStrategyGenerationStatus.ANALYZING;
        this.progressPercent = Math.max(this.progressPercent, 20);
        this.errorMessage = null;
    }

    public void updateProgress(int progressPercent) {
        this.progressPercent = Math.max(0, Math.min(99, progressPercent));
    }

    public void markCompleted(String openAiResponseId) {
        this.status = AiStrategyGenerationStatus.COMPLETED;
        this.progressPercent = 100;
        this.openAiResponseId = openAiResponseId;
        this.completedAt = LocalDateTime.now();
        this.errorMessage = null;
    }

    public void markFailed(String errorMessage) {
        this.status = AiStrategyGenerationStatus.FAILED;
        this.progressPercent = 100;
        this.errorMessage = errorMessage;
        this.completedAt = LocalDateTime.now();
    }
}
