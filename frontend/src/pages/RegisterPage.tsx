import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { PasswordField } from "../components/PasswordField";
import { useAuth } from "../context/AuthContext";

export function RegisterPage() {
  const { register } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ companyName: "", fullName: "", email: "", password: "" });
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setLoading(true);
    setError("");
    try {
      await register(form);
      navigate("/app");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Registration failed");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="grid min-h-screen place-items-center bg-slate-100 px-4">
      <form className="w-full max-w-md space-y-4 rounded-3xl bg-white p-8 shadow-sm" onSubmit={onSubmit}>
        <h1 className="text-2xl font-bold">Register your company</h1>
        <label className="block text-sm font-medium">
          Company name
          <input className="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2" value={form.companyName} onChange={(e) => setForm({ ...form, companyName: e.target.value })} required />
        </label>
        <label className="block text-sm font-medium">
          Your name
          <input className="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
        </label>
        <label className="block text-sm font-medium">
          Email
          <input type="email" className="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
        </label>
        <div className="text-sm font-medium">
          Password
          <PasswordField value={form.password} onChange={(password) => setForm({ ...form, password })} required autoComplete="new-password" />
        </div>
        {error && <p className="text-sm text-rose-600">{error}</p>}
        <button disabled={loading} className="w-full rounded-xl bg-ink py-2.5 font-semibold text-white">
          {loading ? "Creating workspace..." : "Create workspace"}
        </button>
        <p className="text-sm text-slate-500">
          Already have an account? <Link className="font-semibold text-teal-700" to="/login">Sign in</Link>
        </p>
      </form>
    </div>
  );
}
