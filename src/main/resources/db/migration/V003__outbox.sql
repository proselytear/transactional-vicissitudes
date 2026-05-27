create table outbox_messages (
    id uuid primary key,
    aggregate_type varchar(128) not null,
    aggregate_id uuid not null,
    event_type varchar(128) not null,
    payload text not null,
    status varchar(32) not null,
    created_at timestamptz not null,
    published_at timestamptz,
    attempts integer not null
);

create index idx_outbox_status_created_at on outbox_messages(status, created_at);
