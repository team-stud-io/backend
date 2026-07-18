package com.io.stud.studio.home.service;

import com.io.stud.studio.common.constant.TutorPersonaConstants;
import com.io.stud.studio.common.exception.CustomException;
import com.io.stud.studio.domain.DailyReflection;
import com.io.stud.studio.domain.DailyTodo;
import com.io.stud.studio.domain.StudyStage;
import com.io.stud.studio.domain.TodoStudyTip;
import com.io.stud.studio.home.dto.CreateReflectionRequest;
import com.io.stud.studio.home.dto.DailyReflectionResponse;
import com.io.stud.studio.home.dto.HomeResponse;
import com.io.stud.studio.home.dto.HomeState;
import com.io.stud.studio.home.dto.StageInfo;
import com.io.stud.studio.home.dto.SubjectTodoGroup;
import com.io.stud.studio.home.dto.TodoDetailResponse;
import com.io.stud.studio.home.dto.TodoItem;
import com.io.stud.studio.home.dto.UpdateTodoRequest;
import com.io.stud.studio.home.repository.DailyReflectionRepository;
import com.io.stud.studio.home.repository.DailyTodoRepository;
import com.io.stud.studio.home.repository.NotificationRepository;
import com.io.stud.studio.home.repository.StudyStageRepository;
import com.io.stud.studio.home.repository.TodoStudyTipRepository;
import com.io.stud.studio.home.repository.TutorMessageRepository;
import com.io.stud.studio.session.entity.AiTutorSession;
import com.io.stud.studio.session.repository.AiTutorSessionRepository;
import com.io.stud.studio.subject.entity.SubjectTutor;
import com.io.stud.studio.subject.repository.SubjectTutorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class HomeService {

    private static final String EXAM_TYPE_SCHOOL = "내신";

    private final AiTutorSessionRepository sessionRepository;
    private final SubjectTutorRepository subjectTutorRepository;
    private final StudyStageRepository studyStageRepository;
    private final DailyTodoRepository dailyTodoRepository;
    private final TodoStudyTipRepository todoStudyTipRepository;
    private final DailyReflectionRepository dailyReflectionRepository;
    private final TutorMessageRepository tutorMessageRepository;
    private final NotificationRepository notificationRepository;
    private final TutorMessageGenerationService tutorMessageGenerationService;

    public HomeResponse getHome(Long userId) {
        boolean hasUnreadNotification = notificationRepository.existsByUserIdAndReadFalse(userId);

        Optional<AiTutorSession> sessionOpt = sessionRepository.findTopByUserIdOrderByCreatedAtDesc(userId);
        if (sessionOpt.isEmpty()) {
            LocalDate today = LocalDate.now();
            HomeResponse.Today todayInfo = new HomeResponse.Today(today, dayOfWeekKorean(today.getDayOfWeek()));
            return new HomeResponse(HomeState.EMPTY, todayInfo, hasUnreadNotification, null, null, null,
                    null, List.of(), null, List.of(), false);
        }

        AiTutorSession session = sessionOpt.get();
        Long sessionId = session.getId();
        LocalDate today = session.resolveToday();
        HomeResponse.Today todayInfo = new HomeResponse.Today(today, dayOfWeekKorean(today.getDayOfWeek()));

        List<SubjectTutor> subjects = subjectTutorRepository.findBySessionIdOrderByDisplayOrderAsc(sessionId);
        HomeResponse.Dday dday = buildDday(session, subjects, today);

        List<StageInfo> stageInfos = studyStageRepository.findBySessionIdOrderByStageNumberAsc(sessionId).stream()
                .map(this::toStageInfo)
                .toList();

        Optional<StudyStage> currentStageOpt = studyStageRepository
                .findBySessionIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(sessionId, today, today);

        StageInfo currentStageInfo = currentStageOpt.map(this::toStageInfo).orElse(null);
        HomeResponse.StageProgress stageProgress = currentStageOpt.map(this::buildStageProgress).orElse(null);
        StageInfo nextStageInfo = currentStageOpt
                .flatMap(stage -> studyStageRepository.findBySessionIdAndStageNumber(
                        sessionId, stage.getStageNumber() + 1))
                .map(this::toStageInfo)
                .orElse(null);

        HomeResponse.TutorMessageInfo tutorMessageInfo = tutorMessageRepository
                .findBySessionIdAndMessageDate(sessionId, today)
                .map(message -> new HomeResponse.TutorMessageInfo(message.getTutorName(), message.getContent()))
                .orElse(null);

        List<SubjectTodoGroup> subjectTodos = currentStageOpt
                .map(stage -> buildSubjectTodos(stage, subjects, today))
                .orElse(List.of());

        boolean reflectionSubmittedToday = dailyReflectionRepository
                .existsBySessionIdAndReflectionDate(sessionId, today);

        return new HomeResponse(HomeState.ACTIVE, todayInfo, hasUnreadNotification, dday, stageProgress,
                tutorMessageInfo, currentStageInfo, stageInfos, nextStageInfo, subjectTodos, reflectionSubmittedToday);
    }

    @Transactional
    public TodoItem toggleTodo(Long todoId, UpdateTodoRequest request) {
        DailyTodo todo = dailyTodoRepository.findById(todoId)
                .orElseThrow(() -> CustomException.notFound("투두를 찾을 수 없습니다."));
        todo.updateCompletion(request.isCompleted());
        return toTodoItem(todo);
    }

    public TodoDetailResponse getTodoDetail(Long todoId) {
        DailyTodo todo = dailyTodoRepository.findById(todoId)
                .orElseThrow(() -> CustomException.notFound("투두를 찾을 수 없습니다."));
        StudyStage stage = todo.getStage();
        SubjectTutor subject = todo.getSubjectTutor();

        List<TodoDetailResponse.StudyTipItem> studyTips = todoStudyTipRepository
                .findByTodoIdOrderByDisplayOrderAsc(todoId).stream()
                .map(this::toStudyTipItem)
                .toList();

        return new TodoDetailResponse(
                todo.getId(), subject.getSubjectCategory(), todo.getContent(),
                stage.getStageNumber(), stage.getStageName(), TutorPersonaConstants.DEFAULT_TUTOR_NAME,
                todo.getRecommendedTimeMin(), todo.getRecommendedTimeMax(), studyTips);
    }

    public DailyReflectionResponse getTodayReflection(Long sessionId) {
        AiTutorSession session = requireSession(sessionId);
        LocalDate today = session.resolveToday();
        return dailyReflectionRepository.findBySessionIdAndReflectionDate(sessionId, today)
                .map(this::toReflectionResponse)
                .orElse(new DailyReflectionResponse(null, today, null, null));
    }

    @Transactional
    public DailyReflectionResponse createReflection(Long sessionId, CreateReflectionRequest request) {
        AiTutorSession session = requireSession(sessionId);
        LocalDate today = session.resolveToday();
        if (dailyReflectionRepository.existsBySessionIdAndReflectionDate(sessionId, today)) {
            throw CustomException.conflict("오늘 이미 회고를 등록했습니다.");
        }

        DailyReflection reflection = dailyReflectionRepository.save(DailyReflection.builder()
                .session(session)
                .reflectionDate(today)
                .content(request.content())
                .build());

        tutorMessageGenerationService.generateAndSave(session, reflection);

        return toReflectionResponse(reflection);
    }

    private AiTutorSession requireSession(Long sessionId) {
        return sessionRepository.findById(sessionId)
                .orElseThrow(() -> CustomException.notFound("세션을 찾을 수 없습니다."));
    }

    private HomeResponse.Dday buildDday(AiTutorSession session, List<SubjectTutor> subjects, LocalDate today) {
        List<LocalDate> examDates = subjects.stream()
                .map(SubjectTutor::getExamDate)
                .filter(Objects::nonNull)
                .toList();
        if (examDates.isEmpty()) {
            return null;
        }

        LocalDate examDate = examDates.stream()
                .filter(date -> !date.isBefore(today))
                .min(Comparator.naturalOrder())
                .orElseGet(() -> examDates.stream().max(Comparator.naturalOrder()).orElseThrow());

        long daysLeft = ChronoUnit.DAYS.between(today, examDate);
        return new HomeResponse.Dday(session.getExamType(), buildExamName(session), examDate, daysLeft);
    }

    private String buildExamName(AiTutorSession session) {
        if (!EXAM_TYPE_SCHOOL.equals(session.getExamType())) {
            return session.getExamType();
        }
        return Stream.of(session.getSemester(), session.getExamRound())
                .filter(Objects::nonNull)
                .reduce((a, b) -> a + " " + b)
                .orElse(session.getExamType());
    }

    private HomeResponse.StageProgress buildStageProgress(StudyStage stage) {
        List<DailyTodo> stageTodos = dailyTodoRepository.findByStageId(stage.getId());
        int total = stageTodos.size();
        int completed = (int) stageTodos.stream().filter(DailyTodo::isCompleted).count();
        int progressPercent = total == 0 ? 0 : (int) Math.round(completed * 100.0 / total);
        return new HomeResponse.StageProgress(stage.getStageNumber(), progressPercent);
    }

    private List<SubjectTodoGroup> buildSubjectTodos(StudyStage stage, List<SubjectTutor> subjects, LocalDate today) {
        List<DailyTodo> todayTodos = dailyTodoRepository
                .findByStageIdAndTodoDateOrderByDisplayOrderAsc(stage.getId(), today);

        return subjects.stream()
                .map(subject -> {
                    List<TodoItem> todos = todayTodos.stream()
                            .filter(todo -> todo.getSubjectTutor().getId().equals(subject.getId()))
                            .map(this::toTodoItem)
                            .toList();
                    return todos.isEmpty() ? null
                            : new SubjectTodoGroup(subject.getId(), subject.getSubjectCategory(),
                                    subject.getCustomSubjectName(), todos);
                })
                .filter(Objects::nonNull)
                .toList();
    }

    private StageInfo toStageInfo(StudyStage stage) {
        return new StageInfo(stage.getId(), stage.getStageNumber(), stage.getStageName(),
                stage.getStartDate(), stage.getEndDate());
    }

    private TodoItem toTodoItem(DailyTodo todo) {
        return new TodoItem(todo.getId(), todo.getContent(), todo.isCompleted(),
                todo.getDisplayOrder(), todo.isCarriedOver());
    }

    private TodoDetailResponse.StudyTipItem toStudyTipItem(TodoStudyTip tip) {
        return new TodoDetailResponse.StudyTipItem(tip.getDisplayOrder(), tip.getTitle(), tip.getContent());
    }

    private DailyReflectionResponse toReflectionResponse(DailyReflection reflection) {
        return new DailyReflectionResponse(reflection.getId(), reflection.getReflectionDate(),
                reflection.getContent(), reflection.getCreatedAt());
    }

    private String dayOfWeekKorean(DayOfWeek dayOfWeek) {
        return switch (dayOfWeek) {
            case MONDAY -> "월";
            case TUESDAY -> "화";
            case WEDNESDAY -> "수";
            case THURSDAY -> "목";
            case FRIDAY -> "금";
            case SATURDAY -> "토";
            case SUNDAY -> "일";
        };
    }
}
