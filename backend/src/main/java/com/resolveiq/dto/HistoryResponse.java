package com.resolveiq.dto;

import com.resolveiq.entity.TicketHistory;

import java.time.Instant;

public record HistoryResponse(
        Long id,
        String action,
        String details,
        String actorName,
        Instant createdAt
) {
    public static HistoryResponse from(TicketHistory history) {
        String actor = history.getUser() == null ? "System" : history.getUser().getFullName();
        return new HistoryResponse(
                history.getId(),
                history.getAction(),
                history.getDetails(),
                actor,
                history.getCreatedAt()
        );
    }
}
