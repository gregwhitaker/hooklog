import { Trash2 } from "lucide-react";
import type { Endpoint } from "../../types/api";
import { CopyButton } from "../common/CopyButton";
import { formatDate } from "../../lib/format";

export function EndpointHeaderCard({
  endpoint,
  onDelete,
  isDeleting = false
}: {
  endpoint: Endpoint;
  onDelete: () => void;
  isDeleting?: boolean;
}) {
  return (
    <section className="card p-5">
      <div className="flex flex-col gap-5 md:flex-row md:items-start md:justify-between">
        <div className="min-w-0">
          <p className="text-sm font-medium text-slate-500">{endpoint.publicId}</p>
          <h1 className="mt-1 text-2xl font-semibold">{endpoint.name || "Untitled endpoint"}</h1>
          <div className="mt-4 flex min-w-0 items-center gap-2 rounded-md border border-line bg-paper p-2">
            <code className="min-w-0 flex-1 truncate font-mono text-sm">{endpoint.webhookUrl}</code>
            <CopyButton value={endpoint.webhookUrl} />
          </div>
        </div>
        <div className="grid grid-cols-2 gap-3 text-sm md:min-w-80">
          <div className="rounded-md border border-line bg-white p-3">
            <p className="text-slate-500">Requests</p>
            <p className="mt-1 text-xl font-semibold">{endpoint.requestCount}</p>
          </div>
          <div className="rounded-md border border-line bg-white p-3">
            <p className="text-slate-500">Created</p>
            <p className="mt-1 text-sm font-medium">{formatDate(endpoint.createdAt)}</p>
          </div>
          <div className="col-span-2 rounded-md border border-line bg-white p-3">
            <p className="text-slate-500">Last request</p>
            <p className="mt-1 text-sm font-medium">{formatDate(endpoint.lastRequestAt)}</p>
          </div>
          <button className="btn btn-secondary col-span-2 text-danger" onClick={onDelete} disabled={isDeleting}>
            <Trash2 size={16} />
            {isDeleting ? "Deleting..." : "Delete endpoint"}
          </button>
        </div>
      </div>
    </section>
  );
}
