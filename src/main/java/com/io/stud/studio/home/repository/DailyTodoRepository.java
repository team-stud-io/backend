package com.io.stud.studio.home.repository;

import com.io.stud.studio.domain.DailyTodo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface DailyTodoRepository extends JpaRepository<DailyTodo, Long> {

    List<DailyTodo> findByStageIdAndTodoDateOrderByDisplayOrderAsc(Long stageId, LocalDate todoDate);

    List<DailyTodo> findByStageId(Long stageId);
}
