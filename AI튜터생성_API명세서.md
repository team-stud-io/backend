# AI 튜터 생성 — API 명세서 (v3)

> 기능명세서 v1.1 + 디자인 27장 + 기획/디자인 팀 확인 사항 반영
> 결과 화면("AI 튜터 생성 결과 - 전략")은 별도 담당 범위. 본 문서는 생성 상태 조회 API까지 포함.
> Claude Code용 스펙은 `AI튜터생성_API명세서.yaml` 참고.

---

## 0. 공통 사항

- Base URL: `/api/v1`
- 인증: `Authorization: Bearer {token}`
- 공통 에러 응답

```json
{
  "code": "INVALID_REQUEST",
  "message": "필수 항목이 입력되지 않았습니다.",
  "field": "exam_range"
}
```

| code | HTTP | 설명 |
|---|---|---|
| INVALID_REQUEST | 400 | 필수 필드 누락/형식 오류 |
| UNAUTHORIZED | 401 | 인증 토큰 없음/만료 |
| FORBIDDEN | 403 | 본인 소유가 아닌 리소스 접근 |
| NOT_FOUND | 404 | session/subject 없음 |
| FILE_TOO_LARGE | 413 | 업로드 이미지 용량 초과 |
| UNSUPPORTED_FILE_TYPE | 415 | JPG/PNG 외 형식 |
| CONFLICT | 409 | 동일 카테고리 중복 추가, 과목 10개 초과 |
| INTERNAL_ERROR | 500 | 서버 오류 |

---

## 1. 기본 정보 입력 (세션 생성)

`기본 정보 입력` 화면 — 시험 선택(내신/모의고사/수능), 학기, 회차, 목표.

### POST /ai-tutor-sessions

**Request**
```json
{
  "exam_type": "내신",
  "semester": "1학기",
  "exam_round": "중간고사",
  "goal": "평균 2등급 이상"
}
```

**Response 201**
```json
{
  "session_id": 1024,
  "exam_type": "내신",
  "semester": "1학기",
  "exam_round": "중간고사",
  "goal": "평균 2등급 이상",
  "created_at": "2026-06-28T10:00:00Z"
}
```

**예외 처리**
- exam_type 누락 → 400 INVALID_REQUEST
- 모의고사/수능 선택 시 semester, exam_round는 null
- goal 필수 여부 미확정 → nullable로 처리

### PATCH /ai-tutor-sessions/{sessionId}
시험 정보 수정.

### GET /ai-tutor-sessions/{sessionId}
세션 + 하위 과목 목록 조회.

---

## 2. 시험 날짜 설정 (선택)

달력에서 날짜 탭 → 해당 날짜 시험 볼 과목 칩 선택. "건너뛰기" 가능.
모의고사/수능은 날짜가 하루로 고정되므로 이 화면은 내신 전용으로 처리.

### PUT /ai-tutor-sessions/{sessionId}/exam-dates

**Request**
```json
{
  "assignments": [
    { "date": "2026-05-14", "subject_category": "국어" },
    { "date": "2026-05-15", "subject_category": "직접입력", "custom_subject_name": "한문" }
  ]
}
```

과목이 아직 없으면 내부적으로 과목을 생성하고 exam_date를 매핑. 이미 있으면 exam_date만 업데이트.

**Response 200**: 과목별 exam_date 목록 반환

---

## 3. 과목 추가/관리

`시험 과목 추가` 화면.
카테고리: 국어 / 수학 / 영어 / 사회탐구 / 과학탐구 / 한국사 / 직접입력

### POST /ai-tutor-sessions/{sessionId}/subjects

**Request**
```json
{
  "subject_category": "국어",
  "custom_subject_name": null
}
```

**Response 201**
```json
{
  "subject_tutor_id": 5001,
  "subject_category": "국어",
  "detail_subject": null,
  "exam_date": null,
  "status": "입력중",
  "display_order": 1
}
```

**예외 처리**
- 동일 subject_category 중복 추가 → 409 CONFLICT
  - 단, "직접입력"은 custom_subject_name이 다르면 복수 허용
- 세션 내 과목 수 10개 초과 → 409 CONFLICT (message: "과목은 최대 10개까지 추가할 수 있습니다.")

### GET /ai-tutor-sessions/{sessionId}/subjects

과목 목록 카드에 완료 배지/진도%/자신감이 함께 노출되므로 scope 요약 포함.

