package com.io.stud.studio.strategy.service;

import com.io.stud.studio.domain.DailyTodo;
import com.io.stud.studio.domain.StudyStage;
import com.io.stud.studio.domain.TodoStudyTip;
import com.io.stud.studio.home.repository.DailyTodoRepository;
import com.io.stud.studio.home.repository.StudyStageRepository;
import com.io.stud.studio.home.repository.TodoStudyTipRepository;
import com.io.stud.studio.session.entity.AiTutorSession;
import com.io.stud.studio.session.repository.AiTutorSessionRepository;
import com.io.stud.studio.strategy.entity.AiLearningStrategy;
import com.io.stud.studio.strategy.entity.AiStrategyGenerationJob;
import com.io.stud.studio.strategy.entity.AiWeeklyPlan;
import com.io.stud.studio.strategy.entity.AiWeeklySubjectPlan;
import com.io.stud.studio.strategy.entity.WeeklySubjectTask;
import com.io.stud.studio.strategy.repository.AiLearningStrategyRepository;
import com.io.stud.studio.strategy.repository.AiStrategyGenerationJobRepository;
import com.io.stud.studio.strategy.repository.AiWeeklyPlanRepository;
import com.io.stud.studio.strategy.repository.AiWeeklySubjectPlanRepository;
import com.io.stud.studio.subject.entity.SubjectTutor;
import com.io.stud.studio.subject.entity.SubjectTutorStatus;
import com.io.stud.studio.subject.repository.SubjectTutorRepository;
import com.io.stud.studio.user.entity.User;
import com.io.stud.studio.user.repository.UserRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * strategies/generate → strategies/{id}/save 흐름에서 실제로 만들어지는 상태(AiLearningStrategy +
 * AiWeeklyPlan/AiWeeklySubjectPlan)를 직접 구성한 뒤 saveStrategy 호출만으로
 * STUDY_STAGES/DAILY_TODOS/TODO_STUDY_TIPS가 채워지는지 검증한다.
 * OpenAI 호출은 이 테스트 범위 밖이므로 워커가 저장했을 결과물을 그대로 재현해 입력으로 사용한다.
 */
@SpringBootTest
@Transactional
class StrategyServiceSaveStrategyTest {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private AiTutorSessionRepository sessionRepository;
    @Autowired
    private SubjectTutorRepository subjectTutorRepository;
    @Autowired
    private AiStrategyGenerationJobRepository jobRepository;
    @Autowired
    private AiLearningStrategyRepository strategyRepository;
    @Autowired
    private AiWeeklyPlanRepository weeklyPlanRepository;
    @Autowired
    private AiWeeklySubjectPlanRepository weeklySubjectPlanRepository;
    @Autowired
    private StrategyService strategyService;
    @Autowired
    private StudyStageRepository studyStageRepository;
    @Autowired
    private DailyTodoRepository dailyTodoRepository;
    @Autowired
    private TodoStudyTipRepository todoStudyTipRepository;
    @PersistenceContext
    private EntityManager entityManager;

