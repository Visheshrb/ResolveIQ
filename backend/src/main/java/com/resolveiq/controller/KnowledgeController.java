package com.resolveiq.controller;

import com.resolveiq.dto.KnowledgeRequest;
import com.resolveiq.dto.KnowledgeResponse;
import com.resolveiq.service.KnowledgeService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/knowledge")
public class KnowledgeController {

    private final KnowledgeService knowledgeService;

    public KnowledgeController(KnowledgeService knowledgeService) {
        this.knowledgeService = knowledgeService;
    }

    @GetMapping
    public List<KnowledgeResponse> list() {
        return knowledgeService.list();
    }

    @PostMapping
    public KnowledgeResponse create(@Valid @RequestBody KnowledgeRequest request) {
        return knowledgeService.create(request);
    }

    @PutMapping("/{id}")
    public KnowledgeResponse update(@PathVariable Long id, @Valid @RequestBody KnowledgeRequest request) {
        return knowledgeService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        knowledgeService.delete(id);
    }
}
