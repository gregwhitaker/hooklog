import type { Replay } from "../../types/api";
import { formatDate } from "../../lib/format";

export function ReplayHistoryList({ replays }: { replays: Replay[] }) {
  if (replays.length === 0) {
    return <p className="text-sm text-slate-500">No replays have been run for this request.</p>;
  }
  return (
    <div className="space-y-3">
      {replays.map((replay) => (
        <article key={replay.id} className="rounded-md border border-line bg-white p-4">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <p className="break-all font-mono text-sm">{replay.targetUrl}</p>
              <p className="mt-1 text-xs text-slate-500">{formatDate(replay.replayedAt)}</p>
            </div>
            <span className={`badge ${replay.success ? "bg-emerald-50 text-emerald-700" : "bg-red-50 text-red-700"}`}>
              {replay.success ? replay.responseStatus ?? "OK" : "Failed"}
            </span>
          </div>
          <div className="mt-3 grid gap-2 text-sm md:grid-cols-2">
            <div>Duration: {replay.durationMs ?? "-"} ms</div>
            <div>Original headers: {replay.includedOriginalHeaders ? "included" : "not included"}</div>
          </div>
          {replay.errorMessage ? <p className="mt-3 text-sm text-danger">{replay.errorMessage}</p> : null}
          {replay.responseBodyText ? (
            <pre className="mt-3 max-h-56 overflow-auto rounded-md bg-slate-950 p-3 font-mono text-xs text-slate-50">
              {replay.responseBodyText}
              {replay.responseBodyTruncated ? "\n\n[truncated]" : ""}
            </pre>
          ) : null}
        </article>
      ))}
    </div>
  );
}
