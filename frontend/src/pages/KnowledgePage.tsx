import { useEffect, useState, type FormEvent } from "react";
import { useAuth } from "../context/AuthContext";
import { api } from "../services/api";
import type { KnowledgeArticle } from "../types";

export function KnowledgePage() {
  const { user } = useAuth();
  const [articles, setArticles] = useState<KnowledgeArticle[]>([]);
  const [form, setForm] = useState({ title: "", content: "", category: "SOFTWARE" });
  const staff = user?.role !== "EMPLOYEE";

  function load() {
    api.knowledge().then(setArticles).catch(console.error);
  }

  useEffect(() => {
    load();
  }, []);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    await api.createKnowledge(form);
    setForm({ title: "", content: "", category: "SOFTWARE" });
    load();
  }

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-2xl font-bold">Knowledge base</h1>
        <p className="text-slate-500">Company FAQs and troubleshooting guides used by the AI assistant.</p>
      </div>
      {staff && (
        <form className="space-y-3 rounded-2xl bg-white p-5 shadow-sm" onSubmit={onSubmit}>
          <input className="w-full rounded-xl border border-slate-200 px-3 py-2" placeholder="Article title" value={form.title} onChange={(e) => setForm({ ...form, title: e.target.value })} required />
          <textarea className="min-h-28 w-full rounded-xl border border-slate-200 px-3 py-2" placeholder="Article content" value={form.content} onChange={(e) => setForm({ ...form, content: e.target.value })} required />
          <button className="rounded-xl bg-ink px-4 py-2 text-white">Add article</button>
        </form>
      )}
      <div className="grid gap-4">
        {articles.map((article) => (
          <article key={article.id} className="rounded-2xl bg-white p-5 shadow-sm">
            <div className="flex items-start justify-between gap-3">
              <div>
                <div className="text-xs uppercase tracking-wide text-teal-700">{article.category}</div>
                <h2 className="text-lg font-semibold">{article.title}</h2>
              </div>
              {staff && (
                <button className="text-sm text-rose-600" onClick={() => api.deleteKnowledge(article.id).then(load)}>
                  Delete
                </button>
              )}
            </div>
            <p className="mt-3 whitespace-pre-wrap text-sm text-slate-600">{article.content}</p>
          </article>
        ))}
      </div>
    </div>
  );
}
