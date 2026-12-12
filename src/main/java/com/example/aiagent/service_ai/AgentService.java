package com.example.aiagent.service_ai;

import com.example.aiagent.system_dto.input.ChatRequest;
import com.example.aiagent.system_dto.answer_model.ReviewAnalysis;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

@Slf4j
@Service
@RequiredArgsConstructor
public class AgentService {

    private final ChatClient chatClient;

    public ReviewAnalysis chat(String chatId, String message) {
        Assert.hasText(chatId, "Идентификатор сессии chatId не должен быть пустым");
        Assert.hasText(message, "Текст сообщения не должен быть пустым");

        log.debug("Отправка запроса в модель для сессии {}", chatId);

        ReviewAnalysis analysis = chatClient.prompt()
                .advisors(SessionAdvisors.session(chatId))
                .user(message)
                .call()
                .entity(ReviewAnalysis.class);

        if (analysis == null) {
            log.error("Модель вернула пустой структурированный ответ для сессии {}", chatId);
            throw new IllegalStateException(
                    "Модель вернула пустой структурированный ответ для сессии " + chatId
            );
        }

        log.info("Ответ успешно сформирован для сессии {}, срочность: {}", chatId, analysis.urgencyScore());
        return analysis;
    }
}
