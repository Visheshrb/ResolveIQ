import { useCallback, useEffect, useState, type FormEvent } from "react";
import { useParams } from "react-router-dom";
import { PriorityBadge, StatusBadge } from "../components/Badges";
import { useAuth } from "../context/AuthContext";
import { useTicketLiveUpdates } from "../hooks/useTicketLiveUpdates";
import { api } from "../services/api";
import type { AiResult, TicketDetail, User } from "../types";

export function TicketDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();
  const [ticket, setTicket] = useState<TicketDetail | null>(null);
  const [agents, setAgents] = useState<User[]>([]);
  const [comment, setComment] = useState("");
  const [ai, setAi] = useState<AiResult | null>(null);
  const [aiLoading, setAiLoading] = useState("");

  const load = useCallback(() => {
    if (!id) return;
    api.ticket(Number(id)).then(setTicket).catch(console.error);
  }, [id]);

  useEffect(() => {
    load();
    if (user && user.role !== "EMPLOYEE") {
      api.agents().then(setAgents).catch(console.error);
    }
  }, [load, user]);

  useTicketLiveUpdates(user?.organizationId, load);

  async function onComment(event: FormEvent) {
    event.preventDefault();
    if (!ticket || !comment.trim()) return;
    await api.comment(ticket.id, comment);
    setComment("");
    load();
  }

  async function update(payload: Record<string, unknown>) {
    if (!ticket) return;
    const updated = await api.updateTicket(ticket.id, payload);
    setTicket(updated);
  }

  async function runAi(kind: "summarize" | "suggest" | "similar") {
    if (!ticket) return;
    setAiLoading(kind);
    try {
      const result = kind === "summarize" ? await api.summarize(ticket.id) : kind === "suggest" ? await api.suggest(ticket.id) : await api.similar(ticket.id);
      setAi(result);
      if (kind === "summarize") load();
    } finally {
      setAiLoading("");
    }
  }

  if (!ticket) return <p>Loading ticket...</p>;
  const staff = user?.role !== "EMPLOYEE";

  return (
    <div className="grid gap-6 xl:grid-cols-[1.4fr_0.8fr]">
      <div className="space-y-5">
        <div className="rounded-2xl bg-white p-6 shadow-sm">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div>
              <div className="text-sm text-slate-500">{ticket.ticketNumber}</div>
              <h1 className="text-2xl font-bold">{ticket.subject}</h1>
            </div>
            <div className="flex gap-2">
              <PriorityBadge value={ticket.priority} />
              <StatusBadge value={ticket.status} />
            </div>
          </div>
          <p className="mt-4 whitespace-pre-wrap text-slate-700">{ticket.description}</p>
          <div className="mt-4 grid gap-2 text-sm text-slate-500 md:grid-cols-2">
            <div>Requester: {ticket.createdBy.fullName}</div>
            <div>Assignee: {ticket.assignedTo?.fullName || "Unassigned"}</div>
            <div>Category: {ticket.category}</div>
            <div>Updated: {new Date(ticket.updatedAt).toLocaleString()}</div>
          </div>
          {ticket.aiSummary && (
            <div className="mt-4 rounded-xl bg-teal-50 p-3 text-sm text-teal-900">
              <strong>AI summary:</strong> {ticket.aiSummary}
            </div>
          )}
        </div>

        {staff && (
          <div className="grid gap-3 rounded-2xl bg-white p-5 shadow-sm md:grid-cols-3">
            <select className="rounded-xl border border-slate-200 px-3 py-2" value={ticket.status} onChange={(e) => update({ status: e.target.value })}>
              {["OPEN", "IN_PROGRESS", "WAITING", "RESOLVED", "CLOSED"].map((value) => (
                <option key={value}>{value}</option>
              ))}
            </select>
            <select className="rounded-xl border border-slate-200 px-3 py-2" value={ticket.priority} onChange={(e) => update({ priority: e.target.value })}>
              {["LOW", "MEDIUM", "HIGH", "URGENT"].map((value) => (
                <option key={value}>{value}</option>
              ))}
            </select>
            <select
              className="rounded-xl border border-slate-200 px-3 py-2"
              value={ticket.assignedTo?.id || ""}
              onChange={(e) => update({ assignedToId: Number(e.target.value) })}
            >
              <option value="">Assign agent</option>
              {agents.map((agent) => (
                <option key={agent.id} value={agent.id}>
                  {agent.fullName}
                </option>
              ))}
            </select>
          </div>
        )}

        <section className="rounded-2xl bg-white p-5 shadow-sm">
          <h2 className="font-semibold">Conversation</h2>
          <div className="mt-4 space-y-3">
            {ticket.comments.map((item) => (
              <div key={item.id} className="rounded-xl bg-slate-50 p-3">
                <div className="text-sm font-medium">{item.userName} · {item.userRole}</div>
                <p className="mt-1 text-sm text-slate-700">{item.body}</p>
              </div>
            ))}
          </div>
          <form className="mt-4 flex gap-2" onSubmit={onComment}>
            <input className="flex-1 rounded-xl border border-slate-200 px-3 py-2" value={comment} onChange={(e) => setComment(e.target.value)} placeholder="Write an update" />
            <button className="rounded-xl bg-ink px-4 py-2 text-white">Send</button>
          </form>
        </section>

        <section className="rounded-2xl bg-white p-5 shadow-sm">
          <h2 className="font-semibold">Activity history</h2>
          <div className="mt-4 space-y-3">
            {ticket.history.map((item) => (
              <div key={item.id} className="text-sm">
                <span className="font-medium">{item.actorName}</span> {item.details}
                <div className="text-xs text-slate-400">{new Date(item.createdAt).toLocaleString()}</div>
              </div>
            ))}
          </div>
        </section>
      </div>

      {staff && (
        <aside className="space-y-4 rounded-2xl bg-white p-5 shadow-sm">
          <h2 className="font-semibold">AI assistant</h2>
          <p className="text-sm text-slate-500">Suggestions stay advisory. Agents decide the next action.</p>
          <div className="flex flex-col gap-2">
            <button className="rounded-xl bg-slate-100 px-3 py-2 text-sm" onClick={() => runAi("summarize")}>
              {aiLoading === "summarize" ? "Summarizing..." : "Summarize ticket"}
            </button>
            <button className="rounded-xl bg-slate-100 px-3 py-2 text-sm" onClick={() => runAi("suggest")}>
              {aiLoading === "suggest" ? "Searching knowledge..." : "Suggest solution"}
            </button>
            <button className="rounded-xl bg-slate-100 px-3 py-2 text-sm" onClick={() => runAi("similar")}>
              {aiLoading === "similar" ? "Finding matches..." : "Find similar tickets"}
            </button>
          </div>
          {ai && (
            <div className="space-y-3 text-sm">
              {ai.usedFallback && <p className="text-amber-700">Using fallback guidance because the local model was unavailable or incomplete.</p>}
              {ai.summary && <p><strong>Summary:</strong> {ai.summary}</p>}
              {ai.suggestion && <p className="whitespace-pre-wrap"><strong>Suggestion:</strong> {ai.suggestion}</p>}
              {ai.sources?.length > 0 && (
                <div>
                  <strong>Sources</strong>
                  {ai.sources.map((source) => (
                    <div key={source.title} className="mt-2 rounded-xl bg-slate-50 p-2">
                      <div className="font-medium">{source.title}</div>
                      <div className="text-slate-600">{source.excerpt}</div>
                    </div>
                  ))}
                </div>
              )}
              {ai.similarTickets?.length > 0 && (
                <div>
                  <strong>Similar tickets</strong>
                  {ai.similarTickets.map((item) => (
                    <div key={`${item.ticketNumber}-${item.subject}`} className="mt-2 rounded-xl bg-slate-50 p-2">
                      <div className="font-medium">{item.ticketNumber} · {item.subject}</div>
                      <div className="text-slate-600">{item.resolution}</div>
                    </div>
                  ))}
                </div>
              )}
            </div>
          )}
        </aside>
      )}
    </div>
  );
}
