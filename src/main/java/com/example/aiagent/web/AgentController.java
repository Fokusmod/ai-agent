package com.example.aiagent.web;


import com.example.aiagent.service_ai.AgentService;
import com.example.aiagent.system_dto.input.ChatRequest;
import com.example.aiagent.system_dto.output.ChatResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class AgentController {

    private final AgentService agentService;


    @PostMapping("/chat")
    public ChatResponse chat(@RequestHeader(value = "X-Chat-Id", defaultValue = "default") String chatId, @RequestBody ChatRequest request) {
        log.info("Получен запрос в чат для сессии {}", chatId);
        return new ChatResponse(agentService.chat(chatId, request.message()));
    }
}

