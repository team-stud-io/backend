package com.io.stud.studio.subject.repository;

import com.io.stud.studio.subject.entity.SubjectScope;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubjectScopeRepository extends JpaRepository<SubjectScope, Long> {

    Optional<SubjectScope> findBySubjectTutorId(Long subjectTutorId);
}
