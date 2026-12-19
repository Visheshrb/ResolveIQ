import { NavLink, Outlet, useNavigate } from "react-router-dom";
import { useAuth } from "../context/AuthContext";

const links = [
  { to: "/app", label: "Dashboard", roles: ["ADMIN", "AGENT", "EMPLOYEE"] },
  { to: "/app/tickets", label: "Tickets", roles: ["ADMIN", "AGENT", "EMPLOYEE"] },
  { to: "/app/tickets/new", label: "Create ticket", roles: ["ADMIN", "AGENT", "EMPLOYEE"] },
  { to: "/app/knowledge", label: "Knowledge", roles: ["ADMIN", "AGENT", "EMPLOYEE"] },
  { to: "/app/users", label: "Team", roles: ["ADMIN"] },
];

export function AppLayout() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  return (
    <div className="min-h-screen md:grid md:grid-cols-[240px_1fr]">
      <aside className="bg-ink text-white md:min-h-screen">
        <div className="flex items-center gap-3 px-6 py-6">
          <div className="grid h-10 w-10 place-items-center rounded-xl bg-brand font-bold text-ink">IQ</div>
          <div>
            <div className="text-lg font-semibold">ResolveIQ</div>
            <div className="text-xs text-slate-400">{user?.organizationName}</div>
          </div>
        </div>
        <nav className="flex flex-wrap gap-1 px-3 md:block md:space-y-1">
          {links
            .filter((link) => user && link.roles.includes(user.role))
            .map((link) => (
              <NavLink
                key={link.to}
                to={link.to}
                end={link.to === "/app"}
                className={({ isActive }) =>
                  `block rounded-xl px-4 py-2.5 text-sm ${isActive ? "bg-white/10 text-white" : "text-slate-300 hover:bg-white/5"}`
                }
              >
                {link.label}
              </NavLink>
            ))}
        </nav>
        <div className="mt-8 px-6 text-sm text-slate-400">
          <div className="font-medium text-white">{user?.fullName}</div>
          <div>{user?.role}</div>
          <button
            className="mt-4 text-brand"
            onClick={() => {
              logout();
              navigate("/login");
            }}
          >
            Sign out
          </button>
        </div>
      </aside>
      <main className="p-6 lg:p-8">
        <Outlet />
      </main>
    </div>
  );
}
