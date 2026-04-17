import { useEffect, useState } from "react";
import { useQueryClient } from "@tanstack/react-query";
import { API_BASE } from "../lib/api";

export function useEndpointEvents(publicId: string) {
  const queryClient = useQueryClient();
  const [state, setState] = useState<"connecting" | "live" | "closed">("connecting");

  useEffect(() => {
    const source = new EventSource(`${API_BASE}/api/v1/endpoints/${encodeURIComponent(publicId)}/events`);
    source.onopen = () => setState("live");
    source.onerror = () => setState("closed");
    source.addEventListener("request.created", () => {
      void queryClient.invalidateQueries({ queryKey: ["requests", publicId] });
      void queryClient.invalidateQueries({ queryKey: ["endpoint", publicId] });
    });
    return () => {
      source.close();
      setState("closed");
    };
  }, [publicId, queryClient]);

  return state;
}
