package com.io.stud.studio.repository;

import com.io.stud.studio.domain.SubjectMaterial;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubjectMaterialRepository extends JpaRepository<SubjectMaterial, Long> {

    Optional<SubjectMaterial> findBySubjectTutorId(Long subjectTutorId);
}
