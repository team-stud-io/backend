package com.io.stud.studio.strategy.service;

import com.io.stud.studio.common.exception.CustomException;
import com.io.stud.studio.domain.DailyTodo;
import com.io.stud.studio.domain.StudyStage;
import com.io.stud.studio.domain.TodoStudyTip;
import com.io.stud.studio.home.repository.DailyTodoRepository;
import com.io.stud.studio.home.repository.StudyStageRepository;
import com.io.stud.studio.home.repository.TodoStudyTipRepository;
import com.io.stud.studio.session.entity.AiTutorSession;
import com.io.stud.studio.strategy.entity.AiLearningStrategy;
import com.io.stud.studio.strategy.entity.AiWeeklyPlan;
import com.io.stud.studio.strategy.entity.AiWeeklySubjectPlan;
import com.io.stud.studio.strategy.entity.WeeklySubjectTask;
import com.io.stud.studio.strategy.repository.AiWeeklyPlanRepository;
import com.io.stud.studio.subject.entity.SubjectTutor;
import com.io.stud.studio.subject.repository.SubjectTutorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * 전략 저장(save) 시점에 확정된 AiLearningStrategy 결과를 바탕으로
 * STUDY_STAGES(4단계) / DAILY_TODOS / TODO_STUDY_TIPS를 실제로 생성해 저장한다.
 * AI가 제공하는 상세 tasks는 weeklyPlans(최대 3주치)뿐이므로,
 * 그 근접 구간에 대해서만 DAILY_TODOS를 채우고 이후 단계는 빈 STUDY_STAGES로 남긴다.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class StudyPlanMaterializationService {

    private static final int STAGE_COUNT = 4;
    private static final List<String> STAGE_NAMES = List.of(
            "1단계: 개념 완성", "2단계: 유형별 문제풀이", "3단계: 실전 모의고사 훈련", "4단계: 최종 마무리 점검");
    private static final int CONTENT_MAX_LENGTH = 255;
    private static final String TIP_TITLE_SUMMARY = "이렇게 정리해보세요";
    private static final String TIP_TITLE_DETAIL = "더 알아보기";

    private final SubjectTutorRepository subjectTutorRepository;
    private final AiWeeklyPlanRepository weeklyPlanRepository;
    private final StudyStageRepository studyStageRepository;
    private final DailyTodoRepository dailyTodoRepository;
    private final TodoStudyTipRepository todoStudyTipRepository;

    public void materialize(AiLearningStrategy strategy) {
        AiTutorSession session = strategy.getSession();
        Long sessionId = session.getId();
        LocalDate today = session.resolveToday();
        LocalDate examDate = resolveExamDate(sessionId, today);

        clearExistingPlan(sessionId);

        List<StudyStage> stages = createStages(session, today, examDate);
        createDailyTodos(strategy, stages, today, examDate);
    }

    private LocalDate resolveExamDate(Long sessionId, LocalDate today) {
        List<LocalDate> examDates = subjectTutorRepository.findBySessionIdOrderByDisplayOrderAsc(sessionId).stream()
                .map(SubjectTutor::getExamDate)
                .filter(Objects::nonNull)
                .toList();
        if (examDates.isEmpty()) {
            throw CustomException.invalidRequest("과목별 시험 날짜가 설정되어야 학습 플랜을 생성할 수 있습니다.", "exam_date");
        }
        return examDates.stream()
                .filter(date -> !date.isBefore(today))
                .min(Comparator.naturalOrder())
                .orElseGet(() -> examDates.stream().max(Comparator.naturalOrder()).orElseThrow());
    }

    private void clearExistingPlan(Long sessionId) {
        studyStageRepository.deleteAll(studyStageRepository.findBySessionIdOrderByStageNumberAsc(sessionId));
    }

    private List<StudyStage> createStages(AiTutorSession session, LocalDate today, LocalDate examDate) {
        long totalDays = ChronoUnit.DAYS.between(today, examDate) + 1;
        if (totalDays < STAGE_COUNT) {
            throw CustomException.invalidRequest("시험일까지 최소 4일 이상 남아있어야 학습 단계를 생성할 수 있습니다.", "exam_date");
        }
        long base = totalDays / STAGE_COUNT;
        long remainder = totalDays % STAGE_COUNT;

        List<StudyStage> stages = new ArrayList<>();
        LocalDate cursor = today;
        for (int i = 0; i < STAGE_COUNT; i++) {
            long length = base + (i < remainder ? 1 : 0);
            LocalDate start = cursor;
            LocalDate end = start.plusDays(length - 1);
            stages.add(studyStageRepository.save(StudyStage.builder()
                    .session(session)
                    .stageNumber(i + 1)
                    .stageName(STAGE_NAMES.get(i))
                    .startDate(start)
                    .endDate(end)
                    .build()));
            cursor = end.plusDays(1);
        }
        return stages;
    }

    private void createDailyTodos(AiLearningStrategy strategy, List<StudyStage> stages,
                                   LocalDate today, LocalDate examDate) {
        List<AiWeeklyPlan> weeklyPlans = weeklyPlanRepository.findByStrategyIdOrderByWeekNumberAsc(strategy.getId());

        LocalDate cursor = today;
        for (AiWeeklyPlan weeklyPlan : weeklyPlans) {
            int durationDays = Math.max(weeklyPlan.getDurationDays(), 1);
            LocalDate weekStart = cursor;
            LocalDate weekEnd = weekStart.plusDays(durationDays - 1);
            cursor = weekEnd.plusDays(1);

            if (weekStart.isAfter(examDate)) {
                break;
            }
            LocalDate effectiveEnd = weekEnd.isAfter(examDate) ? examDate : weekEnd;

            for (AiWeeklySubjectPlan subjectPlan : weeklyPlan.getSubjectPlans()) {
                createDailyTodosForSubjectPlan(subjectPlan, stages, weekStart, effectiveEnd);
            }
        }
    }

    private void createDailyTodosForSubjectPlan(AiWeeklySubjectPlan subjectPlan, List<StudyStage> stages,
                                                 LocalDate weekStart, LocalDate effectiveEnd) {
        List<WeeklySubjectTask> tasks = subjectPlan.getTasks();
        if (tasks == null || tasks.isEmpty()) {
            return;
        }

        int dayIndex = 0;
        for (LocalDate date = weekStart; !date.isAfter(effectiveEnd); date = date.plusDays(1)) {
            StudyStage stage = findStageForDate(stages, date);
            if (stage != null) {
                WeeklySubjectTask task = tasks.get(dayIndex % tasks.size());
                DailyTodo todo = dailyTodoRepository.save(DailyTodo.builder()
                        .stage(stage)
                        .subjectTutor(subjectPlan.getSubjectTutor())
                        .content(buildTodoContent(task))
                        .todoDate(date)
                        .displayOrder(dayIndex)
                        .recommendedTimeMin(null)
                        .recommendedTimeMax(null)
                        .build());
                createStudyTips(todo, subjectPlan);
            }
            dayIndex++;
        }
    }

    private void createStudyTips(DailyTodo todo, AiWeeklySubjectPlan subjectPlan) {
        String detail = hasText(subjectPlan.getMoreDescription())
                ? subjectPlan.getMoreDescription()
                : subjectPlan.getFirstCycleGoal();

        todoStudyTipRepository.save(TodoStudyTip.builder()
                .todo(todo).displayOrder(0).title(TIP_TITLE_SUMMARY).content(subjectPlan.getSummaryMethod())
                .build());
        todoStudyTipRepository.save(TodoStudyTip.builder()
                .todo(todo).displayOrder(1).title(TIP_TITLE_DETAIL).content(detail)
                .build());
    }

    private StudyStage findStageForDate(List<StudyStage> stages, LocalDate date) {
        return stages.stream()
                .filter(stage -> !date.isBefore(stage.getStartDate()) && !date.isAfter(stage.getEndDate()))
                .findFirst()
                .orElse(null);
    }

    private String buildTodoContent(WeeklySubjectTask task) {
        String label = task.label();
        String content = task.content() == null ? "" : task.content();
        String combined = hasText(label) ? label + " - " + content : content;
        return combined.length() > CONTENT_MAX_LENGTH ? combined.substring(0, CONTENT_MAX_LENGTH) : combined;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
