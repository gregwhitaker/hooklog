create table endpoint (
    id varchar(26) primary key,
    public_id varchar(64) not null unique,
    name varchar(255),
    created_at timestamptz not null,
    deleted_at timestamptz,
    last_request_at timestamptz,
    request_count bigint not null default 0
);

create index idx_endpoint_public_id on endpoint(public_id);

create table captured_request (
    id varchar(26) primary key,
    endpoint_id varchar(26) not null references endpoint(id) on delete cascade,
    request_uid varchar(64) not null unique,
    received_at timestamptz not null,
    method varchar(16) not null,
    scheme varchar(16),
    host varchar(255),
    path text not null,
    query_string text,
    headers_json jsonb not null,
    query_params_json jsonb not null,
    content_type varchar(255),
    body_text text,
    body_bytes bytea,
    body_size_bytes integer not null default 0,
    remote_ip varchar(128),
    user_agent text,
    capture_error text
);

create index idx_captured_request_endpoint_received_at
    on captured_request(endpoint_id, received_at desc);

create table replay_attempt (
    id varchar(26) primary key,
    captured_request_id varchar(26) not null references captured_request(id) on delete cascade,
    replayed_at timestamptz not null,
    target_url text not null,
    included_original_headers boolean not null,
    request_headers_json jsonb not null,
    response_status integer,
    response_headers_json jsonb,
    response_body_text text,
    response_body_truncated boolean not null default false,
    duration_ms integer,
    success boolean not null,
    error_message text
);

create index idx_replay_attempt_request_replayed_at
    on replay_attempt(captured_request_id, replayed_at desc);
