package com.io.stud.studio.repository;

import com.io.stud.studio.domain.UploadedImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UploadedImageRepository extends JpaRepository<UploadedImage, Long> {

    List<UploadedImage> findBySubjectTutorId(Long subjectTutorId);

    Optional<UploadedImage> findByIdAndSubjectTutorId(Long id, Long subjectTutorId);
}
