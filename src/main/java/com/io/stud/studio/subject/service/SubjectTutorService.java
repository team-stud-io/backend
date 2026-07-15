package com.io.stud.studio.subject.service;

import com.io.stud.studio.common.exception.CustomException;
import com.io.stud.studio.common.file.FileStorage;
import com.io.stud.studio.common.validation.ImageType;
import com.io.stud.studio.common.validation.SubjectCategory;
import com.io.stud.studio.subject.dto.CompleteResponse;
import com.io.stud.studio.subject.dto.CreateSubjectRequest;
import com.io.stud.studio.subject.dto.GenerationStatusResponse;
import com.io.stud.studio.subject.dto.ScheduleBlockRequest;
import com.io.stud.studio.subject.dto.ScheduleBlockResponse;
import com.io.stud.studio.subject.dto.ScheduleRequest;
import com.io.stud.studio.subject.dto.SubjectContentStyleRequest;
import com.io.stud.studio.subject.dto.SubjectContentStyleResponse;
import com.io.stud.studio.subject.dto.SubjectMaterialsRequest;
import com.io.stud.studio.subject.dto.SubjectMaterialsResponse;
import com.io.stud.studio.subject.dto.SubjectScopeRequest;
import com.io.stud.studio.subject.dto.SubjectScopeResponse;
import com.io.stud.studio.subject.dto.SubjectSummaryResponse;
import com.io.stud.studio.subject.dto.SubjectTutorResponse;
import com.io.stud.studio.subject.dto.UpdateSubjectRequest;
import com.io.stud.studio.subject.dto.UploadedImageResponse;
import com.io.stud.studio.session.entity.AiTutorSession;
import com.io.stud.studio.subject.entity.SubjectContentStyle;
import com.io.stud.studio.subject.entity.SubjectMaterial;
import com.io.stud.studio.subject.entity.SubjectSchedule;
import com.io.stud.studio.subject.entity.SubjectScope;
import com.io.stud.studio.subject.entity.SubjectTutor;
import com.io.stud.studio.subject.entity.SubjectTutorStatus;
import com.io.stud.studio.subject.entity.UploadedImage;
import com.io.stud.studio.session.repository.AiTutorSessionRepository;
import com.io.stud.studio.subject.repository.SubjectContentStyleRepository;
import com.io.stud.studio.subject.repository.SubjectMaterialRepository;
import com.io.stud.studio.subject.repository.SubjectScheduleRepository;
import com.io.stud.studio.subject.repository.SubjectScopeRepository;
import com.io.stud.studio.subject.repository.SubjectTutorRepository;
import com.io.stud.studio.subject.repository.UploadedImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class SubjectTutorService {

    private static final int MAX_SUBJECTS_PER_SESSION = 10;
    private static final Set<String> UPLOADABLE_CONTENT_TYPES = Set.of("image/jpeg", "image/png");

    private final AiTutorSessionRepository sessionRepository;
    private final SubjectTutorRepository subjectTutorRepository;
    private final SubjectScopeRepository subjectScopeRepository;
    private final SubjectContentStyleRepository subjectContentStyleRepository;
    private final SubjectMaterialRepository subjectMaterialRepository;
    private final UploadedImageRepository uploadedImageRepository;
    private final SubjectScheduleRepository subjectScheduleRepository;
    private final FileStorage fileStorage;
    private final SubjectSummaryMapper subjectSummaryMapper;

    @Transactional
    public SubjectTutorResponse addSubject(Long sessionId, CreateSubjectRequest request) {
        AiTutorSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> CustomException.notFound("세션을 찾을 수 없습니다."));

        if (!SubjectCategory.isValid(request.subjectCategory())) {
            throw CustomException.invalidRequest("잘못된 과목 분류입니다.", "subject_category");
        }
        String customSubjectName = normalizeSubjectName(request.customSubjectName());
        if (subjectTutorRepository.countBySessionId(sessionId) >= MAX_SUBJECTS_PER_SESSION) {
            throw CustomException.conflict("과목은 세션당 최대 10개까지 추가할 수 있습니다.");
        }
        if (isDuplicateSubject(sessionId, request.subjectCategory(), customSubjectName, null)) {
            throw CustomException.conflict("이미 추가된 과목입니다.", "subject_category");
        }

        int nextOrder = (int) subjectTutorRepository.countBySessionId(sessionId);
        SubjectTutor subjectTutor = subjectTutorRepository.save(SubjectTutor.builder()
                .session(session)
                .subjectCategory(request.subjectCategory())
                .customSubjectName(customSubjectName)
                .detailSubject(customSubjectName)
                .displayOrder(nextOrder)
                .status(SubjectTutorStatus.INPUT_IN_PROGRESS)
                .build());

        return toSubjectTutorResponse(subjectTutor);
    }

    public List<SubjectSummaryResponse> listSubjects(Long sessionId) {
        if (!sessionRepository.existsById(sessionId)) {
            throw CustomException.notFound("세션을 찾을 수 없습니다.");
        }
        return subjectTutorRepository.findBySessionIdOrderByDisplayOrderAsc(sessionId).stream()
                .map(subjectSummaryMapper::toResponse)
                .toList();
    }

    @Transactional
    public SubjectTutorResponse updateSubjectName(Long sessionId, Long subjectId, UpdateSubjectRequest request) {
        SubjectTutor subjectTutor = subjectTutorRepository.findByIdAndSessionId(subjectId, sessionId)
                .orElseThrow(() -> CustomException.notFound("과목을 찾을 수 없습니다."));
        String customSubjectName = normalizeSubjectName(request.customSubjectName());
        if (isDuplicateSubject(sessionId, subjectTutor.getSubjectCategory(), customSubjectName, subjectId)) {
            throw CustomException.conflict("이미 추가된 과목입니다.", "subject_category");
        }
        subjectTutor.updateName(customSubjectName, normalizeSubjectName(request.detailSubject()));
        return toSubjectTutorResponse(subjectTutor);
    }

    @Transactional
    public void deleteSubject(Long sessionId, Long subjectId) {
        SubjectTutor subjectTutor = subjectTutorRepository.findByIdAndSessionId(subjectId, sessionId)
                .orElseThrow(() -> CustomException.notFound("과목을 찾을 수 없습니다."));
        if (subjectTutor.getStatus() == SubjectTutorStatus.GENERATING
                || subjectTutor.getStatus() == SubjectTutorStatus.COMPLETED) {
            throw CustomException.conflict("생성중이거나 완료된 과목은 삭제할 수 없습니다.");
        }
        subjectTutorRepository.delete(subjectTutor);
    }

    @Transactional
    public SubjectScopeResponse saveScope(Long subjectId, SubjectScopeRequest request) {
        SubjectTutor subjectTutor = getSubjectTutor(subjectId);
        subjectTutor.updateDetailSubject(request.detailSubject());

        SubjectScope scope = subjectScopeRepository.findBySubjectTutorId(subjectId)
                .map(existing -> {
                    existing.update(request.examRange(), request.progressPercent(), request.targetGrade(),
                            request.prevGrade(), request.confidenceLevel(), request.weakPoints());
                    return existing;
                })
                .orElseGet(() -> subjectScopeRepository.save(SubjectScope.builder()
                        .subjectTutor(subjectTutor)
                        .examRange(request.examRange())
                        .progressPercent(request.progressPercent())
                        .targetGrade(request.targetGrade())
                        .prevGrade(request.prevGrade())
                        .confidenceLevel(request.confidenceLevel())
                        .weakPoints(request.weakPoints())
                        .build()));

        return new SubjectScopeResponse(subjectTutor.getDetailSubject(), scope.getExamRange(),
                scope.getProgressPercent(), scope.getTargetGrade(), scope.getPrevGrade(),
                scope.getConfidenceLevel(), scope.getWeakPoints());
    }

    @Transactional
    public SubjectContentStyleResponse saveContentStyle(Long subjectId, SubjectContentStyleRequest request) {
        SubjectTutor subjectTutor = getSubjectTutor(subjectId);
        SubjectContentStyle contentStyle = subjectContentStyleRepository.findBySubjectTutorId(subjectId)
                .map(existing -> {
                    existing.update(request.examFocus(), request.essayRatioPercent(), request.difficultyLevel(),
                            request.teacherMemo(), request.mockExamSimilarity(), request.priorityMaterial(),
                            request.textbookMemorizationImportance(), request.supplementaryVariation(),
                            request.externalPassageFrequency(), request.memorizationVsApplication(),
                            request.graphProblemFrequency(), request.calculationProblemRatio(),
                            request.conceptVsPrinciple());
                    return existing;
                })
                .orElseGet(() -> subjectContentStyleRepository.save(SubjectContentStyle.builder()
                        .subjectTutor(subjectTutor)
                        .examFocus(request.examFocus())
                        .essayRatioPercent(request.essayRatioPercent())
                        .difficultyLevel(request.difficultyLevel())
                        .teacherMemo(request.teacherMemo())
                        .mockExamSimilarity(request.mockExamSimilarity())
                        .priorityMaterial(request.priorityMaterial())
                        .textbookMemorizationImportance(request.textbookMemorizationImportance())
                        .supplementaryVariation(request.supplementaryVariation())
                        .externalPassageFrequency(request.externalPassageFrequency())
                        .memorizationVsApplication(request.memorizationVsApplication())
                        .graphProblemFrequency(request.graphProblemFrequency())
                        .calculationProblemRatio(request.calculationProblemRatio())
                        .conceptVsPrinciple(request.conceptVsPrinciple())
                        .build()));

        return toContentStyleResponse(contentStyle);
    }

    @Transactional
    public SubjectMaterialsResponse saveMaterials(Long subjectId, SubjectMaterialsRequest request) {
        SubjectTutor subjectTutor = getSubjectTutor(subjectId);
        SubjectMaterial material = subjectMaterialRepository.findBySubjectTutorId(subjectId)
                .map(existing -> {
                    existing.update(request.materialTypes(), request.textbookPublisher(),
                            request.problemBookName(), request.printPageCount());
                    return existing;
                })
                .orElseGet(() -> subjectMaterialRepository.save(SubjectMaterial.builder()
                        .subjectTutor(subjectTutor)
                        .materialTypes(request.materialTypes())
                        .textbookPublisher(request.textbookPublisher())
                        .problemBookName(request.problemBookName())
                        .printPageCount(request.printPageCount())
                        .build()));

        return new SubjectMaterialsResponse(material.getMaterialTypes(), material.getTextbookPublisher(),
                material.getProblemBookName(), material.getPrintPageCount());
    }

    @Transactional
    public UploadedImageResponse uploadImage(Long subjectId, MultipartFile file, String imageType) {
        SubjectTutor subjectTutor = getSubjectTutor(subjectId);

        if (!ImageType.isValid(imageType)) {
            throw CustomException.invalidRequest("잘못된 이미지 타입입니다.", "image_type");
        }
        if (file == null || file.isEmpty()) {
            throw CustomException.invalidRequest("업로드할 파일이 없습니다.", "file");
        }
        String contentType = file.getContentType();
        if (contentType == null || !UPLOADABLE_CONTENT_TYPES.contains(contentType)) {
            throw CustomException.unsupportedFileType("JPG, PNG 파일만 업로드할 수 있습니다.");
        }

        String fileUrl = fileStorage.upload(file, "subject-tutors/" + subjectId);
        UploadedImage uploadedImage = uploadedImageRepository.save(UploadedImage.builder()
                .subjectTutor(subjectTutor)
                .imageType(imageType)
                .fileUrl(fileUrl)
                .build());

        return toUploadedImageResponse(uploadedImage);
    }

    @Transactional
    public void deleteImage(Long subjectId, Long imageId) {
        UploadedImage image = uploadedImageRepository.findByIdAndSubjectTutorId(imageId, subjectId)
                .orElseThrow(() -> CustomException.notFound("이미지를 찾을 수 없습니다."));
        fileStorage.delete(image.getFileUrl());
        uploadedImageRepository.delete(image);
    }

    @Transactional
    public List<ScheduleBlockResponse> saveSchedule(Long subjectId, ScheduleRequest request) {
        SubjectTutor subjectTutor = getSubjectTutor(subjectId);
        subjectScheduleRepository.deleteBySubjectTutorId(subjectId);

        List<ScheduleBlockRequest> blocks = request.blocks() == null ? List.of() : request.blocks();
        List<SubjectSchedule> saved = blocks.stream()
                .map(block -> subjectScheduleRepository.save(SubjectSchedule.builder()
                        .subjectTutor(subjectTutor)
                        .dayOfWeek(block.dayOfWeek())
                        .startTime(block.startTime())
                        .endTime(block.endTime())
                        .build()))
                .toList();

        return saved.stream().map(this::toScheduleBlockResponse).toList();
    }

    @Transactional
    public CompleteResponse complete(Long subjectId) {
        SubjectTutor subjectTutor = getSubjectTutor(subjectId);
        if (subjectTutor.getStatus() == SubjectTutorStatus.GENERATING) {
            throw CustomException.conflict("이미 생성중인 과목입니다.");
        }

        SubjectScope scope = subjectScopeRepository.findBySubjectTutorId(subjectId).orElse(null);
        if (scope == null || scope.getExamRange() == null || scope.getExamRange().isBlank()) {
            throw CustomException.invalidRequest("시험 범위를 먼저 입력해주세요.", "exam_range");
        }

        subjectTutor.changeStatus(SubjectTutorStatus.GENERATING);
        // TODO: AI 튜터 생성 트리거 연동 필요 (결과화면/전략 도메인 준비 후 연결)

        return new CompleteResponse(subjectTutor.getId(), subjectTutor.getStatus());
    }

    public GenerationStatusResponse getGenerationStatus(Long subjectId) {
        SubjectTutor subjectTutor = getSubjectTutor(subjectId);
        LocalDateTime completedAt =
                subjectTutor.getStatus() == SubjectTutorStatus.COMPLETED ? subjectTutor.getUpdatedAt() : null;
        return new GenerationStatusResponse(subjectTutor.getId(), subjectTutor.getStatus(), completedAt);
    }

    private SubjectTutor getSubjectTutor(Long subjectId) {
        return subjectTutorRepository.findById(subjectId)
                .orElseThrow(() -> CustomException.notFound("과목을 찾을 수 없습니다."));
    }

    private boolean isDuplicateSubject(
            Long sessionId, String subjectCategory, String customSubjectName, Long excludedSubjectId) {
        String normalizedCustomSubjectName = normalizeSubjectName(customSubjectName);
        return subjectTutorRepository.findBySessionIdOrderByDisplayOrderAsc(sessionId).stream()
                .filter(subject -> excludedSubjectId == null || !subject.getId().equals(excludedSubjectId))
                .filter(subject -> subject.getSubjectCategory().equals(subjectCategory))
                .anyMatch(subject -> Objects.equals(
                        normalizeSubjectName(subject.getCustomSubjectName()), normalizedCustomSubjectName));
    }

    private String normalizeSubjectName(String subjectName) {
        if (subjectName == null || subjectName.isBlank()) {
            return null;
        }
        return subjectName.trim();
    }

    private SubjectTutorResponse toSubjectTutorResponse(SubjectTutor subjectTutor) {
        return new SubjectTutorResponse(subjectTutor.getId(), subjectTutor.getSubjectCategory(),
                subjectTutor.getCustomSubjectName(), subjectTutor.getDetailSubject(), subjectTutor.getExamDate(),
                subjectTutor.getStatus(), subjectTutor.getDisplayOrder());
    }

    private SubjectContentStyleResponse toContentStyleResponse(SubjectContentStyle style) {
        return new SubjectContentStyleResponse(style.getExamFocus(), style.getEssayRatioPercent(),
                style.getDifficultyLevel(), style.getTeacherMemo(), style.getMockExamSimilarity(),
                style.getPriorityMaterial(), style.getTextbookMemorizationImportance(),
                style.getSupplementaryVariation(), style.getExternalPassageFrequency(),
                style.getMemorizationVsApplication(), style.getGraphProblemFrequency(),
                style.getCalculationProblemRatio(), style.getConceptVsPrinciple());
    }

    private UploadedImageResponse toUploadedImageResponse(UploadedImage image) {
        return new UploadedImageResponse(
                image.getId(), image.getImageType(), image.getFileUrl(), image.isAiAnalyzed());
    }

    private ScheduleBlockResponse toScheduleBlockResponse(SubjectSchedule schedule) {
        return new ScheduleBlockResponse(
                schedule.getId(), schedule.getDayOfWeek(), schedule.getStartTime(), schedule.getEndTime());
    }
}
