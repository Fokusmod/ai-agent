package com.example.aiagent.system_dto.answer_model;

import com.example.aiagent.system_dto.SentimentEnum;

import java.util.List;


public record ReviewAnalysis(
        SentimentEnum sentiment,      // POSITIVE, NEGATIVE, NEUTRAL
        int urgencyScore,      // от 1 до 10
        List<String> issues,   // список проблем из текста
        String suggestedReply  // черновик ответа клиенту
) {
}
