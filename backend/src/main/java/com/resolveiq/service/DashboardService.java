package com.resolveiq.service;

import com.resolveiq.dto.DashboardResponse;
import com.resolveiq.dto.TicketSummaryResponse;
import com.resolveiq.entity.Role;
import com.resolveiq.entity.Ticket;
import com.resolveiq.entity.TicketPriority;
import com.resolveiq.entity.TicketStatus;
import com.resolveiq.entity.User;
import com.resolveiq.repository.TicketRepository;
import com.resolveiq.repository.UserRepository;
import com.resolveiq.security.AuthUser;
import com.resolveiq.security.SecurityUtils;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    private static final List<TicketStatus> ACTIVE = List.of(TicketStatus.OPEN, TicketStatus.IN_PROGRESS, TicketStatus.WAITING);

    private final TicketRepository ticketRepository;
    private final UserRepository userRepository;

    public DashboardService(TicketRepository ticketRepository, UserRepository userRepository) {
        this.ticketRepository = ticketRepository;
        this.userRepository = userRepository;
    }

    public DashboardResponse getDashboard() {
        AuthUser current = SecurityUtils.currentUser();
        Long orgId = current.getOrganizationId();
        Instant startOfDay = LocalDate.now(ZoneOffset.UTC).atStartOfDay().toInstant(ZoneOffset.UTC);

        List<Ticket> orgTickets;
        if (current.getRole() == Role.EMPLOYEE) {
            orgTickets = ticketRepository.search(orgId, null, null, null, null, current.getId(), null,
                    org.springframework.data.domain.PageRequest.of(0, 500)).getContent();
        } else {
            orgTickets = ticketRepository.search(orgId, null, null, null, null, null, null,
                    org.springframework.data.domain.PageRequest.of(0, 500)).getContent();
        }

        long total = orgTickets.size();
        long open = orgTickets.stream().filter(t -> t.getStatus() == TicketStatus.OPEN).count();
        long inProgress = orgTickets.stream().filter(t -> t.getStatus() == TicketStatus.IN_PROGRESS).count();
        long resolvedToday = orgTickets.stream()
                .filter(t -> t.getResolvedAt() != null && !t.getResolvedAt().isBefore(startOfDay))
                .count();
        long urgentOpen = orgTickets.stream()
                .filter(t -> ACTIVE.contains(t.getStatus()) && (t.getPriority() == TicketPriority.URGENT || t.getPriority() == TicketPriority.HIGH))
                .count();

        Map<String, Long> statusBreakdown = new LinkedHashMap<>();
        for (TicketStatus status : TicketStatus.values()) {
            statusBreakdown.put(status.name(), orgTickets.stream().filter(t -> t.getStatus() == status).count());
        }
        Map<String, Long> priorityBreakdown = new LinkedHashMap<>();
        for (TicketPriority priority : TicketPriority.values()) {
            priorityBreakdown.put(priority.name(), orgTickets.stream().filter(t -> t.getPriority() == priority).count());
        }

        List<TicketSummaryResponse> recent = orgTickets.stream()
                .sorted((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()))
                .limit(8)
                .map(TicketSummaryResponse::from)
                .toList();

        Instant staleBefore = Instant.now().minusSeconds(48 * 3600);
        List<TicketSummaryResponse> attention = orgTickets.stream()
                .filter(t -> ACTIVE.contains(t.getStatus()))
                .filter(t -> t.getPriority() == TicketPriority.URGENT
                        || t.getPriority() == TicketPriority.HIGH
                        || t.getCreatedAt().isBefore(staleBefore))
                .sorted((a, b) -> a.getCreatedAt().compareTo(b.getCreatedAt()))
                .limit(8)
                .map(TicketSummaryResponse::from)
                .toList();

        List<DashboardResponse.WorkloadItem> workload = List.of();
        if (current.isStaff()) {
            List<User> agents = userRepository.findByOrganizationIdAndRoleInAndActiveTrueOrderByFullNameAsc(
                    orgId, List.of(Role.ADMIN, Role.AGENT)
            );
            workload = agents.stream()
                    .map(agent -> new DashboardResponse.WorkloadItem(
                            agent.getId(),
                            agent.getFullName(),
                            ticketRepository.findByOrganizationIdAndAssignedToIdAndStatusIn(orgId, agent.getId(), ACTIVE).size()
                    ))
                    .toList();
        }

        return new DashboardResponse(
                total, open, inProgress, resolvedToday, urgentOpen,
                statusBreakdown, priorityBreakdown, recent, attention, workload
        );
    }
}
