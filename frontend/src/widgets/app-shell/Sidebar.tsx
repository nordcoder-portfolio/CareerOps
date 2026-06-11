import { NavLink } from "react-router-dom";
import { routeGroups } from "../../pages/route-metadata";
import { cn } from "../../shared/lib/cn";

export function Sidebar() {
  return (
    <aside className="rounded-[2rem] bg-[#102126] p-5 text-stone-100 shadow-[0_24px_80px_-52px_rgba(16,33,38,0.9)]">
      <div className="border-b border-white/10 pb-5">
        <p className="text-xs font-semibold uppercase tracking-[0.34em] text-amber-200/80">
          CareerOps
        </p>
        <p className="mt-3 text-sm leading-6 text-stone-300">
          Authenticated workspace for your search pipeline.
        </p>
      </div>
      <nav className="mt-5 flex flex-col gap-2">
        {routeGroups.sidebar.map((route) => (
          <NavLink
            key={route.path}
            className={({ isActive }) =>
              cn(
                "rounded-2xl px-4 py-3 text-sm font-medium transition",
                isActive
                  ? "bg-amber-200 text-stone-950"
                  : "text-stone-300 hover:bg-white/8 hover:text-white",
              )
            }
            to={route.path}
          >
            {route.label}
          </NavLink>
        ))}
      </nav>
    </aside>
  );
}
