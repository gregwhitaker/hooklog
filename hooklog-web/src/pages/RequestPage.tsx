import { useQuery } from "@tanstack/react-query";
import { EmptyState } from "../components/common/EmptyState";
import { Layout } from "../components/common/Layout";
import { RequestDetailTabs } from "../components/request/RequestDetailTabs";
import { api } from "../lib/api";

export function RequestPage({ requestId }: { requestId: string }) {
  const request = useQuery({ queryKey: ["request", requestId], queryFn: () => api.requests.get(requestId) });

  return (
    <Layout>
      {request.error ? <EmptyState title="Request not found" /> : null}
      {request.data ? <RequestDetailTabs request={request.data} /> : null}
    </Layout>
  );
}