**Response 200**
```json
{
  "subjects": [
    {
      "subject_tutor_id": 5001,
      "subject_category": "국어",
      "status": "완료",
      "summary": {
        "exam_range_preview": "문학 1단원, 독서 2단원·교과서 +...",
        "progress_percent": 40,
        "confidence_level": "보통"
      }
    }
  ]
}
```

### PATCH /ai-tutor-sessions/{sessionId}/subjects/{subjectId}
과목명(detail_subject / custom_subject_name) 수정.

### DELETE /ai-tutor-sessions/{sessionId}/subjects/{subjectId}
프론트에서 "정말 삭제하시겠습니까?" 확인 모달 노출 후 호출.

**예외 처리**: 생성중/완료 상태는 삭제 불가 → 409 CONFLICT

---

## 4. [범위] 탭

### PUT /subjects/{subjectId}/scope

공통 구조. 사탐/과탐/한국사만 `detail_subject` 필드 사용.

**Request**
```json
{
  "detail_subject": "한국지리",
  "exam_range": "한국지리 1~3단원",
  "progress_percent": 40,
  "target_grade": "1등급",
  "prev_grade": "3",
  "confidence_level": "보통",
  "weak_points": null
}
```

**과목별 범위 탭 차이점**

| 과목 | detail_subject | 비고 |
|---|---|---|
| 국어 | 사용 안 함 | 공통 구조 |
| 수학 | 사용 안 함 | 공통 구조 |
| 영어 | 사용 안 함 | 공통 구조 |
| 사회탐구 | 칩으로 선택 (한국지리/세계지리/생활과윤리/윤리와사상/한국사/동아시아사/세계사/경제/정치와법/사회문화) | 필수 |
| 과학탐구 | 칩으로 선택 (물리학I/물리학II/화학I/화학II/생명과학I/생명과학II/지구과학I/지구과학II/통합과학) | 필수 |
| 한국사 | 사용 안 함 (단일 과목 고정) | 공통 구조 |
| 직접입력 | 사용 안 함 | 공통 구조 |

**예외 처리**: exam_range 누락 → 400 INVALID_REQUEST (complete 시점에 최종 검증)

---

## 5. [출제스타일] 탭 — 전 필드 선택

배너: "필수는 아니지만, 입력할수록 정확도가 올라가요!" → 모든 필드 optional.

### PUT /subjects/{subjectId}/content-style

**공통 필드**
```json
{
  "exam_focus": ["교과서 본문", "프린트·필기"],
  "essay_ratio_percent": 30,
  "difficulty_level": "중",
  "teacher_memo": null
}
```

**과목별 전용 필드**

| 과목 | 전용 필드 |
|---|---|
| 국어 | `external_passage_frequency` (나옴/안나옴/모름) |
| 수학 | `mock_exam_similarity` (유사함/조금다름/많이다름/모름), `priority_material` (교과서/프린트/부교재) |
| 영어 | `textbook_memorization_importance` (0~100), `supplementary_variation` (나옴/안나옴/모름) |
| 사회탐구 / 한국사 | `memorization_vs_application` (암기중심/이해적용중심/반반), `graph_problem_frequency` (자주나옴/가끔나옴/모름) |
| 과학탐구 | `calculation_problem_ratio` (많음/가끔나옴/거의없음), `concept_vs_principle` (암기중심/원리이해/반반) |
| 직접입력 | 전용 필드 없음 (공통 필드만) |

---

## 6. [보유 자료] 탭 — 전 필드 선택, 버튼 항상 활성화

5과목+한국사+직접입력 전부 동일한 구조. 다음 버튼은 입력값과 무관하게 항상 활성화.

### PUT /subjects/{subjectId}/materials

**Request**
```json
{
  "material_types": ["교과서", "학교 프린트", "부교재"],
  "textbook_publisher": "미래앤",
  "problem_book_name": null,
  "print_page_count": "10"
}
```

### POST /subjects/{subjectId}/materials/images

multipart/form-data. 프린트사진 / 이전기출·족보 공통.

**Request**
```
file: (binary, JPG/PNG)
image_type: "프린트사진"   // 프린트사진 | 기출_족보
```

**Response 201**
```json
{
  "image_id": 9001,
  "image_type": "프린트사진",
  "file_url": "https://cdn.example.com/uploads/9001.jpg",
  "ai_analyzed": false
}
```

업로드 후 비동기로 AI 분석 진행 → 완료 시 `ai_analyzed: true`로 갱신.

