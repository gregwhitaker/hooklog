import { Activity, Plus } from "lucide-react";
import type { ReactNode } from "react";

export function Layout({ children, action }: { children: ReactNode; action?: ReactNode }) {
  return (
    <div className="min-h-screen bg-paper">
      <aside className="fixed inset-y-0 left-0 hidden w-64 border-r border-line bg-white px-5 py-6 lg:block">
        <a href="/" className="flex items-center gap-3 text-lg font-semibold">
          <span className="flex h-9 w-9 items-center justify-center rounded-md bg-ink text-white">
            <Activity size={19} />
          </span>
          HookLog
        </a>
        <p className="mt-4 text-sm leading-6 text-slate-600">Dead-simple webhook capture, inspection, and replay.</p>
        <a className="btn btn-secondary mt-6 w-full" href="/">
          <Plus size={16} />
          Create endpoint
        </a>
      </aside>
      <main className="lg:pl-64">
        <header className="sticky top-0 z-20 border-b border-line bg-white/95 px-4 py-3 backdrop-blur md:px-8">
          <div className="mx-auto flex max-w-7xl items-center justify-between gap-4">
            <a href="/" className="flex items-center gap-2 font-semibold lg:hidden">
              <Activity size={18} />
              HookLog
            </a>
            <div className="hidden text-sm text-slate-500 lg:block">Webhook debugger</div>
            {action}
          </div>
        </header>
        <div className="mx-auto max-w-7xl px-4 py-6 md:px-8">{children}</div>
      </main>
    </div>
  );
}
