package com.io.stud.studio.strategy.controller;

import com.io.stud.studio.common.response.ApiResponse;
import com.io.stud.studio.strategy.dto.DDayPlanResponse;
import com.io.stud.studio.strategy.dto.LearningStrategyResponse;
import com.io.stud.studio.strategy.dto.PlannerApplyRequest;
import com.io.stud.studio.strategy.dto.PlannerApplyResponse;
import com.io.stud.studio.strategy.dto.StrategyGenerationJobResponse;
import com.io.stud.studio.strategy.dto.StrategyGenerationStartResponse;
import com.io.stud.studio.strategy.dto.SubjectStrategyDetailResponse;
import com.io.stud.studio.strategy.service.StrategyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/")
public class StrategyController {

    private final StrategyService strategyService;

    @PostMapping("/ai-tutor-sessions/{sessionId}/strategies/generate")
    public ResponseEntity<ApiResponse<StrategyGenerationStartResponse>> generate(@PathVariable Long sessionId) {
        return ResponseEntity.status(HttpStatus.ACCEPTED)
                .body(ApiResponse.success(strategyService.startGeneration(sessionId)));
    }

    @GetMapping("/strategy-generation-jobs/{jobId}")
    public ResponseEntity<ApiResponse<StrategyGenerationJobResponse>> getJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(ApiResponse.success(strategyService.getJob(jobId)));
    }

    @GetMapping("/ai-tutor-sessions/{sessionId}/strategies/latest")
    public ResponseEntity<ApiResponse<LearningStrategyResponse>> getLatestStrategy(@PathVariable Long sessionId) {
        return ResponseEntity.ok(ApiResponse.success(strategyService.getLatestStrategy(sessionId)));
    }

    @GetMapping("/strategies/{strategyId}/d-day-plan")
    public ResponseEntity<ApiResponse<DDayPlanResponse>> getDDayPlan(
            @PathVariable Long strategyId,
            @RequestParam(defaultValue = "1") int week) {
        return ResponseEntity.ok(ApiResponse.success(strategyService.getDDayPlan(strategyId, week)));
    }

    @GetMapping("/strategies/{strategyId}/subject-strategy")
    public ResponseEntity<ApiResponse<SubjectStrategyDetailResponse>> getSubjectStrategy(
            @PathVariable Long strategyId,
            @RequestParam("subject_tutor_id") Long subjectTutorId) {
        return ResponseEntity.ok(ApiResponse.success(strategyService.getSubjectStrategy(strategyId, subjectTutorId)));
    }

    @PostMapping("/strategies/{strategyId}/save")
    public ResponseEntity<ApiResponse<LearningStrategyResponse>> saveStrategy(@PathVariable Long strategyId) {
        return ResponseEntity.ok(ApiResponse.success(strategyService.saveStrategy(strategyId)));
    }

    @PostMapping("/strategies/{strategyId}/planner-apply")
    public ResponseEntity<ApiResponse<PlannerApplyResponse>> applyToPlanner(
            @PathVariable Long strategyId,
            @RequestBody @Valid PlannerApplyRequest request) {
        return ResponseEntity.ok(ApiResponse.success(strategyService.applyToPlanner(strategyId, request)));
    }
}
