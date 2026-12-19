package com.resolveiq.controller;

import com.resolveiq.dto.CommentRequest;
import com.resolveiq.dto.CommentResponse;
import com.resolveiq.dto.CreateTicketRequest;
import com.resolveiq.dto.PageResponse;
import com.resolveiq.dto.TicketDetailResponse;
import com.resolveiq.dto.TicketSummaryResponse;
import com.resolveiq.dto.UpdateTicketRequest;
import com.resolveiq.entity.TicketCategory;
import com.resolveiq.entity.TicketPriority;
import com.resolveiq.entity.TicketStatus;
import com.resolveiq.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService ticketService;

    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping
    public PageResponse<TicketSummaryResponse> list(
            @RequestParam(required = false) TicketStatus status,
            @RequestParam(required = false) TicketPriority priority,
            @RequestParam(required = false) TicketCategory category,
            @RequestParam(required = false) Long assigneeId,
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ticketService.list(status, priority, category, assigneeId, q, page, size);
    }

    @PostMapping
    public TicketDetailResponse create(@Valid @RequestBody CreateTicketRequest request) {
        return ticketService.create(request);
    }

    @GetMapping("/{id}")
    public TicketDetailResponse get(@PathVariable Long id) {
        return ticketService.get(id);
    }

    @PatchMapping("/{id}")
    public TicketDetailResponse update(@PathVariable Long id, @RequestBody UpdateTicketRequest request) {
        return ticketService.update(id, request);
    }

    @PostMapping("/{id}/comments")
    public CommentResponse comment(@PathVariable Long id, @Valid @RequestBody CommentRequest request) {
        return ticketService.addComment(id, request);
    }
}
