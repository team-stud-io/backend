package com.io.stud.studio.debug.controller;

import com.io.stud.studio.common.response.ApiResponse;
import com.io.stud.studio.debug.dto.AdvanceDayResponse;
import com.io.stud.studio.debug.dto.SeedResultResponse;
import com.io.stud.studio.debug.service.DemoDayAdvanceService;
import com.io.stud.studio.debug.service.HomeSeedService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

// TODO: 데모/개발용 임시 엔드포인트. 인증 연동 및 배포 전 제거하거나 프로필로 제한할 것.
@RestController
@RequiredArgsConstructor
public class DebugSeedController {

    private final HomeSeedService homeSeedService;
    private final DemoDayAdvanceService demoDayAdvanceService;

    @Value("${app.temp-user-id:1}")
    private Long tempUserId;

    @PostMapping("/api/v1/debug/seed-home")
    public ResponseEntity<ApiResponse<SeedResultResponse>> seedHome() {
        return ResponseEntity.ok(ApiResponse.success(homeSeedService.seedHome(tempUserId)));
    }

    @PostMapping("/api/v1/debug/advance-day")
    public ResponseEntity<ApiResponse<AdvanceDayResponse>> advanceDay() {
        return ResponseEntity.ok(ApiResponse.success(demoDayAdvanceService.advanceDay(tempUserId)));
    }
}
