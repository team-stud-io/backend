package com.io.stud.studio.repository;

import com.io.stud.studio.domain.AiTutorSession;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AiTutorSessionRepository extends JpaRepository<AiTutorSession, Long> {

    @EntityGraph(attributePaths = "subjectTutors")
    Optional<AiTutorSession> findWithSubjectTutorsById(Long id);
}
