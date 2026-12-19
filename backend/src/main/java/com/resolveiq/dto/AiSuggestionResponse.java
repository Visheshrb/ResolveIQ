package com.resolveiq.dto;

import java.util.List;

public record AiSuggestionResponse(
        String summary,
        String suggestion,
        List<SimilarTicketItem> similarTickets,
        List<SourceItem> sources,
        boolean usedFallback
) {
    public record SimilarTicketItem(Long id, String ticketNumber, String subject, String resolution, double score) {
    }

    public record SourceItem(String title, String excerpt, String type) {
    }
}
