import { useState, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { PasswordField } from "../components/PasswordField";
import { useAuth } from "../context/AuthContext";

const demos = [
  ["Admin", "zara.a@example.net", "Admin@123"],
  ["Agent", "leo.m@example.net", "Agent@123"],
  ["Employee", "rachel.c@example.org", "Employee@123"],
];

export function LoginPage() {
  const { login } = useAuth();
  const navigate = useNavigate();
  const [email, setEmail] = useState("leo.m@example.net");
  const [password, setPassword] = useState("Agent@123");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setLoading(true);
    setError("");
    try {
      await login(email, password);
      navigate("/app");
    } catch (err) {
      setError(err instanceof Error ? err.message : "Login failed");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="grid min-h-screen place-items-center bg-slate-100 px-4">
      <div className="w-full max-w-md rounded-3xl bg-white p-8 shadow-sm">
        <h1 className="text-2xl font-bold">Sign in to ResolveIQ</h1>
        <p className="mt-2 text-sm text-slate-500">Use a demo account or your company login.</p>
        <form className="mt-6 space-y-4" onSubmit={onSubmit}>
          <label className="block text-sm font-medium">
            Email
            <input className="mt-1 w-full rounded-xl border border-slate-200 px-3 py-2" value={email} onChange={(e) => setEmail(e.target.value)} />
          </label>
          <div className="text-sm font-medium">
            Password
            <PasswordField value={password} onChange={setPassword} autoComplete="current-password" />
          </div>
          {error && <p className="text-sm text-rose-600">{error}</p>}
          <button disabled={loading} className="w-full rounded-xl bg-ink py-2.5 font-semibold text-white">
            {loading ? "Signing in..." : "Sign in"}
          </button>
        </form>
        <div className="mt-6 space-y-2">
          {demos.map(([role, demoEmail, demoPassword]) => (
            <button
              key={role}
              className="flex w-full items-center justify-between rounded-xl bg-slate-50 px-3 py-2 text-left text-sm"
              onClick={() => {
                setEmail(demoEmail);
                setPassword(demoPassword);
              }}
            >
              <span>{role} demo</span>
              <span className="text-slate-500">{demoEmail}</span>
            </button>
          ))}
        </div>
        <p className="mt-6 text-sm text-slate-500">
          New company? <Link className="font-semibold text-teal-700" to="/register">Register</Link>
        </p>
      </div>
    </div>
  );
}
