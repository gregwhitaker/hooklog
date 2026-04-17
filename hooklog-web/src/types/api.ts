export type Endpoint = {
  id: string;
  publicId: string;
  name: string | null;
  webhookUrl: string;
  createdAt: string;
  deletedAt: string | null;
  requestCount: number;
  lastRequestAt: string | null;
};

export type RequestSummary = {
  id: string;
  requestUid: string;
  receivedAt: string;
  method: string;
  path: string;
  contentType: string | null;
  bodySizeBytes: number;
  userAgent: string | null;
  summary: Record<string, unknown>;
};

export type RequestListResponse = {
  items: RequestSummary[];
  nextCursor: string | null;
};

export type Replay = {
  id: string;
  replayedAt: string;
  targetUrl: string;
  includedOriginalHeaders: boolean;
  requestHeaders: Record<string, string[]> | null;
  responseStatus: number | null;
  responseHeaders: Record<string, string[]> | null;
  responseBodyText: string | null;
  responseBodyTruncated: boolean;
  durationMs: number | null;
  success: boolean;
  errorMessage: string | null;
};

export type CapturedRequest = {
  id: string;
  requestUid: string;
  receivedAt: string;
  method: string;
  scheme: string | null;
  host: string | null;
  path: string;
  queryString: string | null;
  queryParams: Record<string, string[]>;
  headers: Record<string, string[]>;
  contentType: string | null;
  bodySizeBytes: number;
  bodyText: string | null;
  bodyPreviewType: "json" | "form" | "text" | "empty";
  remoteIp: string | null;
  userAgent: string | null;
  replays: Replay[];
};
