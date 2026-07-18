package com.io.stud.studio.home.service;

import com.io.stud.studio.domain.DailyTodo;
import com.io.stud.studio.domain.StudyStage;
import com.io.stud.studio.home.repository.DailyTodoRepository;
import com.io.stud.studio.home.repository.StudyStageRepository;
import com.io.stud.studio.session.entity.AiTutorSession;
import com.io.stud.studio.session.repository.AiTutorSessionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class HomeDailyBatchScheduler {

    private final AiTutorSessionRepository sessionRepository;
    private final StudyStageRepository studyStageRepository;
    private final DailyTodoRepository dailyTodoRepository;

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void runNightlyCarryOver() {
        for (AiTutorSession session : sessionRepository.findAll()) {
            LocalDate newToday = session.resolveToday();
            LocalDate oldToday = newToday.minusDays(1);
            int carriedOver = carryOverIncompleteTodos(session, oldToday, newToday);
            if (carriedOver > 0) {
                log.info("스테이지 이월 처리. sessionId={}, {} -> {}, count={}",
                        session.getId(), oldToday, newToday, carriedOver);
            }
        }
    }

    /**
     * fromDate(이전 "오늘")에 완료되지 않은 투두를 toDate(새 "오늘")로 이월한다.
     * toDate가 다음 스테이지에 속하면 투두의 스테이지도 함께 옮긴다.
     */
    @Transactional
    public int carryOverIncompleteTodos(AiTutorSession session, LocalDate fromDate, LocalDate toDate) {
        Optional<StudyStage> fromStage = studyStageRepository
                .findBySessionIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(session.getId(), fromDate, fromDate);
        if (fromStage.isEmpty()) {
            return 0;
        }

        List<DailyTodo> incomplete = dailyTodoRepository
                .findByStageIdAndTodoDateOrderByDisplayOrderAsc(fromStage.get().getId(), fromDate).stream()
                .filter(todo -> !todo.isCompleted())
                .toList();
        if (incomplete.isEmpty()) {
            return 0;
        }

        StudyStage toStage = studyStageRepository
                .findBySessionIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(session.getId(), toDate, toDate)
                .orElse(fromStage.get());

        incomplete.forEach(todo -> todo.carryOverTo(toStage, toDate));
        return incomplete.size();
    }
}
