package com.io.stud.studio.home.repository;

import com.io.stud.studio.domain.DailyReflection;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface DailyReflectionRepository extends JpaRepository<DailyReflection, Long> {

    Optional<DailyReflection> findBySessionIdAndReflectionDate(Long sessionId, LocalDate reflectionDate);

    boolean existsBySessionIdAndReflectionDate(Long sessionId, LocalDate reflectionDate);

    void deleteBySessionId(Long sessionId);
}
