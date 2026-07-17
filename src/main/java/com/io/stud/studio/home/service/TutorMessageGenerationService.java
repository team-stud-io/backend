package com.io.stud.studio.home.service;

import com.io.stud.studio.common.constant.TutorPersonaConstants;
import com.io.stud.studio.domain.DailyReflection;
import com.io.stud.studio.domain.TutorMessage;
import com.io.stud.studio.home.repository.TutorMessageRepository;
import com.io.stud.studio.home.service.openai.OpenAiTutorMessageClient;
import com.io.stud.studio.session.entity.AiTutorSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class TutorMessageGenerationService {

    private static final String FALLBACK_MESSAGE =
            "오늘도 회고를 남겨줘서 고마워요. 작은 기록들이 쌓여 큰 힘이 될 거예요, 내일도 함께 힘내봐요!";

    private final OpenAiTutorMessageClient openAiTutorMessageClient;
    private final TutorMessageRepository tutorMessageRepository;

    public void generateAndSave(AiTutorSession session, DailyReflection reflection) {
        String content;
        try {
            content = openAiTutorMessageClient.generateEncouragement(reflection.getContent());
        } catch (Exception e) {
            log.warn("튜터 한마디 생성 실패. sessionId={}, reflectionId={}", session.getId(), reflection.getId(), e);
            content = FALLBACK_MESSAGE;
        }

        // 회고는 당일 작성되지만, 그 회고를 반영한 튜터 한마디는 "다음날" 홈 화면에 노출된다.
        LocalDate displayDate = reflection.getReflectionDate().plusDays(1);

        TutorMessage tutorMessage = tutorMessageRepository
                .findBySessionIdAndMessageDate(session.getId(), displayDate)
                .orElse(null);

        if (tutorMessage != null) {
            tutorMessage.updateContent(TutorPersonaConstants.DEFAULT_TUTOR_NAME, content, reflection);
            return;
        }

        tutorMessageRepository.save(TutorMessage.builder()
                .session(session)
                .messageDate(displayDate)
                .tutorName(TutorPersonaConstants.DEFAULT_TUTOR_NAME)
                .content(content)
                .sourceReflection(reflection)
                .build());
    }
}
