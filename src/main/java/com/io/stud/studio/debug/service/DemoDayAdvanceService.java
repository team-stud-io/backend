package com.io.stud.studio.debug.service;

import com.io.stud.studio.common.exception.CustomException;
import com.io.stud.studio.debug.dto.AdvanceDayResponse;
import com.io.stud.studio.home.service.HomeDailyBatchScheduler;
import com.io.stud.studio.session.entity.AiTutorSession;
import com.io.stud.studio.session.repository.AiTutorSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

/**
 * 데모/개발용: 실제 자정을 기다리지 않고 데모 세션의 "오늘"을 하루 앞당겨,
 * HomeDailyBatchScheduler의 스테이지 이월 로직을 즉시 시연할 수 있게 한다.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class DemoDayAdvanceService {

    private final AiTutorSessionRepository sessionRepository;
    private final HomeDailyBatchScheduler homeDailyBatchScheduler;

    public AdvanceDayResponse advanceDay(Long userId) {
        AiTutorSession session = sessionRepository.findTopByUserIdOrderByCreatedAtDesc(userId)
                .orElseThrow(() -> CustomException.notFound("데모 세션을 찾을 수 없습니다. 먼저 /debug/seed-home을 호출하세요."));

        LocalDate oldToday = session.resolveToday();
        session.advanceDay();
        LocalDate newToday = session.resolveToday();

        int carriedOverCount = homeDailyBatchScheduler.carryOverIncompleteTodos(session, oldToday, newToday);

        return new AdvanceDayResponse(session.getId(), newToday, carriedOverCount);
    }
}
