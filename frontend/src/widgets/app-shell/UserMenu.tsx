import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../../features/auth/auth-provider";
import { Button } from "../../shared/ui/button";

export function UserMenu() {
  const navigate = useNavigate();
  const { currentUser, logout } = useAuth();
  const [isOpen, setIsOpen] = useState(false);

  async function handleLogout() {
    await logout();
    navigate("/login", { replace: true });
  }

  if (currentUser === null) {
    return null;
  }

  return (
    <div className="relative">
      <button
        className="flex items-center gap-3 rounded-full border border-stone-900/8 bg-white px-4 py-2 text-left transition hover:border-stone-300"
        onClick={() => {
          setIsOpen((value) => !value);
        }}
        type="button"
      >
        <span className="flex h-10 w-10 items-center justify-center rounded-full bg-[#13252b] text-sm font-semibold text-stone-100">
          {currentUser.displayName.charAt(0).toUpperCase()}
        </span>
        <span className="hidden min-w-0 sm:block">
          <span className="block truncate text-sm font-semibold text-stone-900">
            {currentUser.displayName}
          </span>
          <span className="block truncate text-xs text-stone-500">
            {currentUser.email}
          </span>
        </span>
      </button>

      {isOpen ? (
        <div className="absolute right-0 z-20 mt-3 w-72 rounded-[1.5rem] border border-stone-900/8 bg-white p-4 shadow-[0_20px_70px_-45px_rgba(15,23,42,0.55)]">
          <p className="text-xs font-semibold uppercase tracking-[0.24em] text-stone-500">
            Current user
          </p>
          <p className="mt-3 text-base font-semibold text-stone-900">
            {currentUser.displayName}
          </p>
          <p className="mt-1 text-sm text-stone-500">{currentUser.email}</p>
          <div className="mt-5 flex flex-col gap-2">
            <Link
              className="rounded-2xl px-4 py-3 text-sm font-medium text-stone-700 transition hover:bg-stone-100"
              onClick={() => {
                setIsOpen(false);
              }}
              to="/settings"
            >
              Open settings
            </Link>
            <Button className="w-full justify-center" onClick={handleLogout} variant="ghost">
              Sign out
            </Button>
          </div>
        </div>
      ) : null}
    </div>
  );
}
