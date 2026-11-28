package com.release.Release_Radar_AI.controller;

import com.release.Release_Radar_AI.dto.ChatRequest;
import com.release.Release_Radar_AI.dto.ChatResponse;
import com.release.Release_Radar_AI.service.AIChatService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/ai")
public class AIChatController {

    private final AIChatService aiChatService;

    public AIChatController(AIChatService aiChatService) {
        this.aiChatService = aiChatService;
    }

    @PostMapping("/chat")
    public Mono<ChatResponse> chat(@RequestBody ChatRequest request) {

        return aiChatService.chat(request.message())
                .map(ChatResponse::new);
    }
}
