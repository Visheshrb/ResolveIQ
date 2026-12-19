package com.resolveiq.controller;

import com.resolveiq.dto.AiSuggestionResponse;
import com.resolveiq.service.AiAssistService;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ai/tickets")
public class AiController {

    private final AiAssistService aiAssistService;

    public AiController(AiAssistService aiAssistService) {
        this.aiAssistService = aiAssistService;
    }

    @PostMapping("/{id}/summarize")
    public AiSuggestionResponse summarize(@PathVariable Long id) {
        return aiAssistService.summarize(id);
    }

    @PostMapping("/{id}/suggest")
    public AiSuggestionResponse suggest(@PathVariable Long id) {
        return aiAssistService.suggest(id);
    }

    @PostMapping("/{id}/similar")
    public AiSuggestionResponse similar(@PathVariable Long id) {
        return aiAssistService.similar(id);
    }
}
