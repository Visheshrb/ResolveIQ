import { useEffect, useState, type FormEvent } from "react";
import { PasswordField } from "../components/PasswordField";
import { useAuth } from "../context/AuthContext";
import { api } from "../services/api";
import type { Role, User } from "../types";

type EditState = {
  fullName: string;
  email: string;
  role: Role;
  active: boolean;
  password: string;
};

export function UsersPage() {
  const { user: currentUser } = useAuth();
  const [users, setUsers] = useState<User[]>([]);
  const [form, setForm] = useState({ fullName: "", email: "", password: "Welcome@123", role: "EMPLOYEE" as Role });
  const [editingId, setEditingId] = useState<number | null>(null);
  const [edit, setEdit] = useState<EditState | null>(null);
  const [error, setError] = useState("");
  const [saving, setSaving] = useState(false);

  function load() {
    api.users().then(setUsers).catch((err) => setError(err instanceof Error ? err.message : "Could not load team"));
  }

  useEffect(() => {
    load();
  }, []);

  async function onSubmit(event: FormEvent) {
    event.preventDefault();
    setError("");
    try {
      await api.createUser(form);
      setForm({ fullName: "", email: "", password: "Welcome@123", role: "EMPLOYEE" });
      load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not create user");
    }
  }

  function startEdit(user: User) {
    setEditingId(user.id);
    setEdit({
      fullName: user.fullName,
      email: user.email,
      role: user.role,
      active: user.active,
      password: "",
    });
    setError("");
  }

  async function saveEdit(userId: number) {
    if (!edit) return;
    setSaving(true);
    setError("");
    try {
      await api.updateUser(userId, {
        fullName: edit.fullName,
        email: edit.email,
        role: edit.role,
        active: edit.active,
        password: edit.password.trim() ? edit.password : undefined,
      });
      setEditingId(null);
      setEdit(null);
      load();
    } catch (err) {
      setError(err instanceof Error ? err.message : "Could not update user");
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="space-y-5">
      <div>
        <h1 className="text-2xl font-bold">Team</h1>
        <p className="text-slate-500">Admins can view every member and edit names, emails, roles, status, and passwords.</p>
      </div>
      <form className="grid gap-3 rounded-2xl bg-white p-5 shadow-sm md:grid-cols-5" onSubmit={onSubmit}>
        <input className="rounded-xl border border-slate-200 px-3 py-2" placeholder="Full name" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} required />
        <input className="rounded-xl border border-slate-200 px-3 py-2" placeholder="Email" value={form.email} onChange={(e) => setForm({ ...form, email: e.target.value })} required />
        <PasswordField className="" label="Temporary password" placeholder="Temporary password" value={form.password} onChange={(password) => setForm({ ...form, password })} required autoComplete="new-password" />
        <select className="rounded-xl border border-slate-200 px-3 py-2" value={form.role} onChange={(e) => setForm({ ...form, role: e.target.value as Role })}>
          <option>EMPLOYEE</option>
          <option>AGENT</option>
          <option>ADMIN</option>
        </select>
        <button className="rounded-xl bg-ink px-4 py-2 text-white">Add user</button>
        {error && <p className="md:col-span-5 text-sm text-rose-600">{error}</p>}
      </form>
      <div className="overflow-x-auto rounded-2xl bg-white shadow-sm">
        <table className="w-full min-w-[860px] text-left text-sm">
          <thead className="bg-slate-50 text-slate-500">
            <tr>
              <th className="px-4 py-3">Name</th>
              <th className="px-4 py-3">Email</th>
              <th className="px-4 py-3">Role</th>
              <th className="px-4 py-3">Status</th>
              <th className="px-4 py-3">Actions</th>
            </tr>
          </thead>
          <tbody>
            {users.map((user) => {
              const isEditing = editingId === user.id && edit;
              const isSelf = currentUser?.id === user.id;
              return (
                <tr key={user.id} className="border-t border-slate-100 align-top">
                  <td className="px-4 py-3">
                    {isEditing ? (
                      <input className="w-full rounded-lg border border-slate-200 px-2 py-1.5" value={edit.fullName} onChange={(e) => setEdit({ ...edit, fullName: e.target.value })} />
                    ) : (
                      user.fullName
                    )}
                  </td>
                  <td className="px-4 py-3">
                    {isEditing ? (
                      <input className="w-full rounded-lg border border-slate-200 px-2 py-1.5" value={edit.email} onChange={(e) => setEdit({ ...edit, email: e.target.value })} />
                    ) : (
                      user.email
                    )}
                  </td>
                  <td className="px-4 py-3">
                    {isEditing ? (
                      <select
                        className="w-full rounded-lg border border-slate-200 px-2 py-1.5"
                        value={edit.role}
                        disabled={isSelf}
                        onChange={(e) => setEdit({ ...edit, role: e.target.value as Role })}
                      >
                        <option>EMPLOYEE</option>
                        <option>AGENT</option>
                        <option>ADMIN</option>
                      </select>
                    ) : (
                      user.role
                    )}
                  </td>
                  <td className="px-4 py-3">
                    {isEditing ? (
                      <select
                        className="w-full rounded-lg border border-slate-200 px-2 py-1.5"
                        value={edit.active ? "active" : "disabled"}
                        disabled={isSelf}
                        onChange={(e) => setEdit({ ...edit, active: e.target.value === "active" })}
                      >
                        <option value="active">Active</option>
                        <option value="disabled">Disabled</option>
                      </select>
                    ) : user.active ? (
                      "Active"
                    ) : (
                      "Disabled"
                    )}
                  </td>
                  <td className="px-4 py-3">
                    {isEditing ? (
                      <div className="space-y-2">
                        <PasswordField
                          className=""
                          label="New password"
                          placeholder="New password (optional)"
                          value={edit.password}
                          onChange={(password) => setEdit({ ...edit, password })}
                          autoComplete="new-password"
                        />
                        <div className="flex gap-2">
                          <button disabled={saving} className="rounded-lg bg-ink px-3 py-1.5 text-white" onClick={() => saveEdit(user.id)}>
                            {saving ? "Saving..." : "Save"}
                          </button>
                          <button
                            className="rounded-lg bg-slate-100 px-3 py-1.5"
                            onClick={() => {
                              setEditingId(null);
                              setEdit(null);
                            }}
                          >
                            Cancel
                          </button>
                        </div>
                      </div>
                    ) : (
                      <button className="rounded-lg bg-slate-100 px-3 py-1.5" onClick={() => startEdit(user)}>
                        Edit
                      </button>
                    )}
                  </td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>
    </div>
  );
}
