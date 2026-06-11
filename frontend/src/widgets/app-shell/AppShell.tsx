import { Outlet } from "react-router-dom";
import { Sidebar } from "./Sidebar";
import { Topbar } from "./Topbar";

export function AppShell() {
  return (
    <main className="min-h-screen bg-[#f4efe8] text-stone-900">
      <div className="mx-auto grid min-h-screen max-w-7xl gap-6 px-4 py-4 lg:grid-cols-[17rem_minmax(0,1fr)] lg:px-6">
        <Sidebar />
        <section className="flex min-h-[70vh] flex-col gap-4 rounded-[2rem] border border-stone-900/8 bg-white/88 p-4 shadow-[0_20px_70px_-55px_rgba(15,23,42,0.6)] backdrop-blur sm:p-6">
          <Topbar />
          <Outlet />
        </section>
      </div>
    </main>
  );
}
