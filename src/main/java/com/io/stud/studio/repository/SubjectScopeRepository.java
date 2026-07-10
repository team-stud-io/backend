package com.io.stud.studio.repository;

import com.io.stud.studio.domain.SubjectScope;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubjectScopeRepository extends JpaRepository<SubjectScope, Long> {

    Optional<SubjectScope> findBySubjectTutorId(Long subjectTutorId);
}
