import { RotateCw } from "lucide-react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { useState } from "react";
import { api } from "../../lib/api";

export function ReplayForm({ requestId }: { requestId: string }) {
  const [targetUrl, setTargetUrl] = useState("");
  const [includeOriginalHeaders, setIncludeOriginalHeaders] = useState(true);
  const queryClient = useQueryClient();
  const mutation = useMutation({
    mutationFn: () => api.requests.replay(requestId, targetUrl, includeOriginalHeaders),
    onSuccess: async () => {
      await queryClient.invalidateQueries({ queryKey: ["request", requestId] });
    }
  });

  return (
    <form
      className="rounded-md border border-line bg-paper p-4"
      onSubmit={(event) => {
        event.preventDefault();
        mutation.mutate();
      }}
    >
      <label className="text-sm font-medium" htmlFor="target-url">Target URL</label>
      <div className="mt-2 flex flex-col gap-2 md:flex-row">
        <input
          id="target-url"
          className="input"
          type="url"
          placeholder="https://example.com/webhook-test"
          value={targetUrl}
          onChange={(event) => setTargetUrl(event.target.value)}
          required
        />
        <button className="btn btn-primary whitespace-nowrap" disabled={mutation.isPending}>
          <RotateCw size={16} />
          Replay
        </button>
      </div>
      <label className="mt-3 flex items-center gap-2 text-sm text-slate-700">
        <input
          type="checkbox"
          checked={includeOriginalHeaders}
          onChange={(event) => setIncludeOriginalHeaders(event.target.checked)}
        />
        Include original headers
      </label>
      {mutation.error ? <p className="mt-3 text-sm text-danger">{mutation.error.message}</p> : null}
    </form>
  );
}
