package com.resolveiq.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record KnowledgeRequest(
        @NotBlank @Size(max = 220) String title,
        @NotBlank String content,
        String category
) {
}
