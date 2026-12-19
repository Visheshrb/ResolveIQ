package com.resolveiq.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.resolveiq.dto.AiSuggestionResponse;
import com.resolveiq.entity.Ticket;
import com.resolveiq.integration.AiClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiAssistService {

    private final TicketService ticketService;
    private final AiClient aiClient;
    private final AiIndexService aiIndexService;

    public AiAssistService(TicketService ticketService, AiClient aiClient, AiIndexService aiIndexService) {
        this.ticketService = ticketService;
        this.aiClient = aiClient;
        this.aiIndexService = aiIndexService;
    }

    @Transactional
    public AiSuggestionResponse summarize(Long ticketId) {
        Ticket ticket = ticketService.requireVisibleTicket(ticketId);
        Map<String, Object> payload = ticketPayload(ticket);
        JsonNode response = aiClient.post("/ai/summarize", payload);
        boolean fallback = response == null;
        String summary = fallback
                ? fallbackSummary(ticket)
                : text(response, "summary", fallbackSummary(ticket));
        ticketService.saveSummary(ticket, summary);
        return new AiSuggestionResponse(summary, null, List.of(), List.of(), fallback || response.path("usedFallback").asBoolean(false));
    }

    public AiSuggestionResponse suggest(Long ticketId) {
        Ticket ticket = ticketService.requireVisibleTicket(ticketId);
        aiIndexService.reindexOrganizationSync(ticket.getOrganization().getId());
        Map<String, Object> payload = ticketPayload(ticket);
        payload.put("organizationId", ticket.getOrganization().getId());
        JsonNode response = aiClient.post("/ai/suggest", payload);
        if (response == null) {
            return new AiSuggestionResponse(
                    ticket.getAiSummary(),
                    "The AI service is unavailable. Review the knowledge base and similar resolved tickets manually.",
                    List.of(),
                    List.of(),
                    true
            );
        }
        return new AiSuggestionResponse(
                text(response, "summary", ticket.getAiSummary()),
                text(response, "suggestion", "No suggestion generated."),
                similarFrom(response),
                sourcesFrom(response),
                response.path("usedFallback").asBoolean(false)
        );
    }

    public AiSuggestionResponse similar(Long ticketId) {
        Ticket ticket = ticketService.requireVisibleTicket(ticketId);
        aiIndexService.reindexOrganizationSync(ticket.getOrganization().getId());
        Map<String, Object> payload = ticketPayload(ticket);
        payload.put("organizationId", ticket.getOrganization().getId());
        JsonNode response = aiClient.post("/ai/similar", payload);
        if (response == null) {
            return new AiSuggestionResponse(ticket.getAiSummary(), null, List.of(), List.of(), true);
        }
        return new AiSuggestionResponse(
                ticket.getAiSummary(),
                null,
                similarFrom(response),
                List.of(),
                response.path("usedFallback").asBoolean(false)
        );
    }

    private Map<String, Object> ticketPayload(Ticket ticket) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("ticketId", ticket.getId());
        payload.put("ticketNumber", ticket.getTicketNumber());
        payload.put("subject", ticket.getSubject());
        payload.put("description", ticket.getDescription());
        payload.put("category", ticket.getCategory().name());
        payload.put("priority", ticket.getPriority().name());
        return payload;
    }

    private String fallbackSummary(Ticket ticket) {
        String description = ticket.getDescription().replaceAll("\\s+", " ").trim();
        if (description.length() > 220) {
            description = description.substring(0, 217) + "...";
        }
        return ticket.getSubject() + " — " + description;
    }

    private String text(JsonNode node, String field, String fallback) {
        JsonNode value = node.get(field);
        if (value == null || value.isNull() || value.asText().isBlank()) {
            return fallback;
        }
        return value.asText();
    }

    private List<AiSuggestionResponse.SimilarTicketItem> similarFrom(JsonNode response) {
        List<AiSuggestionResponse.SimilarTicketItem> items = new ArrayList<>();
        JsonNode array = response.get("similarTickets");
        if (array == null || !array.isArray()) {
            return items;
        }
        for (JsonNode item : array) {
            items.add(new AiSuggestionResponse.SimilarTicketItem(
                    item.path("id").isNumber() ? item.path("id").asLong() : null,
                    item.path("ticketNumber").asText(null),
                    item.path("subject").asText(""),
                    item.path("resolution").asText(""),
                    item.path("score").asDouble(0)
            ));
        }
        return items;
    }

    private List<AiSuggestionResponse.SourceItem> sourcesFrom(JsonNode response) {
        List<AiSuggestionResponse.SourceItem> items = new ArrayList<>();
        JsonNode array = response.get("sources");
        if (array == null || !array.isArray()) {
            return items;
        }
        for (JsonNode item : array) {
            items.add(new AiSuggestionResponse.SourceItem(
                    item.path("title").asText(""),
                    item.path("excerpt").asText(""),
                    item.path("type").asText("knowledge")
            ));
        }
        return items;
    }
}
