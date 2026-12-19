package com.resolveiq.service;

import com.resolveiq.dto.CommentRequest;
import com.resolveiq.dto.CommentResponse;
import com.resolveiq.dto.CreateTicketRequest;
import com.resolveiq.dto.HistoryResponse;
import com.resolveiq.dto.PageResponse;
import com.resolveiq.dto.TicketDetailResponse;
import com.resolveiq.dto.TicketSummaryResponse;
import com.resolveiq.dto.UpdateTicketRequest;
import com.resolveiq.entity.Comment;
import com.resolveiq.entity.Role;
import com.resolveiq.entity.Ticket;
import com.resolveiq.entity.TicketCategory;
import com.resolveiq.entity.TicketHistory;
import com.resolveiq.entity.TicketPriority;
import com.resolveiq.entity.TicketSequence;
import com.resolveiq.entity.TicketStatus;
import com.resolveiq.entity.User;
import com.resolveiq.exception.ApiException;
import com.resolveiq.repository.CommentRepository;
import com.resolveiq.repository.TicketHistoryRepository;
import com.resolveiq.repository.TicketRepository;
import com.resolveiq.repository.TicketSequenceRepository;
import com.resolveiq.repository.UserRepository;
import com.resolveiq.security.AuthUser;
import com.resolveiq.security.SecurityUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final TicketSequenceRepository ticketSequenceRepository;
    private final UserRepository userRepository;
    private final CommentRepository commentRepository;
    private final TicketHistoryRepository ticketHistoryRepository;
    private final RealtimePublisher realtimePublisher;
    private final AiIndexService aiIndexService;

    public TicketService(
            TicketRepository ticketRepository,
            TicketSequenceRepository ticketSequenceRepository,
            UserRepository userRepository,
            CommentRepository commentRepository,
            TicketHistoryRepository ticketHistoryRepository,
            RealtimePublisher realtimePublisher,
            AiIndexService aiIndexService
    ) {
        this.ticketRepository = ticketRepository;
        this.ticketSequenceRepository = ticketSequenceRepository;
        this.userRepository = userRepository;
        this.commentRepository = commentRepository;
        this.ticketHistoryRepository = ticketHistoryRepository;
        this.realtimePublisher = realtimePublisher;
        this.aiIndexService = aiIndexService;
    }

    public PageResponse<TicketSummaryResponse> list(
            TicketStatus status,
            TicketPriority priority,
            TicketCategory category,
            Long assigneeId,
            String q,
            int page,
            int size
    ) {
        AuthUser current = SecurityUtils.currentUser();
        Long createdById = current.getRole() == Role.EMPLOYEE ? current.getId() : null;
        Page<Ticket> result = ticketRepository.search(
                current.getOrganizationId(),
                status,
                priority,
                category,
                assigneeId,
                createdById,
                q,
                PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        );
        return PageResponse.from(result.map(TicketSummaryResponse::from));
    }

    public TicketDetailResponse get(Long id) {
        Ticket ticket = requireVisibleTicket(id);
        return toDetail(ticket);
    }

    @Transactional
    public TicketDetailResponse create(CreateTicketRequest request) {
        AuthUser current = SecurityUtils.currentUser();
        User creator = userRepository.findById(current.getId())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Authentication required"));

        Ticket ticket = new Ticket();
        ticket.setOrganization(creator.getOrganization());
        ticket.setTicketNumber(nextTicketNumber(current.getOrganizationId()));
        ticket.setSubject(request.subject().trim());
        ticket.setDescription(request.description().trim());
        ticket.setCategory(request.category());
        ticket.setPriority(request.priority());
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setCreatedBy(creator);
        ticketRepository.save(ticket);

        addHistory(ticket, creator, "CREATED", "Ticket created");
        realtimePublisher.ticketEvent(current.getOrganizationId(), "TICKET_CREATED", ticket.getId(), ticket.getTicketNumber());
        return toDetail(ticket);
    }

    @Transactional
    public TicketDetailResponse update(Long id, UpdateTicketRequest request) {
        AuthUser current = SecurityUtils.currentUser();
        if (!current.isStaff()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Only agents and admins can update tickets");
        }
        Ticket ticket = requireVisibleTicket(id);
        User actor = userRepository.findById(current.getId()).orElseThrow();

        if (request.status() != null && request.status() != ticket.getStatus()) {
            ticket.setStatus(request.status());
            if (request.status() == TicketStatus.RESOLVED || request.status() == TicketStatus.CLOSED) {
                ticket.setResolvedAt(Instant.now());
            } else {
                ticket.setResolvedAt(null);
            }
            addHistory(ticket, actor, "STATUS_CHANGED", "Status changed to " + request.status().name());
        }
        if (request.priority() != null && request.priority() != ticket.getPriority()) {
            ticket.setPriority(request.priority());
            addHistory(ticket, actor, "PRIORITY_CHANGED", "Priority changed to " + request.priority().name());
        }
        if (request.category() != null && request.category() != ticket.getCategory()) {
            ticket.setCategory(request.category());
            addHistory(ticket, actor, "CATEGORY_CHANGED", "Category changed to " + request.category().name());
        }
        if (request.assignedToId() != null) {
            User assignee = userRepository.findByIdAndOrganizationId(request.assignedToId(), current.getOrganizationId())
                    .orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "Assignee not found"));
            if (assignee.getRole() == Role.EMPLOYEE) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Tickets can only be assigned to agents or admins");
            }
            ticket.setAssignedTo(assignee);
            if (ticket.getStatus() == TicketStatus.OPEN) {
                ticket.setStatus(TicketStatus.IN_PROGRESS);
            }
            addHistory(ticket, actor, "ASSIGNED", "Assigned to " + assignee.getFullName());
        }

        ticketRepository.save(ticket);
        realtimePublisher.ticketEvent(current.getOrganizationId(), "TICKET_UPDATED", ticket.getId(), ticket.getTicketNumber());
        if (ticket.getStatus() == TicketStatus.RESOLVED || ticket.getStatus() == TicketStatus.CLOSED) {
            aiIndexService.reindexOrganization(current.getOrganizationId());
        }
        return toDetail(ticket);
    }

    @Transactional
    public CommentResponse addComment(Long ticketId, CommentRequest request) {
        Ticket ticket = requireVisibleTicket(ticketId);
        AuthUser current = SecurityUtils.currentUser();
        User actor = userRepository.findById(current.getId()).orElseThrow();

        Comment comment = new Comment();
        comment.setTicket(ticket);
        comment.setUser(actor);
        comment.setBody(request.body().trim());
        commentRepository.save(comment);
        addHistory(ticket, actor, "COMMENTED", "Added a comment");
        ticket.setUpdatedAt(Instant.now());
        ticketRepository.save(ticket);
        realtimePublisher.ticketEvent(current.getOrganizationId(), "TICKET_COMMENTED", ticket.getId(), ticket.getTicketNumber());
        return CommentResponse.from(comment);
    }

    public Ticket requireVisibleTicket(Long id) {
        AuthUser current = SecurityUtils.currentUser();
        Ticket ticket = ticketRepository.findByIdAndOrganizationId(id, current.getOrganizationId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Ticket not found"));
        if (current.getRole() == Role.EMPLOYEE && !ticket.getCreatedBy().getId().equals(current.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "You can only view your own tickets");
        }
        return ticket;
    }

    public TicketDetailResponse toDetail(Ticket ticket) {
        List<CommentResponse> comments = commentRepository.findByTicketIdOrderByCreatedAtAsc(ticket.getId())
                .stream()
                .map(CommentResponse::from)
                .toList();
        List<HistoryResponse> history = ticketHistoryRepository.findByTicketIdOrderByCreatedAtAsc(ticket.getId())
                .stream()
                .map(HistoryResponse::from)
                .toList();
        return TicketDetailResponse.from(ticket, comments, history);
    }

    public void saveSummary(Ticket ticket, String summary) {
        ticket.setAiSummary(summary);
        ticketRepository.save(ticket);
    }

    private String nextTicketNumber(Long organizationId) {
        TicketSequence sequence = ticketSequenceRepository.findByOrganizationIdForUpdate(organizationId)
                .orElseThrow(() -> new ApiException(HttpStatus.INTERNAL_SERVER_ERROR, "Ticket sequence missing"));
        int number = sequence.getNextNumber();
        sequence.setNextNumber(number + 1);
        ticketSequenceRepository.save(sequence);
        return "REQ-" + number;
    }

    private void addHistory(Ticket ticket, User user, String action, String details) {
        TicketHistory history = new TicketHistory();
        history.setTicket(ticket);
        history.setUser(user);
        history.setAction(action);
        history.setDetails(details);
        ticketHistoryRepository.save(history);
    }
}
