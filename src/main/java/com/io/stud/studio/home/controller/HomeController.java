package com.io.stud.studio.home.controller;

import com.io.stud.studio.common.response.ApiResponse;
import com.io.stud.studio.home.dto.CreateReflectionRequest;
import com.io.stud.studio.home.dto.DailyReflectionResponse;
import com.io.stud.studio.home.dto.HomeResponse;
import com.io.stud.studio.home.dto.TodoDetailResponse;
import com.io.stud.studio.home.dto.TodoItem;
import com.io.stud.studio.home.dto.UpdateTodoRequest;
import com.io.stud.studio.home.service.HomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class HomeController {

    private final HomeService homeService;

    @Value("${app.temp-user-id:1}")
    private Long tempUserId; // TODO: 인증 연동 전까지 임시 고정값

    @GetMapping("/api/v1/home")
    public ResponseEntity<ApiResponse<HomeResponse>> getHome() {
        return ResponseEntity.ok(ApiResponse.success(homeService.getHome(tempUserId)));
    }

    @PatchMapping("/api/v1/todos/{todoId}")
    public ResponseEntity<ApiResponse<TodoItem>> updateTodo(
            @PathVariable Long todoId, @RequestBody @Valid UpdateTodoRequest request) {
        return ResponseEntity.ok(ApiResponse.success(homeService.toggleTodo(todoId, request)));
    }

    @GetMapping("/api/v1/todos/{todoId}/detail")
    public ResponseEntity<ApiResponse<TodoDetailResponse>> getTodoDetail(@PathVariable Long todoId) {
        return ResponseEntity.ok(ApiResponse.success(homeService.getTodoDetail(todoId)));
    }

    @GetMapping("/api/v1/ai-tutor-sessions/{sessionId}/reflections/today")
    public ResponseEntity<ApiResponse<DailyReflectionResponse>> getTodayReflection(@PathVariable Long sessionId) {
        return ResponseEntity.ok(ApiResponse.success(homeService.getTodayReflection(sessionId)));
    }

    @PostMapping("/api/v1/ai-tutor-sessions/{sessionId}/reflections")
    public ResponseEntity<ApiResponse<DailyReflectionResponse>> createReflection(
            @PathVariable Long sessionId, @RequestBody @Valid CreateReflectionRequest request) {
        DailyReflectionResponse response = homeService.createReflection(sessionId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response));
    }
}
