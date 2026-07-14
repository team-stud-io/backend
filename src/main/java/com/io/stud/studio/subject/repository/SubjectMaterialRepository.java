package com.io.stud.studio.subject.repository;

import com.io.stud.studio.subject.entity.SubjectMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubjectMaterialRepository extends JpaRepository<SubjectMaterial, Long> {

    Optional<SubjectMaterial> findBySubjectTutorId(Long subjectTutorId);
}
