package com.io.stud.studio.home.repository;

import com.io.stud.studio.domain.StudyStage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StudyStageRepository extends JpaRepository<StudyStage, Long> {

    List<StudyStage> findBySessionIdOrderByStageNumberAsc(Long sessionId);

    Optional<StudyStage> findBySessionIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
            Long sessionId, LocalDate startDate, LocalDate endDate);

    Optional<StudyStage> findBySessionIdAndStageNumber(Long sessionId, int stageNumber);
}
