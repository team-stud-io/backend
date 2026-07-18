package com.io.stud.studio.home.repository;

import com.io.stud.studio.domain.TodoStudyTip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TodoStudyTipRepository extends JpaRepository<TodoStudyTip, Long> {

    List<TodoStudyTip> findByTodoIdOrderByDisplayOrderAsc(Long todoId);
}
