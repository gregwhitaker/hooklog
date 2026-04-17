import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Plus, Trash2 } from "lucide-react";
import { useState } from "react";
import { EmptyState } from "../components/common/EmptyState";
import { Layout } from "../components/common/Layout";
import { api } from "../lib/api";
import { formatDate, timeAgo } from "../lib/format";
import type { Endpoint } from "../types/api";

export function HomePage() {
  const [name, setName] = useState("");
  const [deleteError, setDeleteError] = useState<string | null>(null);
  const queryClient = useQueryClient();
  const endpoints = useQuery({ queryKey: ["endpoints"], queryFn: api.endpoints.list });
  const create = useMutation({
    mutationFn: () => api.endpoints.create(name),
    onSuccess: (endpoint) => {
      window.history.pushState(null, "", `/endpoints/${endpoint.publicId}`);
      window.dispatchEvent(new PopStateEvent("popstate"));
      window.location.assign(`/endpoints/${endpoint.publicId}`);
    }
  });
  const remove = useMutation({
    mutationFn: (publicId: string) => api.endpoints.delete(publicId),
    onMutate: async (publicId) => {
      setDeleteError(null);
      await queryClient.cancelQueries({ queryKey: ["endpoints"] });
      const previousEndpoints = queryClient.getQueryData<Endpoint[]>(["endpoints"]);
      queryClient.setQueryData<Endpoint[]>(["endpoints"], (current) =>
        current?.filter((endpoint) => endpoint.publicId !== publicId) ?? []
      );
      return { previousEndpoints };
    },
    onError: (error, _publicId, context) => {
      if (context?.previousEndpoints) {
        queryClient.setQueryData(["endpoints"], context.previousEndpoints);
      }
      setDeleteError(error instanceof Error ? error.message : "Could not delete endpoint");
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["endpoints"] });
    }
  });
  const clearEndpoints = useMutation({
    mutationFn: async () => {
      await Promise.all((endpoints.data ?? []).map((endpoint) => api.endpoints.delete(endpoint.publicId)));
    },
    onMutate: async () => {
      setDeleteError(null);
      await queryClient.cancelQueries({ queryKey: ["endpoints"] });
      const previousEndpoints = queryClient.getQueryData<Endpoint[]>(["endpoints"]);
      queryClient.setQueryData<Endpoint[]>(["endpoints"], []);
      return { previousEndpoints };
    },
    onError: (error, _variables, context) => {
      if (context?.previousEndpoints) {
        queryClient.setQueryData(["endpoints"], context.previousEndpoints);
      }
      setDeleteError(error instanceof Error ? error.message : "Could not clear endpoints");
    },
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["endpoints"] });
    }
  });
  const visibleEndpoints = endpoints.data ?? [];
  const hasEndpoints = visibleEndpoints.length > 0;

  return (
    <Layout
      action={
        <button className="btn btn-primary" onClick={() => create.mutate()} disabled={create.isPending}>
          <Plus size={16} />
          Create Endpoint
        </button>
      }
    >
      <section className="grid gap-6 lg:grid-cols-[1.1fr_0.9fr]">
        <div className="py-6">
          <h1 className="max-w-3xl text-4xl font-semibold tracking-normal md:text-5xl">Create a webhook endpoint in one click.</h1>
          <p className="mt-4 max-w-2xl text-lg leading-8 text-slate-600">
            HookLog captures raw webhook requests, shows headers and payloads clearly, streams new traffic live, and replays captured requests when you need another pass.
          </p>
          <form
            className="mt-8 card max-w-xl p-4"
            onSubmit={(event) => {
              event.preventDefault();
              create.mutate();
            }}
          >
            <label className="text-sm font-medium" htmlFor="endpoint-name">Endpoint name</label>
            <div className="mt-2 flex flex-col gap-2 sm:flex-row">
              <input
                id="endpoint-name"
                className="input"
                placeholder="Stripe test"
                value={name}
                onChange={(event) => setName(event.target.value)}
              />
              <button className="btn btn-primary whitespace-nowrap" disabled={create.isPending}>
                <Plus size={16} />
                Create Endpoint
              </button>
            </div>
            {create.error ? <p className="mt-3 text-sm text-danger">{create.error.message}</p> : null}
          </form>
        </div>
        <aside className="card self-start p-5">
          <h2 className="font-semibold">How it works</h2>
          <ol className="mt-4 space-y-4 text-sm leading-6 text-slate-700">
            <li>1. Create an endpoint and copy the generated URL.</li>
            <li>2. Paste it into Stripe, GitHub, Shopify, Twilio, or curl.</li>
            <li>3. Inspect headers, query params, body, and replay history live.</li>
          </ol>
        </aside>
      </section>

      <section className="mt-8">
        <div className="mb-3 flex items-center justify-between">
          <h2 className="text-lg font-semibold">Recent endpoints</h2>
          <div className="flex items-center gap-2">
            {hasEndpoints ? (
              <button
                className="btn btn-secondary text-danger"
                onClick={() => {
                  if (window.confirm("Delete all visible endpoints?")) {
                    clearEndpoints.mutate();
                  }
                }}
                disabled={clearEndpoints.isPending || remove.isPending}
              >
                <Trash2 size={16} />
                Clear all
              </button>
            ) : null}
            <button className="btn btn-secondary" onClick={() => endpoints.refetch()}>Refresh</button>
          </div>
        </div>
        {deleteError ? <p className="mb-3 text-sm text-danger">{deleteError}</p> : null}
        {hasEndpoints ? (
          <div className="grid gap-3">
            {visibleEndpoints.map((endpoint) => (
              <article key={endpoint.id} className="card p-4 transition hover:border-accent">
                <div className="flex flex-col gap-3 md:flex-row md:items-center md:justify-between">
                  <a href={`/endpoints/${endpoint.publicId}`} className="min-w-0 flex-1">
                    <p className="font-semibold">{endpoint.name || "Untitled endpoint"}</p>
                    <p className="mt-1 font-mono text-xs text-slate-500">{endpoint.webhookUrl}</p>
                  </a>
                  <div className="flex flex-col gap-3 md:flex-row md:items-center">
                    <div className="text-sm text-slate-600 md:text-right">
                      <p>{endpoint.requestCount} requests</p>
                      <p>Last: {timeAgo(endpoint.lastRequestAt)}</p>
                      <p>Created: {formatDate(endpoint.createdAt)}</p>
                    </div>
                    <button
                      className="btn btn-secondary text-danger md:h-10 md:w-10 md:px-0"
                      title="Delete endpoint"
                      onClick={() => remove.mutate(endpoint.publicId)}
                      disabled={remove.isPending || clearEndpoints.isPending}
                    >
                      <Trash2 size={16} />
                    </button>
                  </div>
                </div>
              </article>
            ))}
          </div>
        ) : (
          <EmptyState title="No endpoints yet">Create your first endpoint and HookLog will be ready to capture traffic immediately.</EmptyState>
        )}
      </section>
    </Layout>
  );
}
