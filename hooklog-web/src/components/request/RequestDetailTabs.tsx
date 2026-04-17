import { useState } from "react";
import type { CapturedRequest } from "../../types/api";
import { formatBytes, formatDate, prettyJson } from "../../lib/format";
import { ReplayForm } from "../replay/ReplayForm";
import { ReplayHistoryList } from "../replay/ReplayHistoryList";

const tabs = ["Overview", "Headers", "Query", "Body", "Replays"] as const;

export function RequestDetailTabs({ request }: { request: CapturedRequest }) {
  const [tab, setTab] = useState<(typeof tabs)[number]>("Overview");
  return (
    <section className="card overflow-hidden">
      <div className="border-b border-line p-4">
        <div className="flex flex-wrap items-center gap-2">
          <span className="badge bg-ink text-white">{request.method}</span>
          <code className="font-mono text-sm">{request.path}</code>
        </div>
        <p className="mt-2 font-mono text-xs text-slate-500">{request.requestUid}</p>
      </div>
      <div className="flex overflow-x-auto border-b border-line bg-white">
        {tabs.map((item) => (
          <button
            key={item}
            className={`px-4 py-3 text-sm font-medium ${tab === item ? "border-b-2 border-accent text-accent" : "text-slate-500"}`}
            onClick={() => setTab(item)}
          >
            {item}
          </button>
        ))}
      </div>
      <div className="p-4">
        {tab === "Overview" && <Overview request={request} />}
        {tab === "Headers" && <JsonBlock value={request.headers} />}
        {tab === "Query" && <JsonBlock value={request.queryParams} />}
        {tab === "Body" && <Body request={request} />}
        {tab === "Replays" && (
          <div className="space-y-4">
            <ReplayForm requestId={request.id} />
            <ReplayHistoryList replays={request.replays} />
          </div>
        )}
      </div>
    </section>
  );
}

function Overview({ request }: { request: CapturedRequest }) {
  const rows = [
    ["Received", formatDate(request.receivedAt)],
    ["Content type", request.contentType || "None"],
    ["Body size", formatBytes(request.bodySizeBytes)],
    ["Host", request.host || "Unknown"],
    ["Remote IP", request.remoteIp || "Unknown"],
    ["User agent", request.userAgent || "Unknown"]
  ];
  return (
    <dl className="grid gap-3 md:grid-cols-2">
      {rows.map(([label, value]) => (
        <div key={label} className="rounded-md border border-line bg-paper p-3">
          <dt className="text-xs font-medium uppercase text-slate-500">{label}</dt>
          <dd className="mt-1 break-words text-sm">{value}</dd>
        </div>
      ))}
    </dl>
  );
}

function Body({ request }: { request: CapturedRequest }) {
  if (!request.bodyText) {
    return <p className="text-sm text-slate-500">No body was captured for this request.</p>;
  }
  const value = request.bodyPreviewType === "json" ? prettyJson(request.bodyText) : request.bodyText;
  return <pre className="max-h-[560px] overflow-auto rounded-md bg-slate-950 p-4 font-mono text-sm text-slate-50">{value}</pre>;
}

function JsonBlock({ value }: { value: unknown }) {
  return <pre className="max-h-[560px] overflow-auto rounded-md bg-slate-950 p-4 font-mono text-sm text-slate-50">{JSON.stringify(value, null, 2)}</pre>;
}
