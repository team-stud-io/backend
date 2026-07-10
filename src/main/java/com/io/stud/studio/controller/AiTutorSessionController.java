package com.io.stud.studio.controller;

import com.io.stud.studio.common.response.ApiResponse;
import com.io.stud.studio.controller.dto.session.CreateSessionRequest;
import com.io.stud.studio.controller.dto.session.ExamDatesRequest;
import com.io.stud.studio.controller.dto.session.SessionDetailResponse;
import com.io.stud.studio.controller.dto.session.SessionResponse;
import com.io.stud.studio.controller.dto.subject.SubjectSummaryResponse;
import com.io.stud.studio.service.AiTutorSessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/ai-tutor-sessions")
@RequiredArgsConstructor
public class AiTutorSessionController {

    private final AiTutorSessionService sessionService;

    @Value("${app.temp-user-id}")
    private Long tempUserId; // TODO: 인증 연동 전까지 임시 고정값

    @PostMapping
    public ResponseEntity<ApiResponse<SessionResponse>> createSession(
            @RequestBody @Valid CreateSessionRequest request) {
        SessionResponse response = sessionService.createSession(tempUserId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }

    @GetMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<SessionDetailResponse>> getSessionDetail(@PathVariable Long sessionId) {
        return ResponseEntity.ok(ApiResponse.success(sessionService.getSessionDetail(sessionId)));
    }

    @PatchMapping("/{sessionId}")
    public ResponseEntity<ApiResponse<SessionResponse>> updateBasicInfo(
            @PathVariable Long sessionId, @RequestBody @Valid CreateSessionRequest request) {
        return ResponseEntity.ok(ApiResponse.success(sessionService.updateBasicInfo(sessionId, request)));
    }

    @PutMapping("/{sessionId}/exam-dates")
    public ResponseEntity<ApiResponse<List<SubjectSummaryResponse>>> setExamDates(
            @PathVariable Long sessionId, @RequestBody @Valid ExamDatesRequest request) {
        return ResponseEntity.ok(ApiResponse.success(sessionService.setExamDates(sessionId, request)));
    }
}
