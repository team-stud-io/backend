package com.io.stud.studio.home.repository;

import com.io.stud.studio.domain.TutorMessage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface TutorMessageRepository extends JpaRepository<TutorMessage, Long> {

    Optional<TutorMessage> findBySessionIdAndMessageDate(Long sessionId, LocalDate messageDate);

    void deleteBySessionId(Long sessionId);
}
