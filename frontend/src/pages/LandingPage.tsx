import { Link } from "react-router-dom";

export function LandingPage() {
  return (
    <div className="min-h-screen bg-ink text-white">
      <header className="mx-auto flex max-w-6xl items-center justify-between px-6 py-6">
        <div className="flex items-center gap-3">
          <div className="grid h-10 w-10 place-items-center rounded-xl bg-brand font-bold text-ink">IQ</div>
          <span className="text-lg font-semibold">ResolveIQ</span>
        </div>
        <div className="flex gap-3">
          <Link to="/login" className="rounded-xl px-4 py-2 text-sm text-slate-200">
            Sign in
          </Link>
          <Link to="/register" className="rounded-xl bg-brand px-4 py-2 text-sm font-semibold text-ink">
            Register company
          </Link>
        </div>
      </header>
      <main className="mx-auto grid max-w-6xl gap-10 px-6 py-16 lg:grid-cols-2 lg:items-center">
        <div>
          <p className="text-sm font-semibold uppercase tracking-[0.2em] text-brand">Intelligent service desk</p>
          <h1 className="mt-4 text-4xl font-bold leading-tight lg:text-5xl">
            One place to capture, resolve, and learn from every support request.
          </h1>
          <p className="mt-5 max-w-xl text-slate-300">
            ResolveIQ helps companies manage tickets, keep teams aligned, and use generative AI to summarize issues,
            retrieve similar cases, and suggest solutions from the knowledge base.
          </p>
          <div className="mt-8 flex flex-wrap gap-3">
            <Link to="/login" className="rounded-xl bg-white px-5 py-3 text-sm font-semibold text-ink">
              Open demo workspace
            </Link>
            <Link to="/register" className="rounded-xl border border-white/20 px-5 py-3 text-sm font-semibold">
              Start with your company
            </Link>
          </div>
        </div>
        <div className="rounded-3xl border border-white/10 bg-white/5 p-6">
          <div className="grid gap-4 sm:grid-cols-2">
            {[
              ["Ticket workflow", "Create, assign, comment, and resolve with a full activity history."],
              ["Role-based access", "Employees, agents, and admins each get the right workspace."],
              ["AI assistance", "Summaries, RAG suggestions, and similar resolved tickets."],
              ["Live updates", "Status changes appear without refreshing the page."],
            ].map(([title, copy]) => (
              <div key={title} className="rounded-2xl bg-ink/60 p-4">
                <h2 className="font-semibold">{title}</h2>
                <p className="mt-2 text-sm text-slate-300">{copy}</p>
              </div>
            ))}
          </div>
        </div>
      </main>
    </div>
  );
}
