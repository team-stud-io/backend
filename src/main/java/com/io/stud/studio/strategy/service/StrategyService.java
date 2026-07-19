package com.io.stud.studio.strategy.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.io.stud.studio.common.exception.CustomException;
import com.io.stud.studio.strategy.dto.DDayPlanResponse;
import com.io.stud.studio.strategy.dto.ExamDdayResponse;
import com.io.stud.studio.strategy.dto.FaqResponse;
import com.io.stud.studio.strategy.dto.LearningStrategyResponse;
import com.io.stud.studio.strategy.dto.PlannerApplyRequest;
import com.io.stud.studio.strategy.dto.PlannerApplyResponse;
import com.io.stud.studio.strategy.dto.ShortageAnalysisResponse;
import com.io.stud.studio.strategy.dto.StrategyGenerationJobResponse;
import com.io.stud.studio.strategy.dto.StrategyGenerationStartResponse;
import com.io.stud.studio.strategy.dto.StrategySummaryMetricResponse;
import com.io.stud.studio.strategy.dto.StrategyStatsResponse;
import com.io.stud.studio.strategy.dto.SubjectStrategyCardResponse;
import com.io.stud.studio.strategy.dto.SubjectStrategyDetailResponse;
import com.io.stud.studio.strategy.dto.WeeklySubjectPlanResponse;
import com.io.stud.studio.strategy.dto.WeeklySubjectTaskResponse;
import com.io.stud.studio.strategy.entity.AiLearningStrategy;
import com.io.stud.studio.strategy.entity.AiStrategyGenerationJob;
import com.io.stud.studio.strategy.entity.AiStrategyGenerationStatus;
import com.io.stud.studio.strategy.entity.AiSubjectStrategy;
import com.io.stud.studio.session.entity.AiTutorSession;
import com.io.stud.studio.strategy.entity.AiWeeklyPlan;
import com.io.stud.studio.strategy.entity.AiWeeklySubjectPlan;
import com.io.stud.studio.strategy.entity.PlannerAppliedStrategy;
import com.io.stud.studio.subject.entity.SubjectContentStyle;
import com.io.stud.studio.subject.entity.SubjectMaterial;
import com.io.stud.studio.subject.entity.SubjectSchedule;
import com.io.stud.studio.subject.entity.SubjectScope;
import com.io.stud.studio.subject.entity.SubjectTutor;
import com.io.stud.studio.subject.entity.SubjectTutorStatus;
import com.io.stud.studio.strategy.repository.AiLearningStrategyRepository;
import com.io.stud.studio.strategy.repository.AiStrategyGenerationJobRepository;
import com.io.stud.studio.strategy.repository.AiSubjectStrategyRepository;
import com.io.stud.studio.session.repository.AiTutorSessionRepository;
import com.io.stud.studio.strategy.repository.AiWeeklyPlanRepository;
import com.io.stud.studio.strategy.repository.PlannerAppliedStrategyRepository;
import com.io.stud.studio.subject.repository.SubjectContentStyleRepository;
import com.io.stud.studio.subject.repository.SubjectMaterialRepository;
import com.io.stud.studio.subject.repository.SubjectScheduleRepository;
import com.io.stud.studio.subject.repository.SubjectScopeRepository;
import com.io.stud.studio.subject.repository.SubjectTutorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StrategyService {

    private static final int POLLING_INTERVAL_MS = 2000;
    private static final List<AiStrategyGenerationStatus> ACTIVE_STATUSES =
            List.of(AiStrategyGenerationStatus.WAITING, AiStrategyGenerationStatus.ANALYZING);

    private final AiTutorSessionRepository sessionRepository;
    private final SubjectTutorRepository subjectTutorRepository;
    private final SubjectScopeRepository subjectScopeRepository;
    private final SubjectContentStyleRepository subjectContentStyleRepository;
    private final SubjectMaterialRepository subjectMaterialRepository;
    private final SubjectScheduleRepository subjectScheduleRepository;
    private final AiStrategyGenerationJobRepository jobRepository;
    private final AiLearningStrategyRepository strategyRepository;
    private final AiSubjectStrategyRepository subjectStrategyRepository;
    private final AiWeeklyPlanRepository weeklyPlanRepository;
    private final PlannerAppliedStrategyRepository plannerAppliedStrategyRepository;
    private final StrategyGenerationWorker strategyGenerationWorker;
    private final StudyPlanMaterializationService studyPlanMaterializationService;
    private final ObjectMapper objectMapper;

    @Transactional
    public StrategyGenerationStartResponse startGeneration(Long sessionId) {
        AiTutorSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> CustomException.notFound("세션을 찾을 수 없습니다."));

        Optional<AiStrategyGenerationJob> activeJob =
                jobRepository.findFirstBySessionIdAndStatusInOrderByCreatedAtDesc(sessionId, ACTIVE_STATUSES);
        if (activeJob.isPresent()) {
            return toStartResponse(activeJob.get());
        }

        List<SubjectTutor> subjects = subjectTutorRepository.findBySessionIdOrderByDisplayOrderAsc(sessionId);
        validateStrategyInput(subjects);

        AiStrategyGenerationJob job = jobRepository.save(AiStrategyGenerationJob.builder()
                .session(session)
                .inputSnapshot(buildInputSnapshot(session, subjects))
                .build());

        subjects.forEach(subject -> subject.changeStatus(SubjectTutorStatus.GENERATING));
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                strategyGenerationWorker.generate(job.getId());
            }
        });
        return toStartResponse(job);
    }

    public StrategyGenerationJobResponse getJob(Long jobId) {
        AiStrategyGenerationJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> CustomException.notFound("전략 생성 작업을 찾을 수 없습니다."));
        Long strategyId = job.getStrategy() == null ? null : job.getStrategy().getId();
        return new StrategyGenerationJobResponse(job.getId(), job.getSession().getId(), job.getStatus(),
                job.getProgressPercent(), strategyId, job.getCompletedAt(), job.getErrorMessage());
    }

    public LearningStrategyResponse getLatestStrategy(Long sessionId) {
        AiLearningStrategy strategy = strategyRepository.findFirstBySessionIdOrderByCreatedAtDesc(sessionId)
                .orElseThrow(() -> CustomException.notFound("생성된 전략을 찾을 수 없습니다."));
        return toLearningStrategyResponse(strategy);
    }

    public DDayPlanResponse getDDayPlan(Long strategyId, int week) {
        if (week < 1 || week > 3) {
            throw CustomException.invalidRequest("주차는 1~3 사이여야 합니다.", "week");
        }
        AiWeeklyPlan weeklyPlan = weeklyPlanRepository.findByStrategyIdAndWeekNumber(strategyId, week)
                .orElseThrow(() -> CustomException.notFound("주차 플랜을 찾을 수 없습니다."));
        List<WeeklySubjectPlanResponse> subjectPlans = weeklyPlan.getSubjectPlans().stream()
                .sorted(Comparator.comparing(AiWeeklySubjectPlan::getId))
                .map(plan -> new WeeklySubjectPlanResponse(plan.getSubjectTutor().getId(), plan.getSubjectName(),
                        plan.getUrgencyLevel(), plan.getStatusColor(), plan.getFirstCycleGoal(),
                        plan.getSummaryMethod(), plan.getMoreDescription(), plan.getStartActionText(),
                        plan.getTasks().stream()
                                .map(task -> new WeeklySubjectTaskResponse(task.label(), task.content()))
                                .toList()))
                .toList();
        List<ExamDdayResponse> examDdays = weeklyPlan.getExamDdays().stream()
                .map(dday -> new ExamDdayResponse(dday.dDay(), dday.examDate(), dday.dateText(), dday.subjectName()))
                .toList();
        return new DDayPlanResponse(strategyId, weeklyPlan.getWeekNumber(), weeklyPlan.getWeekTitle(),
                weeklyPlan.getPeriodText(), weeklyPlan.getDurationDays(), weeklyPlan.getStatusBadgeText(),
                weeklyPlan.getStreakBannerText(), weeklyPlan.getWeeklyGoal(),
                weeklyPlan.getTotalProgressPercent(), examDdays, subjectPlans);
    }

    public SubjectStrategyDetailResponse getSubjectStrategy(Long strategyId, Long subjectTutorId) {
        AiLearningStrategy strategy = getStrategy(strategyId);
        AiSubjectStrategy subjectStrategy = subjectStrategyRepository.findByStrategyIdAndSubjectTutorId(
                        strategyId, subjectTutorId)
                .orElseThrow(() -> CustomException.notFound("과목별 전략을 찾을 수 없습니다."));
        LocalDate reviewEndDate = LocalDate.now();
        LocalDate reviewStartDate = reviewEndDate.minusDays(6);
        StrategyStatsResponse stats = new StrategyStatsResponse(strategy.getTotalStudyMinutes(),
                strategy.getCompletedItemCount(), strategy.getStudyStreakDays());

        return new SubjectStrategyDetailResponse(strategy.getId(), subjectTutorId, subjectStrategy.getSubjectName(),
                defaultFaqs(), reviewStartDate, reviewEndDate, stats, subjectStrategy.getWeeklyReviewInsights(),
                subjectStrategy.getNextWeekActions(),
                new ShortageAnalysisResponse(subjectStrategy.getShortageLevel(), subjectStrategy.getShortageTitle(),
                        subjectStrategy.getShortageDetail(), subjectStrategy.getImprovementDirection()));
    }

    @Transactional
    public LearningStrategyResponse saveStrategy(Long strategyId) {
        AiLearningStrategy strategy = getStrategy(strategyId);
        strategy.saveStrategy();
        studyPlanMaterializationService.materialize(strategy);
        return toLearningStrategyResponse(strategy);
    }

    @Transactional
    public PlannerApplyResponse applyToPlanner(Long strategyId, PlannerApplyRequest request) {
        AiLearningStrategy strategy = getStrategy(strategyId);
        String targetType = request.targetType();
        validatePlannerTarget(targetType, request.weekNumber(), request.subjectTutorId());

        if (plannerAppliedStrategyRepository.existsByStrategyIdAndTargetTypeAndWeekNumberAndSubjectTutorId(
                strategyId, targetType, request.weekNumber(), request.subjectTutorId())) {
            throw CustomException.conflict("이미 플래너에 반영된 전략입니다.");
        }

        PlannerAppliedStrategy applied = plannerAppliedStrategyRepository.save(PlannerAppliedStrategy.builder()
                .strategy(strategy)
                .targetType(targetType)
                .weekNumber(request.weekNumber())
                .subjectTutorId(request.subjectTutorId())
                .build());
        return new PlannerApplyResponse(applied.getId(), strategyId, applied.getTargetType(),
                applied.getWeekNumber(), applied.getSubjectTutorId(), applied.getCreatedAt());
    }

    private void validateStrategyInput(List<SubjectTutor> subjects) {
        if (subjects.isEmpty()) {
            throw CustomException.invalidRequest("전략을 생성할 과목을 먼저 추가해주세요.", "subjects");
        }
        for (SubjectTutor subject : subjects) {
            SubjectScope scope = subjectScopeRepository.findBySubjectTutorId(subject.getId()).orElse(null);
            if (scope == null || scope.getExamRange() == null || scope.getExamRange().isBlank()) {
                throw CustomException.invalidRequest("모든 과목의 시험 범위를 입력해주세요.", "exam_range");
            }
        }
    }

    private String buildInputSnapshot(AiTutorSession session, List<SubjectTutor> subjects) {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("session", Map.of(
                "session_id", session.getId(),
                "exam_type", value(session.getExamType()),
                "semester", value(session.getSemester()),
                "exam_round", value(session.getExamRound()),
                "goal", value(session.getGoal())
        ));
        snapshot.put("learning_history", Map.of(
                "total_study_minutes", 0,
                "completed_item_count", 0,
                "study_streak_days", 0,
                "note", "아직 별도 학습 이력 도메인이 없어 0으로 전달합니다. 전략은 입력 데이터 중심으로 생성하세요."
        ));
        snapshot.put("subjects", subjects.stream().map(this::subjectSnapshot).toList());

        try {
            return objectMapper.writeValueAsString(snapshot);
        } catch (JsonProcessingException e) {
            throw CustomException.internalError("전략 입력 데이터를 직렬화하지 못했습니다.");
        }
    }

    private Map<String, Object> subjectSnapshot(SubjectTutor subject) {
        SubjectScope scope = subjectScopeRepository.findBySubjectTutorId(subject.getId()).orElse(null);
        SubjectContentStyle contentStyle = subjectContentStyleRepository.findBySubjectTutorId(subject.getId()).orElse(null);
        SubjectMaterial material = subjectMaterialRepository.findBySubjectTutorId(subject.getId()).orElse(null);
        List<SubjectSchedule> schedules = subjectScheduleRepository.findBySubjectTutorId(subject.getId());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("subject_tutor_id", subject.getId());
        data.put("subject_name", subjectName(subject));
        data.put("subject_category", value(subject.getSubjectCategory()));
        data.put("detail_subject", value(subject.getDetailSubject()));
        data.put("exam_date", subject.getExamDate() == null ? "" : subject.getExamDate().toString());
        data.put("scope", scope == null ? Map.of() : Map.of(
                "exam_range", value(scope.getExamRange()),
                "progress_percent", number(scope.getProgressPercent()),
                "target_grade", value(scope.getTargetGrade()),
                "prev_grade", value(scope.getPrevGrade()),
                "confidence_level", value(scope.getConfidenceLevel()),
                "weak_points", value(scope.getWeakPoints())
        ));
        data.put("content_style", contentStyle == null ? Map.of() : contentStyleSnapshot(contentStyle));
        data.put("materials", material == null ? Map.of() : Map.of(
                "material_types", material.getMaterialTypes() == null ? List.of() : material.getMaterialTypes(),
                "textbook_publisher", value(material.getTextbookPublisher()),
                "problem_book_name", value(material.getProblemBookName()),
                "print_page_count", value(material.getPrintPageCount())
        ));
        data.put("schedules", schedules.stream()
                .map(schedule -> Map.of(
                        "day_of_week", schedule.getDayOfWeek().getDisplayName(),
                        "start_time", schedule.getStartTime().toString(),
                        "end_time", schedule.getEndTime().toString()))
                .toList());
        return data;
    }

    private Map<String, Object> contentStyleSnapshot(SubjectContentStyle style) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("exam_focus", style.getExamFocus() == null ? List.of() : style.getExamFocus());
        data.put("essay_ratio_percent", number(style.getEssayRatioPercent()));
        data.put("difficulty_level", value(style.getDifficultyLevel()));
        data.put("teacher_memo", value(style.getTeacherMemo()));
        data.put("mock_exam_similarity", value(style.getMockExamSimilarity()));
        data.put("priority_material", value(style.getPriorityMaterial()));
        data.put("textbook_memorization_importance", number(style.getTextbookMemorizationImportance()));
        data.put("supplementary_variation", value(style.getSupplementaryVariation()));
        data.put("external_passage_frequency", value(style.getExternalPassageFrequency()));
        data.put("memorization_vs_application", value(style.getMemorizationVsApplication()));
        data.put("graph_problem_frequency", value(style.getGraphProblemFrequency()));
        data.put("calculation_problem_ratio", value(style.getCalculationProblemRatio()));
        data.put("concept_vs_principle", value(style.getConceptVsPrinciple()));
        return data;
    }

    private LearningStrategyResponse toLearningStrategyResponse(AiLearningStrategy strategy) {
        List<SubjectStrategyCardResponse> cards = subjectStrategyRepository.findByStrategyIdOrderByIdAsc(strategy.getId())
                .stream()
                .map(subject -> new SubjectStrategyCardResponse(subject.getDisplayRank(), subject.getSubjectTutor().getId(),
                        subject.getSubjectName(), subject.getUrgencyLevel(), subject.getStatusColor(),
                        subject.getEstimatedStudyMinutes(), subject.getProgressPercent(),
                        subject.getProgressBadgeText(), subject.getCardDescription()))
                .toList();
        List<StrategySummaryMetricResponse> summaryMetrics = strategy.getSummaryMetrics().stream()
                .map(metric -> new StrategySummaryMetricResponse(metric.label(), metric.value()))
                .toList();
        return new LearningStrategyResponse(strategy.getId(), strategy.getSession().getId(), strategy.getTitle(),
                strategy.isSaved(), strategy.getExamBadges(), summaryMetrics,
                new StrategyStatsResponse(strategy.getTotalStudyMinutes(), strategy.getCompletedItemCount(),
                        strategy.getStudyStreakDays()),
                strategy.getAiDiagnosis(), strategy.getInsights(), cards, strategy.getStrategyDirections());
    }

    private StrategyGenerationStartResponse toStartResponse(AiStrategyGenerationJob job) {
        return new StrategyGenerationStartResponse(job.getId(), job.getSession().getId(), job.getStatus(),
                POLLING_INTERVAL_MS, "전략 분석 중이에요",
                "입력한 정보와 합격 선배 데이터를 함께 분석해서 전략을 짜고 있어요");
    }

    private AiLearningStrategy getStrategy(Long strategyId) {
        return strategyRepository.findById(strategyId)
                .orElseThrow(() -> CustomException.notFound("전략을 찾을 수 없습니다."));
    }

    private void validatePlannerTarget(String targetType, Integer weekNumber, Long subjectTutorId) {
        if (!List.of("전체", "주차", "과목").contains(targetType)) {
            throw CustomException.invalidRequest("지원하지 않는 플래너 반영 대상입니다.", "target_type");
        }
        if ("주차".equals(targetType) && (weekNumber == null || weekNumber < 1 || weekNumber > 3)) {
            throw CustomException.invalidRequest("주차 반영은 week_number 1~3이 필요합니다.", "week_number");
        }
        if ("과목".equals(targetType) && subjectTutorId == null) {
            throw CustomException.invalidRequest("과목 반영은 subject_tutor_id가 필요합니다.", "subject_tutor_id");
        }
    }

    private List<FaqResponse> defaultFaqs() {
        return List.of(
                new FaqResponse("구독을 중간에 해지하면 환불이 되나요?",
                        "결제 및 환불 정책은 이용 중인 구독 상품의 약관을 기준으로 안내돼요."),
                new FaqResponse("AI 튜터를 다시 처음부터 설정할 수 있나요?",
                        "마이페이지 → AI 튜터 설정 수정에서 과목·범위·일정을 수정할 수 있어요.")
        );
    }

    private String subjectName(SubjectTutor subject) {
        if (subject.getDetailSubject() != null && !subject.getDetailSubject().isBlank()) {
            return subject.getDetailSubject();
        }
        if (subject.getCustomSubjectName() != null && !subject.getCustomSubjectName().isBlank()) {
            return subject.getCustomSubjectName();
        }
        return subject.getSubjectCategory();
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    private int number(Integer value) {
        return value == null ? 0 : value;
    }
}
