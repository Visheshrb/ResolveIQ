package com.resolveiq.dto;

import java.util.List;
import java.util.Map;

public record DashboardResponse(
        long totalTickets,
        long openTickets,
        long inProgressTickets,
        long resolvedToday,
        long urgentOpen,
        Map<String, Long> statusBreakdown,
        Map<String, Long> priorityBreakdown,
        List<TicketSummaryResponse> recentTickets,
        List<TicketSummaryResponse> attentionTickets,
        List<WorkloadItem> workload
) {
    public record WorkloadItem(Long agentId, String agentName, long openTickets) {
    }
}
