import { useLocation } from "react-router-dom";
import { matchRouteDefinition } from "../../pages/route-metadata";
import { UserMenu } from "./UserMenu";

export function Topbar() {
  const location = useLocation();
  const route = matchRouteDefinition(location.pathname);

  return (
    <header className="flex flex-col gap-4 rounded-[1.75rem] border border-stone-900/8 bg-[#f7f1e8] px-5 py-4 sm:flex-row sm:items-center sm:justify-between">
      <div>
        <p className="text-xs font-semibold uppercase tracking-[0.28em] text-stone-500">
          Protected workspace
        </p>
        <h2 className="mt-1 text-2xl font-semibold tracking-tight">
          {route?.title ?? "Workspace"}
        </h2>
      </div>
      <UserMenu />
    </header>
  );
}
