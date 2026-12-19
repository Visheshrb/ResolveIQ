package com.resolveiq.dto;

import com.resolveiq.entity.KnowledgeDocument;

import java.time.Instant;

public record KnowledgeResponse(
        Long id,
        String title,
        String content,
        String category,
        String createdByName,
        Instant createdAt,
        Instant updatedAt
) {
    public static KnowledgeResponse from(KnowledgeDocument document) {
        return new KnowledgeResponse(
                document.getId(),
                document.getTitle(),
                document.getContent(),
                document.getCategory(),
                document.getCreatedBy() == null ? null : document.getCreatedBy().getFullName(),
                document.getCreatedAt(),
                document.getUpdatedAt()
        );
    }
}
