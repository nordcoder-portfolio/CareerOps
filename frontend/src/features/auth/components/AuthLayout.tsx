import type { PropsWithChildren } from "react";

export function AuthLayout({ children }: PropsWithChildren) {
  return (
    <main className="min-h-screen bg-[radial-gradient(circle_at_top,_rgba(247,222,208,0.95),_rgba(245,239,230,0.96)_38%,_#d5e2e0_100%)] px-6 py-10 text-stone-900">
      <div className="mx-auto flex min-h-[calc(100vh-5rem)] max-w-6xl items-center justify-center">
        <div className="grid w-full gap-8 lg:grid-cols-[minmax(0,1fr)_28rem]">
          <section className="rounded-[2.5rem] border border-stone-900/10 bg-[#13252b] p-8 text-stone-100 shadow-[0_28px_90px_-45px_rgba(19,37,43,0.85)] sm:p-12">
            <p className="text-xs font-semibold uppercase tracking-[0.34em] text-amber-200/80">
              CareerOps
            </p>
            <h1 className="mt-6 max-w-xl text-4xl font-semibold tracking-tight sm:text-5xl">
              Track every role, company, and next step from one focused workspace.
            </h1>
            <p className="mt-6 max-w-xl text-base leading-8 text-stone-300">
              The real auth flow now talks to the backend API, persists tokens,
              restores the current session, and drops the user into the protected shell.
            </p>
          </section>
          <div className="flex items-center">{children}</div>
        </div>
      </div>
    </main>
  );
}