    @Test
    void saveStrategy_materializesStudyStagesAndDailyTodos() {
        LocalDate today = LocalDate.now();
        LocalDate examDate = today.plusDays(28);

        User user = userRepository.save(User.builder().name("테스트").email("test@stud.io").build());
        AiTutorSession session = sessionRepository.save(AiTutorSession.builder()
                .user(user).examType("수능").build());

        SubjectTutor korean = subjectTutorRepository.save(SubjectTutor.builder()
                .session(session).subjectCategory("국어").examDate(examDate)
                .displayOrder(0).status(SubjectTutorStatus.COMPLETED).build());
        SubjectTutor math = subjectTutorRepository.save(SubjectTutor.builder()
                .session(session).subjectCategory("수학").examDate(examDate)
                .displayOrder(1).status(SubjectTutorStatus.COMPLETED).build());

        AiStrategyGenerationJob job = jobRepository.save(AiStrategyGenerationJob.builder()
                .session(session).inputSnapshot("{}").build());
        job.markCompleted("resp-id");

        AiLearningStrategy strategy = strategyRepository.save(AiLearningStrategy.builder()
                .session(session).generationJob(job).title("전략 제목")
                .totalStudyMinutes(100).completedItemCount(0).studyStreakDays(0)
                .aiDiagnosis("진단").build());

        AiWeeklyPlan week1 = weeklyPlanRepository.save(AiWeeklyPlan.builder()
                .strategy(strategy).weekNumber(1).weekTitle("1주차").periodText("period")
                .durationDays(7).statusBadgeText("개념").weeklyGoal("목표")
                .totalProgressPercent(0).examDdays(List.of()).build());

        weeklySubjectPlanRepository.save(AiWeeklySubjectPlan.builder()
                .weeklyPlan(week1).subjectTutor(korean).subjectName("국어")
                .urgencyLevel("긴급").statusColor("red").firstCycleGoal("1회독")
                .summaryMethod("요약법").moreDescription("자세한 설명").startActionText("시작")
                .tasks(List.of(
                        new WeeklySubjectTask("1회독", "국어 지문 1회독"),
                        new WeeklySubjectTask("2회독", "국어 지문 2회독"),
                        new WeeklySubjectTask("오답노트", "국어 오답노트 정리")))
                .build());
        weeklySubjectPlanRepository.save(AiWeeklySubjectPlan.builder()
                .weeklyPlan(week1).subjectTutor(math).subjectName("수학")
                .urgencyLevel("주의").statusColor("orange").firstCycleGoal("개념정리")
                .summaryMethod("수학 요약법").moreDescription("수학 자세한 설명").startActionText("시작")
                .tasks(List.of(
                        new WeeklySubjectTask("개념", "수학 개념 정리"),
                        new WeeklySubjectTask("문제풀이", "수학 기출 문제풀이")))
                .build());

        // 실제 흐름에서는 generate(워커, 별도 트랜잭션)와 save(별도 요청, 새 영속성 컨텍스트)가
        // 서로 다른 세션에서 실행되므로, 픽스처를 DB에 반영하고 1차 캐시를 비워 그 경계를 재현한다.
        entityManager.flush();
        entityManager.clear();

        strategyService.saveStrategy(strategy.getId());

        AiLearningStrategy saved = strategyRepository.findById(strategy.getId()).orElseThrow();
        assertThat(saved.isSaved()).isTrue();

        List<StudyStage> stages = studyStageRepository.findBySessionIdOrderByStageNumberAsc(session.getId());
        assertThat(stages).hasSize(4);
        assertThat(stages.get(0).getStartDate()).isEqualTo(today);
        assertThat(stages.get(3).getEndDate()).isEqualTo(examDate);
        for (int i = 0; i < stages.size() - 1; i++) {
            assertThat(stages.get(i).getEndDate().plusDays(1)).isEqualTo(stages.get(i + 1).getStartDate());
        }

        StudyStage currentStage = studyStageRepository
                .findBySessionIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(session.getId(), today, today)
                .orElseThrow();
        assertThat(currentStage.getStageNumber()).isEqualTo(1);

        List<DailyTodo> koreanTodos = dailyTodoRepository.findByStageId(currentStage.getId()).stream()
                .filter(todo -> todo.getSubjectTutor().getId().equals(korean.getId()))
                .sorted(Comparator.comparing(DailyTodo::getTodoDate))
                .toList();
        assertThat(koreanTodos).hasSize(7);
        assertThat(koreanTodos.get(0).getTodoDate()).isEqualTo(today);
        assertThat(koreanTodos.get(0).getContent()).contains("국어");

        for (DailyTodo todo : koreanTodos) {
            List<TodoStudyTip> tips = todoStudyTipRepository.findByTodoIdOrderByDisplayOrderAsc(todo.getId());
            assertThat(tips).hasSize(2);
            assertThat(tips.get(0).getContent()).isEqualTo("요약법");
            assertThat(tips.get(1).getContent()).isEqualTo("자세한 설명");
        }

        List<DailyTodo> mathTodos = dailyTodoRepository.findByStageId(currentStage.getId()).stream()
                .filter(todo -> todo.getSubjectTutor().getId().equals(math.getId()))
                .toList();
        assertThat(mathTodos).hasSize(7);
    }
}
