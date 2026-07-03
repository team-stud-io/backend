package com.io.stud.studio.repository;

import com.io.stud.studio.domain.SubjectSchedule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SubjectScheduleRepository extends JpaRepository<SubjectSchedule, Long> {

    List<SubjectSchedule> findBySubjectTutorId(Long subjectTutorId);

    void deleteBySubjectTutorId(Long subjectTutorId);
}
