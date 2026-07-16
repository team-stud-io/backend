package com.io.stud.studio.home.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class HomeDailyBatchScheduler {

    @Scheduled(cron = "0 0 0 * * *")
    public void carryOverIncompleteTodos() {
        // TODO: 자정 기준 배치. 스테이지 종료일이 지나면 해당 스테이지의 미완료 DAILY_TODOS를
        // 다음 스테이지 첫날의 todo_date로 이월하고 carried_over=true로 표시해야 함.
    }
}
