import type { ReactNode } from "react";

export function EmptyState({ title, children }: { title: string; children?: ReactNode }) {
  return (
    <div className="card flex min-h-48 flex-col items-center justify-center p-8 text-center">
      <h2 className="text-base font-semibold">{title}</h2>
      {children ? <div className="mt-2 max-w-md text-sm leading-6 text-slate-600">{children}</div> : null}
    </div>
  );
}
