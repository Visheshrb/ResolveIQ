import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { PriorityBadge, StatusBadge } from "../components/Badges";
import { useAuth } from "../context/AuthContext";
import { useTicketLiveUpdates } from "../hooks/useTicketLiveUpdates";
import { api } from "../services/api";
import type { DashboardData } from "../types";

export function DashboardPage() {
  const { user } = useAuth();
  const [data, setData] = useState<DashboardData | null>(null);

  const load = useCallback(() => {
    api.dashboard().then(setData).catch(console.error);
  }, []);

  useEffect(() => {
    load();
  }, [load]);

  useTicketLiveUpdates(user?.organizationId, load);

  if (!data) return <p>Loading dashboard...</p>;

  const cards = [
    ["Total tickets", data.totalTickets],
    ["Open", data.openTickets],
    ["In progress", data.inProgressTickets],
    ["Resolved today", data.resolvedToday],
    ["High / urgent", data.urgentOpen],
  ];

  return (
    <div className="space-y-6">
      <div>
        <h1 className="text-2xl font-bold">Dashboard</h1>
        <p className="text-slate-500">Live overview of support work for {user?.organizationName}.</p>
      </div>
      <div className="grid gap-4 md:grid-cols-5">
        {cards.map(([label, value]) => (
          <div key={label} className="rounded-2xl bg-white p-4 shadow-sm">
            <div className="text-sm text-slate-500">{label}</div>
            <div className="mt-2 text-3xl font-bold">{value}</div>
          </div>
        ))}
      </div>
      <div className="grid gap-6 lg:grid-cols-2">
        <section className="rounded-2xl bg-white p-5 shadow-sm">
          <h2 className="font-semibold">Priority breakdown</h2>
          <div className="mt-4 space-y-3">
            {Object.entries(data.priorityBreakdown).map(([key, value]) => (
              <div key={key}>
                <div className="mb-1 flex justify-between text-sm">
                  <span>{key}</span>
                  <span>{value}</span>
                </div>
                <div className="h-2 rounded-full bg-slate-100">
                  <div className="h-2 rounded-full bg-teal-500" style={{ width: `${data.totalTickets ? (value / data.totalTickets) * 100 : 0}%` }} />
                </div>
              </div>
            ))}
          </div>
        </section>
        <section className="rounded-2xl bg-white p-5 shadow-sm">
          <h2 className="font-semibold">Team workload</h2>
          <div className="mt-4 space-y-3">
            {data.workload.length === 0 && <p className="text-sm text-slate-500">Workload is visible to agents and admins.</p>}
            {data.workload.map((item) => (
              <div key={item.agentId} className="flex items-center justify-between rounded-xl bg-slate-50 px-3 py-2">
                <span>{item.agentName}</span>
                <span className="font-semibold">{item.openTickets} active</span>
              </div>
            ))}
          </div>
        </section>
      </div>
      <div className="grid gap-6 lg:grid-cols-2">
        <TicketList title="Recently created" tickets={data.recentTickets} />
        <TicketList title="Needs attention" tickets={data.attentionTickets} />
      </div>
    </div>
  );
}

function TicketList({ title, tickets }: { title: string; tickets: DashboardData["recentTickets"] }) {
  return (
    <section className="rounded-2xl bg-white p-5 shadow-sm">
      <h2 className="font-semibold">{title}</h2>
      <div className="mt-4 space-y-3">
        {tickets.map((ticket) => (
          <Link key={ticket.id} to={`/app/tickets/${ticket.id}`} className="block rounded-xl border border-slate-100 p-3 hover:bg-slate-50">
            <div className="flex items-center justify-between gap-3">
              <div>
                <div className="text-xs text-slate-500">{ticket.ticketNumber}</div>
                <div className="font-medium">{ticket.subject}</div>
              </div>
              <div className="flex gap-2">
                <PriorityBadge value={ticket.priority} />
                <StatusBadge value={ticket.status} />
              </div>
            </div>
          </Link>
        ))}
      </div>
    </section>
  );
}
