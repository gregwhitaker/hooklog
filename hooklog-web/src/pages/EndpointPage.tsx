import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { RefreshCw } from "lucide-react";
import { useEffect, useState } from "react";
import { EmptyState } from "../components/common/EmptyState";
import { Layout } from "../components/common/Layout";
import { EndpointHeaderCard } from "../components/endpoint/EndpointHeaderCard";
import { RequestDetailTabs } from "../components/request/RequestDetailTabs";
import { RequestList } from "../components/request/RequestList";
import { useEndpointEvents } from "../hooks/useEndpointEvents";
import { api } from "../lib/api";
import type { RequestSummary } from "../types/api";

export function EndpointPage({ publicId }: { publicId: string }) {
  const [method, setMethod] = useState("");
  const [q, setQ] = useState("");
  const [selected, setSelected] = useState<RequestSummary | null>(null);
  const [deleteError, setDeleteError] = useState<string | null>(null);
  const liveState = useEndpointEvents(publicId);
  const queryClient = useQueryClient();
  const endpoint = useQuery({ queryKey: ["endpoint", publicId], queryFn: () => api.endpoints.get(publicId) });
  const requests = useQuery({ queryKey: ["requests", publicId, method, q], queryFn: () => api.requests.list(publicId, { method, q }) });
  const detail = useQuery({
    queryKey: ["request", selected?.id],
    queryFn: () => api.requests.get(selected!.id),
    enabled: Boolean(selected?.id)
  });
  const remove = useMutation({
    mutationFn: () => api.endpoints.delete(publicId),
    onMutate: () => setDeleteError(null),
    onError: (error) => setDeleteError(error instanceof Error ? error.message : "Could not delete endpoint"),
    onSuccess: () => window.location.assign("/")
  });

  useEffect(() => {
    if (!selected && requests.data?.items[0]) {
      setSelected(requests.data.items[0]);
    }
  }, [requests.data, selected]);

  if (endpoint.error) {
    return <Layout><EmptyState title="Endpoint not found">This endpoint may have been deleted or the public id is incorrect.</EmptyState></Layout>;
  }

  return (
    <Layout
      action={
        <span className={`badge ${liveState === "live" ? "bg-emerald-50 text-emerald-700" : "bg-amber-50 text-amber-700"}`}>
          {liveState === "live" ? "Live" : "Connecting"}
        </span>
      }
    >
      <div className="space-y-5">
        {endpoint.data ? <EndpointHeaderCard endpoint={endpoint.data} onDelete={() => remove.mutate()} isDeleting={remove.isPending} /> : null}
        {deleteError ? <p className="text-sm text-danger">{deleteError}</p> : null}

        <div className="sticky top-[65px] z-10 card p-3">
          <div className="grid gap-2 md:grid-cols-[180px_1fr_auto]">
            <select className="input" value={method} onChange={(event) => setMethod(event.target.value)}>
              <option value="">All methods</option>
              <option>GET</option>
              <option>POST</option>
              <option>PUT</option>
              <option>PATCH</option>
              <option>DELETE</option>
            </select>
            <input className="input" placeholder="Search path, headers, or body" value={q} onChange={(event) => setQ(event.target.value)} />
            <button
              className="btn btn-secondary"
              onClick={() => {
                void queryClient.invalidateQueries({ queryKey: ["requests", publicId] });
                void endpoint.refetch();
              }}
            >
              <RefreshCw size={16} />
              Refresh
            </button>
          </div>
        </div>

        {requests.data?.items.length ? (
          <div className="grid gap-5 lg:grid-cols-[390px_1fr]">
            <RequestList requests={requests.data.items} selectedId={selected?.id} onSelect={setSelected} />
            {detail.data ? <RequestDetailTabs request={detail.data} /> : <EmptyState title="Select a request" />}
          </div>
        ) : (
          <EmptyState title={q || method ? "No matching requests" : "No requests yet"}>
            Send a request to the endpoint URL above. New captures appear here automatically while the live stream is connected.
          </EmptyState>
        )}
      </div>
    </Layout>
  );
}
