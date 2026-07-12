package com.io.stud.studio.subject.repository;

import com.io.stud.studio.subject.entity.SubjectTutor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface SubjectTutorRepository extends JpaRepository<SubjectTutor, Long> {

    List<SubjectTutor> findBySessionIdOrderByDisplayOrderAsc(Long sessionId);

    Optional<SubjectTutor> findByIdAndSessionId(Long id, Long sessionId);

    long countBySessionId(Long sessionId);

    boolean existsBySessionIdAndSubjectCategory(Long sessionId, String subjectCategory);

    boolean existsBySessionIdAndSubjectCategoryAndCustomSubjectName(
            Long sessionId, String subjectCategory, String customSubjectName);
}
