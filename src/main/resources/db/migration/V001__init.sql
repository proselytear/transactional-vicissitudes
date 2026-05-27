create table customers (
    id uuid primary key,
    name varchar(255) not null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table customer_profiles (
    id uuid primary key,
    customer_id uuid not null unique references customers(id) on delete cascade,
    phone varchar(64) not null,
    loyalty_level varchar(64) not null,
    last_viewed_at timestamptz
);

create table orders (
    id uuid primary key,
    order_number varchar(64) not null unique,
    customer_id uuid not null references customers(id),
    status varchar(32) not null,
    amount numeric(19, 2) not null,
    payment_external_id varchar(255),
    version bigint not null,
    created_at timestamptz not null,
    updated_at timestamptz not null
);

create table payment_attempts (
    id uuid primary key,
    order_id uuid not null references orders(id) on delete cascade,
    external_payment_id varchar(255),
    status varchar(64) not null,
    request_payload text not null,
    response_payload text,
    created_at timestamptz not null
);

create table audit_events (
    id uuid primary key,
    aggregate_type varchar(128) not null,
    aggregate_id uuid not null,
    event_type varchar(128) not null,
    payload text not null,
    created_at timestamptz not null
);
