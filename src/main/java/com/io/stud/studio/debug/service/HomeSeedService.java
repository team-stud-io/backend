package com.io.stud.studio.debug.service;

import com.io.stud.studio.common.validation.SubjectCategory;
import com.io.stud.studio.debug.dto.SeedResultResponse;
import com.io.stud.studio.domain.DailyTodo;
import com.io.stud.studio.domain.StudyStage;
import com.io.stud.studio.domain.TodoStudyTip;
import com.io.stud.studio.home.repository.DailyReflectionRepository;
import com.io.stud.studio.home.repository.DailyTodoRepository;
import com.io.stud.studio.home.repository.StudyStageRepository;
import com.io.stud.studio.home.repository.TodoStudyTipRepository;
import com.io.stud.studio.home.repository.TutorMessageRepository;
import com.io.stud.studio.session.entity.AiTutorSession;
import com.io.stud.studio.session.repository.AiTutorSessionRepository;
import com.io.stud.studio.subject.entity.SubjectTutor;
import com.io.stud.studio.subject.entity.SubjectTutorStatus;
import com.io.stud.studio.subject.repository.SubjectTutorRepository;
import com.io.stud.studio.user.entity.User;
import com.io.stud.studio.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * GPT 호출 없이 홈(데일리 플랜) 화면을 바로 확인할 수 있도록 실제 수능 과목 기준의
 * 그럴듯한 더미 데이터를 저장하는 데모/디버그 전용 시더. 운영 배포 시 제거 대상.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class HomeSeedService {

    private static final int SUNEUNG_DAYS_AHEAD = 120;
    private static final String KOREAN = SubjectCategory.KOREAN.getDisplayName();
    private static final String MATH = SubjectCategory.MATH.getDisplayName();
    private static final String ENGLISH = SubjectCategory.ENGLISH.getDisplayName();

    private final UserRepository userRepository;
    private final AiTutorSessionRepository sessionRepository;
    private final SubjectTutorRepository subjectTutorRepository;
    private final StudyStageRepository studyStageRepository;
    private final DailyTodoRepository dailyTodoRepository;
    private final TodoStudyTipRepository todoStudyTipRepository;
    private final DailyReflectionRepository dailyReflectionRepository;
    private final TutorMessageRepository tutorMessageRepository;

    public SeedResultResponse seedHome(Long userId) {
        User user = userRepository.findById(userId)
                .orElseGet(() -> userRepository.save(User.builder()
                        .name("테스트 사용자")
                        .email("test-user@stud.io")
                        .build()));

        AiTutorSession session = sessionRepository.findTopByUserIdOrderByCreatedAtDesc(userId)
                .orElseGet(() -> sessionRepository.save(AiTutorSession.builder()
                        .user(user)
                        .examType("수능")
                        .build()));
        session.updateBasicInfo("수능", null, null, "수능 만점을 목표로 체계적으로 공부하기");
        session.resetDemoDayOffset();

        clearExistingPlan(session.getId());

        LocalDate today = session.resolveToday();
        LocalDate examDate = today.plusDays(SUNEUNG_DAYS_AHEAD);
        Map<String, SubjectTutor> subjects = createSubjects(session, examDate);

        int todoCount = 0;
        int tipCount = 0;
        List<StageSeed> stageSeeds = buildStageSeeds(today);
        for (int i = 0; i < stageSeeds.size(); i++) {
            StageSeed stageSeed = stageSeeds.get(i);
            StudyStage stage = studyStageRepository.save(StudyStage.builder()
                    .session(session)
                    .stageNumber(i + 1)
                    .stageName(stageSeed.stageName())
                    .startDate(stageSeed.startDate())
                    .endDate(stageSeed.endDate())
                    .build());

            int displayOrder = 0;
            for (Map.Entry<String, List<SeedTodo>> entry : stageSeed.todosBySubject().entrySet()) {
                SubjectTutor subject = subjects.get(entry.getKey());
                for (SeedTodo seedTodo : entry.getValue()) {
                    DailyTodo todo = dailyTodoRepository.save(DailyTodo.builder()
                            .stage(stage)
                            .subjectTutor(subject)
                            .content(seedTodo.content())
                            .todoDate(seedTodo.todoDate())
                            .displayOrder(displayOrder++)
                            .recommendedTimeMin(seedTodo.timeMin())
                            .recommendedTimeMax(seedTodo.timeMax())
                            .build());
                    if (seedTodo.completed()) {
                        todo.updateCompletion(true);
                    }
                    if (seedTodo.carriedOver()) {
                        todo.markAsCarriedOver();
                    }
                    todoCount++;

                    int tipOrder = 0;
                    for (SeedTip tip : seedTodo.tips()) {
                        todoStudyTipRepository.save(TodoStudyTip.builder()
                                .todo(todo)
                                .displayOrder(tipOrder++)
                                .title(tip.title())
                                .content(tip.content())
                                .build());
                        tipCount++;
                    }
                }
            }
        }

        return new SeedResultResponse(session.getId(), stageSeeds.size(), todoCount, tipCount);
    }

    private void clearExistingPlan(Long sessionId) {
        // TutorMessage.source_reflection_id가 DailyReflection을 참조하므로 DailyReflection보다 먼저 지운다.
        tutorMessageRepository.deleteBySessionId(sessionId);
        dailyReflectionRepository.deleteBySessionId(sessionId);

        // StudyStage -> DailyTodo -> TodoStudyTip 순으로 cascade 삭제되므로 SubjectTutor보다 먼저 지운다.
        studyStageRepository.deleteAll(studyStageRepository.findBySessionIdOrderByStageNumberAsc(sessionId));
        subjectTutorRepository.deleteAll(subjectTutorRepository.findBySessionIdOrderByDisplayOrderAsc(sessionId));
    }

    private Map<String, SubjectTutor> createSubjects(AiTutorSession session, LocalDate examDate) {
        Map<String, SubjectTutor> subjects = new LinkedHashMap<>();
        String[] categories = {KOREAN, MATH, ENGLISH};
        for (int i = 0; i < categories.length; i++) {
            subjects.put(categories[i], subjectTutorRepository.save(SubjectTutor.builder()
                    .session(session)
                    .subjectCategory(categories[i])
                    .examDate(examDate)
                    .displayOrder(i)
                    .status(SubjectTutorStatus.COMPLETED)
                    .build()));
        }
        return subjects;
    }

    private List<StageSeed> buildStageSeeds(LocalDate today) {
        LocalDate stage1Start = today.minusDays(21);
        LocalDate stage1End = today.minusDays(8);
        LocalDate stage2Start = today.minusDays(7);
        LocalDate stage2End = today.plusDays(6);
        LocalDate stage3Start = today.plusDays(7);
        LocalDate stage3End = today.plusDays(20);
        LocalDate stage4Start = today.plusDays(21);
        LocalDate stage4End = today.plusDays(34);

        return List.of(
                new StageSeed("1단계: 개념 완성", stage1Start, stage1End, Map.of(
                        KOREAN, List.of(
                                pastTodo("문학 개념어(운율/화자/정서) 정리", 30, 50, stage1Start,
                                        tips("개념어부터 확실히", "운율, 화자, 정서 등 기본 개념어를 예시 작품과 함께 정리하면 지문 이해 속도가 빨라져요.",
                                                "기출로 바로 적용", "개념 정리 후 관련 기출 지문 2~3개에 바로 적용해보며 확인하세요.")),
                                pastTodo("비문학 지문 구조도 그리기 연습", 40, 60, stage1Start,
                                        tips("문단별 요약", "각 문단의 핵심 문장을 한 줄로 요약하며 구조도를 그려보세요.",
                                                "접속어 표시", "그러나/따라서 같은 접속어에 표시하면 논리 흐름이 한눈에 보여요."))),
                        MATH, List.of(
                                pastTodo("지수함수·로그함수 개념 정리", 40, 60, stage1Start,
                                        tips("그래프로 이해", "지수·로그 그래프 개형을 직접 그려보면 성질이 오래 기억돼요.",
                                                "역함수 관계 확인", "지수함수와 로그함수가 서로 역함수임을 문제에 적용해보세요.")),
                                pastTodo("미분 기본 공식 암기 및 적용", 40, 60, stage1Start,
                                        tips("공식은 손으로", "미분 공식은 눈으로만 보지 말고 직접 써보며 외우세요.",
                                                "쉬운 문제부터", "기본 공식 적용 문제 10제로 몸에 익히세요."))),
                        ENGLISH, List.of(
                                pastTodo("수능 필수 어휘 1~500 암기", 30, 50, stage1Start,
                                        tips("하루 분량 고정", "하루 50개씩 나눠서 외우면 부담 없이 끝낼 수 있어요.",
                                                "예문과 함께", "단어만 외우지 말고 예문 속에서 뜻을 확인하세요.")),
                                pastTodo("지문 구조 독해법(주제문 찾기) 연습", 40, 60, stage1Start,
                                        tips("첫/끝 문장 주목", "주제문은 보통 첫 문장이나 마지막 문장에 있어요.",
                                                "예시문단 구분", "example, for instance 뒤는 예시이니 주제와 구분하세요."))))),
                new StageSeed("2단계: 유형별 문제풀이", stage2Start, stage2End, Map.of(
                        KOREAN, List.of(
                                todayTodo("고전시가 필수 작품 20선 복습", 40, 60, today, true, false,
                                        tips("현대어 풀이 먼저", "고전시가는 현대어 풀이를 먼저 읽고 원문과 대조하세요.",
                                                "화자의 정서 파악", "각 작품에서 화자가 느끼는 감정 변화를 표시해보세요.")),
                                todayTodo("문학 갈래별 기출 30제 풀이", 60, 90, today, false, false,
                                        tips("갈래 특징 메모", "문제 풀기 전 해당 갈래의 특징을 먼저 떠올려보세요.",
                                                "오답 이유 기록", "틀린 문제는 왜 틀렸는지 한 줄로 기록해두세요."))),
                        MATH, List.of(
                                todayTodo("미적분 킬러문항 유형별 풀이", 60, 90, today, true, false,
                                        tips("유형 분류부터 해", "킬러문항은 먼저 유형을 분류하고 풀이 전략을 세우세요.",
                                                "시간 재고 풀기", "실전처럼 문제당 제한시간을 두고 풀어보세요.")),
                                todayTodo("확률과통계 조건부확률 집중 훈련", 40, 60, today, false, false,
                                        tips("사건 정의 명확히", "조건부확률은 사건 A, B를 명확히 정의하고 시작하세요.",
                                                "표로 정리", "표나 벤다이어그램으로 정리하면 실수를 줄일 수 있어요."))),
                        ENGLISH, List.of(
                                todayTodo("빈칸추론 유형 기출 30제", 60, 90, today, true, false,
                                        tips("전후 문장 연결", "빈칸 앞뒤 문장의 논리적 연결을 먼저 파악하세요.",
                                                "선택지 소거법", "명백히 어긋나는 선택지부터 소거하며 좁혀가세요.")),
                                todayTodo("어법 오답노트 정리", 30, 50, today, false, true,
                                        tips("틀린 포인트 분류", "수 일치, 시제 등 틀린 포인트별로 분류해서 정리하세요.",
                                                "반복 복습", "오답노트는 하루 지나 한 번 더 보는 게 효과적이에요."))))),
                new StageSeed("3단계: 실전 모의고사 훈련", stage3Start, stage3End, Map.of(
                        KOREAN, List.of(
                                futureTodo("6월/9월 모평 국어 전 지문 분석", 60, 90, stage3Start,
                                        tips("출제 경향 파악", "평가원 모의고사로 최신 출제 경향을 파악하세요.",
                                                "시간 배분 연습", "지문별 목표 시간을 정하고 배분 연습을 하세요.")),
                                futureTodo("화법과 작문 실전 모의고사 3회분", 60, 90, stage3Start,
                                        tips("실전처럼 풀기", "쉬는 시간 없이 80분 통째로 시간을 재고 풀어보세요.",
                                                "채점 후 분석", "채점 후 틀린 유형을 따로 모아 분석하세요."))),
                        MATH, List.of(
                                futureTodo("6평·9평 수학 기출 재풀이", 60, 90, stage3Start,
                                        tips("처음처럼 다시 풀기", "답을 기억하지 말고 새 문제처럼 다시 풀어보세요.",
                                                "취약 단원 표시", "재풀이 후에도 틀리는 단원은 따로 표시해두세요.")),
                                futureTodo("실전 모의고사 100분 타이머 훈련", 90, 100, stage3Start,
                                        tips("실전 환경 재현", "시험장과 비슷한 환경에서 100분을 재고 풀어보세요.",
                                                "마킹 시간 확보", "마지막 5분은 마킹 확인용으로 남겨두세요."))),
                        ENGLISH, List.of(
                                futureTodo("실전 듣기 모의고사 매일 1회", 25, 40, stage3Start,
                                        tips("받아쓰기 병행", "틀린 문항은 스크립트로 받아쓰기하며 복습하세요.",
                                                "매일 같은 시간", "듣기는 매일 같은 시간에 훈련하면 감각이 유지돼요.")),
                                futureTodo("장문독해 시간단축 훈련", 40, 60, stage3Start,
                                        tips("스키밍 연습", "전체를 다 읽기 전 스키밍으로 흐름부터 파악하세요.",
                                                "목표 시간 설정", "장문 1세트당 목표 시간을 정해두고 훈련하세요."))))),
                new StageSeed("4단계: 최종 마무리 점검", stage4Start, stage4End, Map.of(
                        KOREAN, List.of(
                                futureTodo("취약 갈래(고전산문) 최종 점검", 40, 60, stage4Start,
                                        tips("빈출 작품 위주", "빈출 고전산문 작품 위주로 마지막 점검을 하세요.",
                                                "요약노트 활용", "그동안 정리한 요약노트로 빠르게 훑어보세요.")),
                                futureTodo("국어 오답노트 총정리", 40, 60, stage4Start,
                                        tips("유형별 재분류", "오답노트를 유형별로 다시 분류해 최종 정리하세요.",
                                                "당일 아침 복습용", "시험 당일 아침에 훑어볼 요약본을 만들어두세요."))),
                        MATH, List.of(
                                futureTodo("자주 틀리는 계산 실수 패턴 점검", 30, 50, stage4Start,
                                        tips("실수 유형 리스트화", "부호 실수, 계산 실수 등 패턴을 리스트로 만드세요.",
                                                "검산 습관", "답을 구한 뒤 역으로 대입해 검산하는 습관을 들이세요.")),
                                futureTodo("수학 오답노트 최종 복습", 40, 60, stage4Start,
                                        tips("핵심 공식만 재확인", "새 문제보다 그동안의 오답노트 재확인에 집중하세요.",
                                                "컨디션 관리", "무리한 새 문제 풀이보다 컨디션 관리를 우선하세요."))),
                        ENGLISH, List.of(
                                futureTodo("고난도 어휘 최종 점검", 30, 40, stage4Start,
                                        tips("빈출 다의어 위주", "다의어와 헷갈리는 어휘 위주로 마지막 점검을 하세요.",
                                                "예문으로 재확인", "단어장 예문으로 문맥 속 의미를 재확인하세요.")),
                                futureTodo("영어 오답노트 총정리", 30, 50, stage4Start,
                                        tips("유형별 재분류", "어법/빈칸/순서 등 유형별로 오답을 재분류하세요.",
                                                "당일 아침 복습용", "시험 당일 아침에 훑어볼 요약본을 만들어두세요.")))))
        );
    }

    private static SeedTodo pastTodo(String content, int min, int max, LocalDate date, List<SeedTip> tips) {
        return new SeedTodo(content, min, max, date, true, false, tips);
    }

    private static SeedTodo todayTodo(
            String content, int min, int max, LocalDate date, boolean completed, boolean carriedOver,
            List<SeedTip> tips) {
        return new SeedTodo(content, min, max, date, completed, carriedOver, tips);
    }

    private static SeedTodo futureTodo(String content, int min, int max, LocalDate date, List<SeedTip> tips) {
        return new SeedTodo(content, min, max, date, false, false, tips);
    }

    private static List<SeedTip> tips(String title1, String content1, String title2, String content2) {
        return List.of(new SeedTip(title1, content1), new SeedTip(title2, content2));
    }

    private record SeedTip(String title, String content) {
    }

    private record SeedTodo(
            String content, int timeMin, int timeMax, LocalDate todoDate,
            boolean completed, boolean carriedOver, List<SeedTip> tips) {
    }

    private record StageSeed(
            String stageName, LocalDate startDate, LocalDate endDate, Map<String, List<SeedTodo>> todosBySubject) {
    }
}
