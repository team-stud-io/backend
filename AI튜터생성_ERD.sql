-- AI 튜터 생성 ERD (v3)
-- ERD Cloud > 새 ERD > SQL 가져오기에서 이 파일을 붙여넣으세요.

CREATE TABLE USERS (
    id          BIGINT          NOT NULL AUTO_INCREMENT COMMENT '사용자 ID',
    name        VARCHAR(100)    NOT NULL COMMENT '이름',
    email       VARCHAR(255)    NOT NULL COMMENT '이메일',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id)
);

CREATE TABLE AI_TUTOR_SESSIONS (
    id          BIGINT          NOT NULL AUTO_INCREMENT COMMENT '세션 ID',
    user_id     BIGINT          NOT NULL COMMENT '사용자 ID (FK)',
    exam_type   VARCHAR(20)     NOT NULL COMMENT '내신 | 모의고사 | 수능',
    semester    VARCHAR(10)     NULL     COMMENT '1학기 | 2학기 (내신만 사용)',
    exam_round  VARCHAR(10)     NULL     COMMENT '중간고사 | 기말고사 (내신만 사용)',
    goal        TEXT            NULL     COMMENT '목표 입력 (필수 여부 미확정)',
    created_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (user_id) REFERENCES USERS (id)
);

CREATE TABLE SUBJECT_TUTORS (
    id                   BIGINT       NOT NULL AUTO_INCREMENT COMMENT '과목 튜터 ID',
    session_id           BIGINT       NOT NULL COMMENT '세션 ID (FK)',
    subject_category     VARCHAR(20)  NOT NULL COMMENT '국어/수학/영어/사회탐구/과학탐구/한국사/직접입력',
    custom_subject_name  VARCHAR(100) NULL     COMMENT '직접입력 선택 시 자유 텍스트',
    detail_subject       VARCHAR(50)  NULL     COMMENT '사탐/과탐 세부과목 (한국지리, 물리학I 등)',
    exam_date            DATE         NULL     COMMENT '시험 날짜, 과목당 1개, 건너뛰기 가능',
    display_order        INT          NOT NULL DEFAULT 0 COMMENT '표시 순서',
    status               VARCHAR(10)  NOT NULL DEFAULT '입력중' COMMENT '입력중 | 생성중 | 완료 | 실패',
    created_at           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (session_id) REFERENCES AI_TUTOR_SESSIONS (id)
);

CREATE TABLE SUBJECT_SCOPES (
    id                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '범위 ID',
    subject_tutor_id    BIGINT       NOT NULL COMMENT '과목 튜터 ID (FK)',
    exam_range          TEXT         NOT NULL COMMENT '시험 범위 - 필수',
    progress_percent    INT          NULL     COMMENT '현재 진행도 0~100',
    target_grade        VARCHAR(10)  NULL     COMMENT '목표 등급 (1등급/2등급/3등급/4등급+)',
    prev_grade          VARCHAR(5)   NULL     COMMENT '직전 등급 (1~5)',
    confidence_level    VARCHAR(20)  NULL     COMMENT '자신있음 | 보통 | 매우불안함',
    weak_points         TEXT         NULL     COMMENT '취약 부분 (선택)',
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (subject_tutor_id) REFERENCES SUBJECT_TUTORS (id)
);

CREATE TABLE SUBJECT_CONTENT_STYLES (
    id                               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '출제스타일 ID',
    subject_tutor_id                 BIGINT       NOT NULL COMMENT '과목 튜터 ID (FK)',
    exam_focus                       JSON         NULL     COMMENT '출제 중심 복수선택 (교과서본문/프린트·필기/외부지문 등)',
    essay_ratio_percent              INT          NULL     COMMENT '서술형 비중 0~100',
    difficulty_level                 VARCHAR(10)  NULL     COMMENT '하/중하/중/중상/상',
    teacher_memo                     TEXT         NULL     COMMENT '선생님 Tip/메모 (선택)',
    mock_exam_similarity             VARCHAR(20)  NULL     COMMENT '[수학] 유사함/조금다름/많이다름/모름',
    priority_material                VARCHAR(20)  NULL     COMMENT '[수학] 시험 출제 1순위 (교과서/프린트/부교재)',
    textbook_memorization_importance INT          NULL     COMMENT '[영어] 교과서 본문 암기 중요도 0~100',
    supplementary_variation          VARCHAR(10)  NULL     COMMENT '[영어] 부교재·모의고사 변형출제 (나옴/안나옴/모름)',
    external_passage_frequency       VARCHAR(10)  NULL     COMMENT '[국어] 외부지문 출제 여부 (나옴/안나옴/모름)',
    memorization_vs_application      VARCHAR(20)  NULL     COMMENT '[사탐/한국사] 암기중심/이해적용중심/반반',
    graph_problem_frequency          VARCHAR(20)  NULL     COMMENT '[사탐/한국사] 자료·그래프 출제 (자주나옴/가끔나옴/모름)',
    calculation_problem_ratio        VARCHAR(20)  NULL     COMMENT '[과탐] 계산 문제 비중 (많음/가끔나옴/거의없음)',
    concept_vs_principle             VARCHAR(20)  NULL     COMMENT '[과탐] 암기중심/원리이해/반반',
    updated_at                       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (subject_tutor_id) REFERENCES SUBJECT_TUTORS (id)
);

CREATE TABLE SUBJECT_MATERIALS (
    id                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '보유자료 ID',
    subject_tutor_id    BIGINT       NOT NULL COMMENT '과목 튜터 ID (FK)',
    material_types      JSON         NULL     COMMENT '자료 종류 복수선택 (교과서/학교프린트/부교재/EBS/학원교재/문제집)',
    textbook_publisher  VARCHAR(100) NULL     COMMENT '교과서 출판사 (선택)',
    problem_book_name   VARCHAR(200) NULL     COMMENT '문제집 이름 (선택)',
    print_page_count    VARCHAR(50)  NULL     COMMENT '프린트 장 수 (선택)',
    updated_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (subject_tutor_id) REFERENCES SUBJECT_TUTORS (id)
);

CREATE TABLE UPLOADED_IMAGES (
    id                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '이미지 ID',
    subject_tutor_id    BIGINT       NOT NULL COMMENT '과목 튜터 ID (FK)',
    image_type          VARCHAR(20)  NOT NULL COMMENT '프린트사진 | 기출_족보',
    file_url            VARCHAR(500) NOT NULL COMMENT '업로드된 파일 URL',
    ai_analyzed         TINYINT(1)   NOT NULL DEFAULT 0 COMMENT 'AI 분석 완료 여부',
    created_at          DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    FOREIGN KEY (subject_tutor_id) REFERENCES SUBJECT_TUTORS (id)
);

CREATE TABLE SUBJECT_SCHEDULES (
    id                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '스케줄 ID',
    subject_tutor_id    BIGINT       NOT NULL COMMENT '과목 튜터 ID (FK, 과목별 저장 확정)',
    day_of_week         VARCHAR(5)   NOT NULL COMMENT '일/월/화/수/목/금/토',
    start_time          TIME         NOT NULL COMMENT '시작 시간',
    end_time            TIME         NOT NULL COMMENT '종료 시간',
    PRIMARY KEY (id),
    FOREIGN KEY (subject_tutor_id) REFERENCES SUBJECT_TUTORS (id)
);