**예외 처리**: 413 FILE_TOO_LARGE / 415 UNSUPPORTED_FILE_TYPE

### DELETE /subjects/{subjectId}/materials/images/{imageId}

---

## 7. 스케줄 탭 — 과목별 입력, 버튼 항상 활성화

과목별로 가용 시간 블록을 드래그해서 입력. 완료 버튼은 항상 활성화 (0블록도 허용 — 데이오프 처리).

### PUT /subjects/{subjectId}/schedule

전체 교체(replace) 방식.

**Request**
```json
{
  "blocks": [
    { "day_of_week": "토", "start_time": "11:00", "end_time": "18:00" }
  ]
}
```

blocks가 빈 배열 `[]`이면 해당 과목 스케줄 없음(데이오프)으로 처리.

### POST /subjects/{subjectId}/complete

마지막 탭에서 "완료" 버튼 탭 시 호출. AI 튜터 생성 요청 트리거.

**처리 로직**
1. scope.exam_range 필수값 검증 (content-style/materials/schedule은 선택이므로 검증 제외)
2. 통과 시 status `입력중` → `생성중`
3. AI 튜터 생성 비동기 작업 등록

**재수정 처리**
- status가 이미 `완료`인 과목도 complete 재호출 가능
- 재호출 시 기존 데이터 덮어쓰기, status 다시 `생성중`으로 변경

**Response 202**
```json
{ "subject_tutor_id": 5001, "status": "생성중" }
```

**예외 처리**: exam_range 누락 → 400 / status가 `생성중`인 상태에서 재호출 → 409

---

## 8. 생성 상태 조회 (결과화면 팀 핸드오프)

### GET /subjects/{subjectId}/generation-status

```json
{
  "subject_tutor_id": 5001,
  "status": "완료",
  "completed_at": "2026-06-28T10:05:00Z"
}
```

---

## 9. 엔드포인트 전체 목록

| Method | Path | 설명 |
|---|---|---|
| POST | /ai-tutor-sessions | 기본정보 입력 (세션 생성) |
| PATCH | /ai-tutor-sessions/{sessionId} | 기본정보 수정 |
| GET | /ai-tutor-sessions/{sessionId} | 세션+과목목록 조회 |
| PUT | /ai-tutor-sessions/{sessionId}/exam-dates | 시험 날짜 설정 |
| POST | /ai-tutor-sessions/{sessionId}/subjects | 과목 추가 (최대 10개) |
| GET | /ai-tutor-sessions/{sessionId}/subjects | 과목 목록(요약 포함) 조회 |
| PATCH | /ai-tutor-sessions/{sessionId}/subjects/{subjectId} | 과목명 수정 |
| DELETE | /ai-tutor-sessions/{sessionId}/subjects/{subjectId} | 과목 삭제 |
| PUT | /subjects/{subjectId}/scope | 범위 탭 저장 |
| PUT | /subjects/{subjectId}/content-style | 출제스타일 탭 저장 |
| PUT | /subjects/{subjectId}/materials | 보유자료 탭 저장 |
| POST | /subjects/{subjectId}/materials/images | 자료 사진 업로드 |
| DELETE | /subjects/{subjectId}/materials/images/{imageId} | 자료 사진 삭제 |
| PUT | /subjects/{subjectId}/schedule | 스케줄 저장 |
| POST | /subjects/{subjectId}/complete | 완료 → AI 튜터 생성 요청 |
| GET | /subjects/{subjectId}/generation-status | 생성 상태 조회 |

---

## 10. 미확정 항목 (추후 반영)

| # | 항목 | 상태 |
|---|---|---|
| 1 | goal 필수 여부 | 기획 확인 중 |
| 2 | 사진 업로드 후 AI 분석 결과 수정 화면/플로우 | 기획 확인 중 |
| 3 | 이미지 업로드 용량/개수 제한 | 기획 확인 중 |
| 4 | 완료 후 결과 전달 방식 (폴링/콜백/메시지큐) | 결과화면 팀과 협의 필요 |
| 5 | 한국사/직접입력 출제스타일 전용 필드 최종 확정 | 디자인 화면 대기 중 |
| 6 | 사진 업로드 후 썸네일/파일명 표시 방식 | 디자인 회의 예정 |
| 7 | 이탈 확인 모달 화면 | 디자인 추가 예정 |
| 8 | 에러 화면 3종 (사진업로드실패/네트워크오류/생성실패) | 디자인 제작 예정 |
