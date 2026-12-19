import { useState, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import { api } from "../services/api";

export function CreateTicketPage() {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    subject: "",
    description: "",
    category: "SOFTWARE",
    priority: "MEDIUM",
  });
  const [error, setError] = useState("");

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    try {
      const ticket = await api.createTicket(form);
      navigate(`/app/tickets/${ticket.id}`);
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not create ticket");
    }
  }

  return (
    <form className="max-w-2xl space-y-4 rounded-2xl bg-white p-6 shadow-sm" onSubmit={onSubmit}>
      <h1 className="text-2xl font-bold">Create ticket</h1>
      <label className="block text-sm font-medium">
        Subject
        <input className="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2" value={form.subject} onChange={(e) => setForm({ ...form, subject: e.target.value })} required />
      </label>
      <label className="block text-sm font-medium">
        Description
        <textarea className="mt-1 min-h-36 w-full rounded-xl border border-slate-200 px-3 py-2" value={form.description} onChange={(e) => setForm({ ...form, description: e.target.value })} required />
      </label>
      <div className="grid gap-4 md:grid-cols-2">
        <label className="block text-sm font-medium">
          Category
          <select className="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2" value={form.category} onChange={(e) => setForm({ ...form, category: e.target.value })}>
            {["ACCOUNT", "HARDWARE", "SOFTWARE", "NETWORK", "ACCESS", "OTHER"].map((value) => (
              <option key={value}>{value}</option>
            ))}
          </select>
        </label>
        <label className="block text-sm font-medium">
          Priority
          <select className="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2" value={form.priority} onChange={(e) => setForm({ ...form, priority: e.target.value })}>
            {["LOW", "MEDIUM", "HIGH", "URGENT"].map((value) => (
              <option key={value}>{value}</option>
            ))}
          </select>
        </label>
      </div>
      {error && <p className="text-sm text-rose-600">{error}</p>}
      <button className="rounded-xl bg-ink px-4 py-2 font-semibold text-white">Submit ticket</button>
    </form>
  );
}
