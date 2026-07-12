package com.io.stud.studio.subject.repository;

import com.io.stud.studio.subject.entity.SubjectContentStyle;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubjectContentStyleRepository extends JpaRepository<SubjectContentStyle, Long> {

    Optional<SubjectContentStyle> findBySubjectTutorId(Long subjectTutorId);
}
