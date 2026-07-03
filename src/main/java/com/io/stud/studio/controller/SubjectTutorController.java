package com.io.stud.studio.controller;

import com.io.stud.studio.common.response.ApiResponse;
import com.io.stud.studio.controller.dto.subject.CompleteResponse;
import com.io.stud.studio.controller.dto.subject.CreateSubjectRequest;
import com.io.stud.studio.controller.dto.subject.GenerationStatusResponse;
import com.io.stud.studio.controller.dto.subject.ScheduleBlockResponse;
import com.io.stud.studio.controller.dto.subject.ScheduleRequest;
import com.io.stud.studio.controller.dto.subject.SubjectContentStyleRequest;
import com.io.stud.studio.controller.dto.subject.SubjectContentStyleResponse;
import com.io.stud.studio.controller.dto.subject.SubjectMaterialsRequest;
import com.io.stud.studio.controller.dto.subject.SubjectMaterialsResponse;
import com.io.stud.studio.controller.dto.subject.SubjectScopeRequest;
import com.io.stud.studio.controller.dto.subject.SubjectScopeResponse;
import com.io.stud.studio.controller.dto.subject.SubjectSummaryResponse;
import com.io.stud.studio.controller.dto.subject.SubjectTutorResponse;
import com.io.stud.studio.controller.dto.subject.UpdateSubjectRequest;
import com.io.stud.studio.controller.dto.subject.UploadedImageResponse;
import com.io.stud.studio.service.SubjectTutorService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class SubjectTutorController {

    private final SubjectTutorService subjectTutorService;

    @PostMapping("/api/v1/ai-tutor-sessions/{sessionId}/subjects")
    public ResponseEntity<ApiResponse<SubjectTutorResponse>> addSubject(
            @PathVariable Long sessionId, @RequestBody @Valid CreateSubjectRequest request) {
        SubjectTutorResponse response = subjectTutorService.addSubject(sessionId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping("/api/v1/ai-tutor-sessions/{sessionId}/subjects")
    public ResponseEntity<ApiResponse<List<SubjectSummaryResponse>>> listSubjects(@PathVariable Long sessionId) {
        return ResponseEntity.ok(ApiResponse.success(subjectTutorService.listSubjects(sessionId)));
    }

    @PatchMapping("/api/v1/ai-tutor-sessions/{sessionId}/subjects/{subjectId}")
    public ResponseEntity<ApiResponse<SubjectTutorResponse>> updateSubjectName(
            @PathVariable Long sessionId, @PathVariable Long subjectId,
            @RequestBody UpdateSubjectRequest request) {
        return ResponseEntity.ok(
                ApiResponse.success(subjectTutorService.updateSubjectName(sessionId, subjectId, request)));
    }

    @DeleteMapping("/api/v1/ai-tutor-sessions/{sessionId}/subjects/{subjectId}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long sessionId, @PathVariable Long subjectId) {
        subjectTutorService.deleteSubject(sessionId, subjectId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/v1/subjects/{subjectId}/scope")
    public ResponseEntity<ApiResponse<SubjectScopeResponse>> saveScope(
            @PathVariable Long subjectId, @RequestBody @Valid SubjectScopeRequest request) {
        return ResponseEntity.ok(ApiResponse.success(subjectTutorService.saveScope(subjectId, request)));
    }

    @PutMapping("/api/v1/subjects/{subjectId}/content-style")
    public ResponseEntity<ApiResponse<SubjectContentStyleResponse>> saveContentStyle(
            @PathVariable Long subjectId, @RequestBody @Valid SubjectContentStyleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(subjectTutorService.saveContentStyle(subjectId, request)));
    }

    @PutMapping("/api/v1/subjects/{subjectId}/materials")
    public ResponseEntity<ApiResponse<SubjectMaterialsResponse>> saveMaterials(
            @PathVariable Long subjectId, @RequestBody @Valid SubjectMaterialsRequest request) {
        return ResponseEntity.ok(ApiResponse.success(subjectTutorService.saveMaterials(subjectId, request)));
    }

    @PostMapping(
            value = "/api/v1/subjects/{subjectId}/materials/images",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<UploadedImageResponse>> uploadImage(
            @PathVariable Long subjectId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("image_type") String imageType) {
        UploadedImageResponse response = subjectTutorService.uploadImage(subjectId, file, imageType);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @DeleteMapping("/api/v1/subjects/{subjectId}/materials/images/{imageId}")
    public ResponseEntity<Void> deleteImage(@PathVariable Long subjectId, @PathVariable Long imageId) {
        subjectTutorService.deleteImage(subjectId, imageId);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/api/v1/subjects/{subjectId}/schedule")
    public ResponseEntity<ApiResponse<List<ScheduleBlockResponse>>> saveSchedule(
            @PathVariable Long subjectId, @RequestBody @Valid ScheduleRequest request) {
        return ResponseEntity.ok(ApiResponse.success(subjectTutorService.saveSchedule(subjectId, request)));
    }

    @PostMapping("/api/v1/subjects/{subjectId}/complete")
    public ResponseEntity<ApiResponse<CompleteResponse>> complete(@PathVariable Long subjectId) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(subjectTutorService.complete(subjectId)));
    }

    @GetMapping("/api/v1/subjects/{subjectId}/generation-status")
    public ResponseEntity<ApiResponse<GenerationStatusResponse>> getGenerationStatus(@PathVariable Long subjectId) {
        return ResponseEntity.ok(ApiResponse.success(subjectTutorService.getGenerationStatus(subjectId)));
    }
}
