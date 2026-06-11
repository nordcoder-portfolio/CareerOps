import { useNavigate } from "react-router-dom";
import { useAuth } from "../features/auth/auth-provider";
import { LoginForm } from "../features/auth/components/LoginForm";
import { Card } from "../shared/ui/card";

export function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth();

  return (
    <Card className="w-full border-stone-900/8 bg-white/92 p-8 shadow-[0_24px_70px_-45px_rgba(15,23,42,0.45)]">
      <p className="text-xs font-semibold uppercase tracking-[0.28em] text-stone-500">
        Sign in
      </p>
      <h2 className="mt-4 text-3xl font-semibold tracking-tight">
        Welcome back.
      </h2>
      <p className="mt-3 text-base leading-7 text-stone-600">
        Use your CareerOps account to open the private workspace.
      </p>
      <div className="mt-8">
        <LoginForm
          onSubmit={async (values) => {
            await login(values);
            navigate("/dashboard", { replace: true });
          }}
        />
      </div>
    </Card>
  );
}
