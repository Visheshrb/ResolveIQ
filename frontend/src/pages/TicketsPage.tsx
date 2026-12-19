import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { PriorityBadge, StatusBadge } from "../components/Badges";
import { useAuth } from "../context/AuthContext";
import { useTicketLiveUpdates } from "../hooks/useTicketLiveUpdates";
import { api } from "../services/api";
import type { TicketSummary } from "../types";

export function TicketsPage() {
  const { user } = useAuth();
  const [tickets, setTickets] = useState<TicketSummary[]>([]);
  const [q, setQ] = useState("");
  const [status, setStatus] = useState("");
  const [priority, setPriority] = useState("");

  const load = useCallback(() => {
    const params: Record<string, string> = { page: "0", size: "20" };
    if (q) params.q = q;
    if (status) params.status = status;
    if (priority) params.priority = priority;
    api.tickets(params).then((page) => setTickets(page.content)).catch(console.error);
  }, [q, status, priority]);

  useEffect(() => {
    load();
  }, [load]);

  useTicketLiveUpdates(user?.organizationId, load);

  return (
    <div className="space-y-5">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <h1 className="text-2xl font-bold">Tickets</h1>
          <p className="text-slate-500">Search, filter, and open any request in the queue.</p>
        </div>
        <Link to="/app/tickets/new" className="rounded-xl bg-ink px-4 py-2 text-sm font-semibold text-white">
          Create ticket
        </Link>
      </div>
      <div className="grid gap-3 rounded-2xl bg-white p-4 shadow-sm md:grid-cols-3">
        <input className="rounded-xl border border-slate-200 px-3 py-2" placeholder="Search tickets" value={q} onChange={(e) => setQ(e.target.value)} />
        <select className="rounded-xl border border-slate-200 px-3 py-2" value={status} onChange={(e) => setStatus(e.target.value)}>
          <option value="">All statuses</option>
          {["OPEN", "IN_PROGRESS", "WAITING", "RESOLVED", "CLOSED"].map((value) => (
            <option key={value}>{value}</option>
          ))}
        </select>
        <select className="rounded-xl border border-slate-200 px-3 py-2" value={priority} onChange={(e) => setPriority(e.target.value)}>
          <option value="">All priorities</option>
          {["LOW", "MEDIUM", "HIGH", "URGENT"].map((value) => (
            <option key={value}>{value}</option>
          ))}
        </select>
      </div>
      <div className="overflow-hidden rounded-2xl bg-white shadow-sm">
        <table className="w-full text-left text-sm">
          <thead className="bg-slate-50 text-slate-500">
            <tr>
              <th className="px-4 py-3">Ticket</th>
              <th className="px-4 py-3">Requester</th>
              <th className="px-4 py-3">Assignee</th>
              <th className="px-4 py-3">Priority</th>
              <th className="px-4 py-3">Status</th>
            </tr>
          </thead>
          <tbody>
            {tickets.map((ticket) => (
              <tr key={ticket.id} className="border-t border-slate-100">
                <td className="px-4 py-3">
                  <Link to={`/app/tickets/${ticket.id}`} className="font-medium hover:text-teal-700">
                    {ticket.ticketNumber} · {ticket.subject}
                  </Link>
                </td>
                <td className="px-4 py-3">{ticket.createdByName}</td>
                <td className="px-4 py-3">{ticket.assignedToName || "Unassigned"}</td>
                <td className="px-4 py-3"><PriorityBadge value={ticket.priority} /></td>
                <td className="px-4 py-3"><StatusBadge value={ticket.status} /></td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
