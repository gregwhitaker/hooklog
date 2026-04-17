# HookLog

HookLog is a dead-simple webhook debugger. It creates public-looking webhook paths, captures every HTTP request sent to them, shows raw request details in a small web UI, streams new requests live, and replays captured requests to another target URL.

The MVP has no accounts, teams, billing, CLI, forwarding tunnel, or provider-specific verification UI. It is meant to be quick to run locally and easy to deploy as one containerized web/API pair plus PostgreSQL.

## Architecture

```text
Browser UI (React + Vite)
        |
        | JSON REST + SSE
        v
HookLog API (Java 21 + Spring Boot)
        |
        | JPA + Flyway
        v
PostgreSQL (JSONB + bytea raw bodies)

External webhook provider -> /hook/{publicId}/** -> capture -> UI live update
Captured request -> replay API -> validated external target URL
```

## Local setup

Run everything with Docker Compose:

```sh
docker compose up --build
```

Then open:

- Web UI: http://localhost:3000
- API: http://localhost:8080
- Postgres: localhost:5432

If you previously ran an older Compose layout and the API cannot resolve `postgres`, reset the running containers and network:

```sh
docker compose down --remove-orphans
docker compose up --build
```

For split local development:

```sh
docker compose up postgres
./gradlew :hooklog-api:bootRun
cd hooklog-web
npm install
npm run dev
```

The included `./gradlew` script runs Gradle through the official Gradle Docker image so a local Gradle install is not required.

## Curl examples

Create endpoint:

```sh
curl -X POST http://localhost:8080/api/v1/endpoints \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Endpoint"}'
```

Send webhook:

```sh
curl -X POST http://localhost:8080/hook/hk_abc123xyz \
  -H "Content-Type: application/json" \
  -H "X-Test: hello" \
  -d '{"event":"payment.succeeded","id":"evt_123"}'
```

List captured requests:

```sh
curl "http://localhost:8080/api/v1/endpoints/hk_abc123xyz/requests?limit=50&method=POST&q=payment"
```

Replay a captured request:

```sh
curl -X POST http://localhost:8080/api/v1/requests/01JABCDEF123456789ABCDEFG/replays \
  -H "Content-Type: application/json" \
  -d '{"targetUrl":"https://example.com/test","includeOriginalHeaders":true}'
```

## Configuration

| Variable | Default |
| --- | --- |
| `SERVER_PORT` | `8080` |
| `APP_BASE_URL` | `http://localhost:8080` |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/hooklog` |
| `SPRING_DATASOURCE_USERNAME` | `hooklog` |
| `SPRING_DATASOURCE_PASSWORD` | `hooklog` |
| `hooklog_RETENTION_DAYS` | `7` |
| `hooklog_MAX_BODY_BYTES` | `1048576` |
| `hooklog_REPLAY_TIMEOUT_MS` | `10000` |
| `hooklog_ALLOW_PRIVATE_REPLAY_TARGETS` | `false` |

## Replay limitations and security caveats

Replay preserves the captured method and raw body. When original headers are included, HookLog filters hop-by-hop headers such as `host`, `content-length`, `connection`, `transfer-encoding`, and related proxy/upgrade headers. It adds `x-hooklog-replayed: true` and `x-hooklog-original-request-id`.

Replay is an SSRF-sensitive feature. By default HookLog blocks localhost, loopback, private network ranges, link-local addresses, and unresolved or non-HTTP(S) targets. For local development only, set `hooklog_ALLOW_PRIVATE_REPLAY_TARGETS=true` if you need to replay to a private mock server.

Webhook URLs are public and untrusted. HookLog does not execute request bodies, does not support file uploads, limits request body size, escapes UI-rendered content through React, and returns 404 for deleted endpoints.

## Future roadmap

- Auth and saved workspaces
- Per-endpoint access tokens
- Request forwarding to local machine
- Provider presets for Stripe, GitHub, Shopify, and others
- Signature verification helpers
- Request diffing
- Bulk export
- Custom responses per endpoint
- Billing and paid plans
- Public share links for request captures
