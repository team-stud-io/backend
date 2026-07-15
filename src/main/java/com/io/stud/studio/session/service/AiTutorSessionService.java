package com.io.stud.studio.session.service;

import com.io.stud.studio.common.exception.CustomException;
import com.io.stud.studio.common.validation.ExamType;
import com.io.stud.studio.common.validation.SubjectCategory;
import com.io.stud.studio.session.dto.CreateSessionRequest;
import com.io.stud.studio.session.dto.ExamDateAssignmentRequest;
import com.io.stud.studio.session.dto.ExamDatesRequest;
import com.io.stud.studio.session.dto.SessionDetailResponse;
import com.io.stud.studio.session.dto.SessionResponse;
import com.io.stud.studio.subject.dto.SubjectSummaryResponse;
import com.io.stud.studio.session.entity.AiTutorSession;
import com.io.stud.studio.subject.entity.SubjectTutor;
import com.io.stud.studio.subject.entity.SubjectTutorStatus;
import com.io.stud.studio.user.entity.User;
import com.io.stud.studio.session.repository.AiTutorSessionRepository;
import com.io.stud.studio.subject.repository.SubjectTutorRepository;
import com.io.stud.studio.subject.service.SubjectSummaryMapper;
import com.io.stud.studio.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AiTutorSessionService {

    private final UserRepository userRepository;
    private final AiTutorSessionRepository sessionRepository;
    private final SubjectTutorRepository subjectTutorRepository;
    private final SubjectSummaryMapper subjectSummaryMapper;

    @Transactional
    public SessionResponse createSession(Long userId, CreateSessionRequest request) {
        // TODO: 인증 연동 전까지 임시로 사용자가 없으면 자동 생성. 인증 붙이면 findById 실패 시 NotFoundException으로 되돌릴 것.
        User user = userRepository.findById(userId)
                .orElseGet(() -> userRepository.save(User.builder()
                        .name("테스트 사용자")
                        .email("test-user@stud.io")
                        .build()));
        validateExamType(request.examType());

        AiTutorSession session = sessionRepository.save(AiTutorSession.builder()
                .user(user)
                .examType(request.examType())
                .semester(request.semester())
                .examRound(request.examRound())
                .goal(request.goal())
                .build());

        return toSessionResponse(session);
    }

    public SessionDetailResponse getSessionDetail(Long sessionId) {
        AiTutorSession session = sessionRepository.findWithSubjectTutorsById(sessionId)
                .orElseThrow(() -> CustomException.notFound("세션을 찾을 수 없습니다."));

        List<SubjectSummaryResponse> subjects = session.getSubjectTutors().stream()
                .sorted(Comparator.comparingInt(SubjectTutor::getDisplayOrder))
                .map(subjectSummaryMapper::toResponse)
                .toList();

        return new SessionDetailResponse(
                session.getId(), session.getExamType(), session.getSemester(), session.getExamRound(),
                session.getGoal(), session.getCreatedAt(), session.getUpdatedAt(), subjects
        );
    }

    @Transactional
    public SessionResponse updateBasicInfo(Long sessionId, CreateSessionRequest request) {
        AiTutorSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> CustomException.notFound("세션을 찾을 수 없습니다."));
        validateExamType(request.examType());

        session.updateBasicInfo(request.examType(), request.semester(), request.examRound(), request.goal());
        return toSessionResponse(session);
    }

    @Transactional
    public List<SubjectSummaryResponse> setExamDates(Long sessionId, ExamDatesRequest request) {
        AiTutorSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> CustomException.notFound("세션을 찾을 수 없습니다."));

        List<ExamDateAssignmentRequest> assignments = request.assignments() == null
                ? List.of() : request.assignments();

        return assignments.stream()
                .map(assignment -> assignExamDate(session, assignment))
                .map(subjectSummaryMapper::toResponse)
                .toList();
    }

    private SubjectTutor assignExamDate(AiTutorSession session, ExamDateAssignmentRequest assignment) {
        validateSubjectCategory(assignment.subjectCategory());
        String customSubjectName = normalizeSubjectName(assignment.customSubjectName());

        SubjectTutor subjectTutor = findMatchingSubjectTutor(
                session.getId(), assignment.subjectCategory(), customSubjectName)
                .orElseGet(() -> {
                    int nextOrder = (int) subjectTutorRepository.countBySessionId(session.getId());
                    return subjectTutorRepository.save(SubjectTutor.builder()
                            .session(session)
                            .subjectCategory(assignment.subjectCategory())
                            .customSubjectName(customSubjectName)
                            .detailSubject(customSubjectName)
                            .displayOrder(nextOrder)
                            .status(SubjectTutorStatus.INPUT_IN_PROGRESS)
                            .build());
                });

        subjectTutor.updateExamDate(assignment.date());
        return subjectTutor;
    }

    private Optional<SubjectTutor> findMatchingSubjectTutor(
            Long sessionId, String subjectCategory, String customSubjectName) {
        String normalizedCustomSubjectName = normalizeSubjectName(customSubjectName);
        return subjectTutorRepository.findBySessionIdOrderByDisplayOrderAsc(sessionId).stream()
                .filter(tutor -> tutor.getSubjectCategory().equals(subjectCategory))
                .filter(tutor -> Objects.equals(
                        normalizeSubjectName(tutor.getCustomSubjectName()), normalizedCustomSubjectName))
                .findFirst();
    }

    private void validateExamType(String examType) {
        if (!ExamType.isValid(examType)) {
            throw CustomException.invalidRequest("잘못된 시험 유형입니다.", "exam_type");
        }
    }

    private void validateSubjectCategory(String subjectCategory) {
        if (!SubjectCategory.isValid(subjectCategory)) {
            throw CustomException.invalidRequest("잘못된 과목 분류입니다.", "subject_category");
        }
    }

    private String normalizeSubjectName(String subjectName) {
        if (subjectName == null || subjectName.isBlank()) {
            return null;
        }
        return subjectName.trim();
    }

    private SessionResponse toSessionResponse(AiTutorSession session) {
        return new SessionResponse(
                session.getId(), session.getExamType(), session.getSemester(), session.getExamRound(),
                session.getGoal(), session.getCreatedAt(), session.getUpdatedAt()
        );
    }
}
