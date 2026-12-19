package com.resolveiq.service;

import com.resolveiq.entity.KnowledgeDocument;
import com.resolveiq.entity.Ticket;
import com.resolveiq.entity.TicketStatus;
import com.resolveiq.integration.AiClient;
import com.resolveiq.repository.CommentRepository;
import com.resolveiq.repository.KnowledgeDocumentRepository;
import com.resolveiq.repository.TicketRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AiIndexService {

    private final KnowledgeDocumentRepository knowledgeDocumentRepository;
    private final TicketRepository ticketRepository;
    private final CommentRepository commentRepository;
    private final AiClient aiClient;

    public AiIndexService(
            KnowledgeDocumentRepository knowledgeDocumentRepository,
            TicketRepository ticketRepository,
            CommentRepository commentRepository,
            AiClient aiClient
    ) {
        this.knowledgeDocumentRepository = knowledgeDocumentRepository;
        this.ticketRepository = ticketRepository;
        this.commentRepository = commentRepository;
        this.aiClient = aiClient;
    }

    @Async
    public void reindexOrganization(Long organizationId) {
        reindexOrganizationSync(organizationId);
    }

    public void reindexOrganizationSync(Long organizationId) {
        List<Map<String, Object>> documents = new ArrayList<>();
        for (KnowledgeDocument document : knowledgeDocumentRepository.findByOrganizationIdOrderByUpdatedAtDesc(organizationId)) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", "kb-" + document.getId());
            item.put("type", "knowledge");
            item.put("title", document.getTitle());
            item.put("content", document.getContent());
            item.put("ticketId", null);
            item.put("ticketNumber", null);
            documents.add(item);
        }

        List<Ticket> resolved = ticketRepository.findByOrganizationIdAndStatusIn(
                organizationId,
                List.of(TicketStatus.RESOLVED, TicketStatus.CLOSED)
        );
        for (Ticket ticket : resolved) {
            String resolution = commentRepository.findByTicketIdOrderByCreatedAtAsc(ticket.getId()).stream()
                    .map(comment -> comment.getUser().getFullName() + ": " + comment.getBody())
                    .reduce((a, b) -> a + "\n" + b)
                    .orElse("Resolved without additional comments.");
            Map<String, Object> item = new HashMap<>();
            item.put("id", "ticket-" + ticket.getId());
            item.put("type", "ticket");
            item.put("title", ticket.getTicketNumber() + " " + ticket.getSubject());
            item.put("content", ticket.getSubject() + "\n" + ticket.getDescription() + "\nResolution:\n" + resolution);
            item.put("ticketId", ticket.getId());
            item.put("ticketNumber", ticket.getTicketNumber());
            documents.add(item);
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("organizationId", organizationId);
        payload.put("documents", documents);
        aiClient.index(payload);
    }
}
