package com.io.stud.studio.strategy.service;

import com.io.stud.studio.common.exception.CustomException;
import com.io.stud.studio.strategy.entity.AiLearningStrategy;
import com.io.stud.studio.strategy.entity.AiStrategyGenerationJob;
import com.io.stud.studio.strategy.entity.AiSubjectStrategy;
import com.io.stud.studio.strategy.entity.AiWeeklyPlan;
import com.io.stud.studio.strategy.entity.AiWeeklySubjectPlan;
import com.io.stud.studio.strategy.entity.ExamDdayInfo;
import com.io.stud.studio.strategy.entity.StrategySummaryMetric;
import com.io.stud.studio.strategy.entity.WeeklySubjectTask;
import com.io.stud.studio.subject.entity.SubjectTutor;
import com.io.stud.studio.subject.entity.SubjectTutorStatus;
import com.io.stud.studio.strategy.service.openai.GeneratedStrategyPayload;
import com.io.stud.studio.strategy.service.openai.OpenAiStrategyClient;
import com.io.stud.studio.strategy.service.openai.OpenAiStrategyResult;
import com.io.stud.studio.strategy.repository.AiLearningStrategyRepository;
import com.io.stud.studio.strategy.repository.AiStrategyGenerationJobRepository;
import com.io.stud.studio.strategy.repository.AiSubjectStrategyRepository;
import com.io.stud.studio.strategy.repository.AiWeeklyPlanRepository;
import com.io.stud.studio.strategy.repository.AiWeeklySubjectPlanRepository;
import com.io.stud.studio.subject.repository.SubjectTutorRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StrategyGenerationWorker {

    private final AiStrategyGenerationJobRepository jobRepository;
    private final AiLearningStrategyRepository strategyRepository;
    private final AiSubjectStrategyRepository subjectStrategyRepository;
    private final AiWeeklyPlanRepository weeklyPlanRepository;
    private final AiWeeklySubjectPlanRepository weeklySubjectPlanRepository;
    private final SubjectTutorRepository subjectTutorRepository;
    private final OpenAiStrategyClient openAiStrategyClient;
    private final TransactionTemplate transactionTemplate;

    @Async
    public void generate(Long jobId) {
        try {
            String inputSnapshot = transactionTemplate.execute(status -> prepareGeneration(jobId));
            OpenAiStrategyResult result = openAiStrategyClient.generate(inputSnapshot);
            transactionTemplate.executeWithoutResult(status -> saveGeneratedStrategy(jobId, result));
        } catch (Exception e) {
            log.error("AI strategy generation failed. jobId={}", jobId, e);
            markFailed(jobId, e.getMessage());
        }
    }

    private String prepareGeneration(Long jobId) {
        AiStrategyGenerationJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> CustomException.notFound("전략 생성 작업을 찾을 수 없습니다."));
        job.markAnalyzing();
        job.updateProgress(35);
        return job.getInputSnapshot();
    }

    private void saveGeneratedStrategy(Long jobId, OpenAiStrategyResult result) {
        AiStrategyGenerationJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> CustomException.notFound("전략 생성 작업을 찾을 수 없습니다."));
        job.updateProgress(80);

        GeneratedStrategyPayload payload = result.payload();
        AiLearningStrategy strategy = strategyRepository.save(AiLearningStrategy.builder()
                .session(job.getSession())
                .generationJob(job)
                .title(payload.title())
                .totalStudyMinutes(payload.stats().totalStudyMinutes())
                .completedItemCount(payload.stats().completedItemCount())
                .studyStreakDays(payload.stats().studyStreakDays())
                .examBadges(payload.examBadges())
                .summaryMetrics(payload.summaryMetrics().stream()
                        .map(metric -> new StrategySummaryMetric(metric.label(), metric.value()))
                        .toList())
                .aiDiagnosis(payload.aiDiagnosis())
                .insights(payload.insights())
                .strategyDirections(payload.strategyDirections())
                .rawResponseJson(result.outputJson())
                .build());

        Map<Long, SubjectTutor> subjects = subjectTutorRepository.findBySessionIdOrderByDisplayOrderAsc(
                        job.getSession().getId()).stream()
                .collect(Collectors.toMap(SubjectTutor::getId, Function.identity()));

        for (GeneratedStrategyPayload.SubjectCard card : payload.subjectCards()) {
            SubjectTutor subjectTutor = getSubject(subjects, card.subjectTutorId());
            subjectStrategyRepository.save(AiSubjectStrategy.builder()
                    .strategy(strategy)
                    .subjectTutor(subjectTutor)
                    .subjectName(card.subjectName())
                    .displayRank(card.rank())
                    .estimatedStudyMinutes(card.estimatedStudyMinutes())
                    .progressPercent(card.progressPercent())
                    .progressBadgeText(card.progressBadgeText())
                    .urgencyLevel(card.urgencyLevel())
                    .statusColor(card.statusColor())
                    .cardDescription(card.description())
                    .shortageLevel(card.shortageLevel())
                    .shortageTitle(card.shortageTitle())
                    .shortageDetail(card.shortageDetail())
                    .improvementDirection(card.improvementDirection())
                    .weeklyReviewInsights(card.weeklyReviewInsights())
                    .nextWeekActions(card.nextWeekActions())
                    .build());
            subjectTutor.changeStatus(SubjectTutorStatus.COMPLETED);
        }

        for (GeneratedStrategyPayload.WeeklyPlan weeklyPlanPayload : payload.weeklyPlans()) {
            AiWeeklyPlan weeklyPlan = weeklyPlanRepository.save(AiWeeklyPlan.builder()
                    .strategy(strategy)
                    .weekNumber(weeklyPlanPayload.weekNumber())
                    .weekTitle(weeklyPlanPayload.weekTitle())
                    .periodText(weeklyPlanPayload.periodText())
                    .durationDays(weeklyPlanPayload.durationDays())
                    .statusBadgeText(weeklyPlanPayload.statusBadgeText())
                    .streakBannerText(weeklyPlanPayload.streakBannerText())
                    .weeklyGoal(weeklyPlanPayload.weeklyGoal())
                    .totalProgressPercent(weeklyPlanPayload.totalProgressPercent())
                    .examDdays(weeklyPlanPayload.examDdays().stream()
                            .map(dday -> new ExamDdayInfo(dday.dDay(), dday.examDate(),
                                    dday.dateText(), dday.subjectName()))
                            .toList())
                    .build());

            for (GeneratedStrategyPayload.WeeklySubjectPlan subjectPlan : weeklyPlanPayload.subjectPlans()) {
                SubjectTutor subjectTutor = getSubject(subjects, subjectPlan.subjectTutorId());
                weeklySubjectPlanRepository.save(AiWeeklySubjectPlan.builder()
                        .weeklyPlan(weeklyPlan)
                        .subjectTutor(subjectTutor)
                        .subjectName(subjectPlan.subjectName())
                        .urgencyLevel(subjectPlan.urgencyLevel())
                        .statusColor(subjectPlan.statusColor())
                        .firstCycleGoal(subjectPlan.firstCycleGoal())
                        .summaryMethod(subjectPlan.summaryMethod())
                        .moreDescription(subjectPlan.moreDescription())
                        .startActionText(subjectPlan.startActionText())
                        .tasks(subjectPlan.tasks().stream()
                                .map(task -> new WeeklySubjectTask(task.label(), task.content()))
                                .toList())
                        .build());
            }
        }

        job.markCompleted(result.responseId());
    }

    public void markFailed(Long jobId, String message) {
        transactionTemplate.executeWithoutResult(status -> {
            jobRepository.findById(jobId).ifPresent(job -> {
                subjectTutorRepository.findBySessionIdOrderByDisplayOrderAsc(job.getSession().getId())
                        .forEach(subject -> subject.changeStatus(SubjectTutorStatus.FAILED));
                job.markFailed(message == null || message.isBlank() ? "전략 생성 중 오류가 발생했습니다." : message);
            });
        });
    }

    private SubjectTutor getSubject(Map<Long, SubjectTutor> subjects, Long subjectTutorId) {
        SubjectTutor subjectTutor = subjects.get(subjectTutorId);
        if (subjectTutor == null) {
            throw CustomException.internalError("OpenAI 응답에 알 수 없는 과목 ID가 포함되었습니다: " + subjectTutorId);
        }
        return subjectTutor;
    }
}
