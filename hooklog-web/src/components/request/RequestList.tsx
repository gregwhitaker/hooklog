import type { RequestSummary } from "../../types/api";
import { formatBytes, timeAgo } from "../../lib/format";

const methodColors: Record<string, string> = {
  GET: "bg-blue-50 text-blue-700",
  POST: "bg-emerald-50 text-emerald-700",
  PUT: "bg-amber-50 text-amber-700",
  PATCH: "bg-purple-50 text-purple-700",
  DELETE: "bg-red-50 text-red-700"
};

export function RequestList({
  requests,
  selectedId,
  onSelect
}: {
  requests: RequestSummary[];
  selectedId?: string;
  onSelect: (request: RequestSummary) => void;
}) {
  return (
    <div className="card overflow-hidden">
      <div className="border-b border-line px-4 py-3 text-sm font-semibold">Requests</div>
      <div className="max-h-[680px] overflow-auto">
        {requests.map((request) => (
          <button
            key={request.id}
            onClick={() => onSelect(request)}
            className={`block w-full border-b border-line px-4 py-3 text-left transition hover:bg-paper ${selectedId === request.id ? "bg-teal-50" : "bg-white"}`}
          >
            <div className="flex items-center justify-between gap-3">
              <span className={`badge ${methodColors[request.method] ?? "bg-slate-100 text-slate-700"}`}>{request.method}</span>
              <span className="text-xs text-slate-500">{timeAgo(request.receivedAt)}</span>
            </div>
            <div className="mt-2 truncate font-mono text-sm">{request.path}</div>
            <div className="mt-2 flex items-center justify-between gap-2 text-xs text-slate-500">
              <span className="truncate">{request.contentType || "No content type"}</span>
              <span>{formatBytes(request.bodySizeBytes)}</span>
            </div>
          </button>
        ))}
      </div>
    </div>
  );
}
