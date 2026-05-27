create index idx_orders_customer_id on orders(customer_id);
create index idx_orders_status_created_at on orders(status, created_at);
create index idx_audit_events_aggregate on audit_events(aggregate_type, aggregate_id);
create index idx_payment_attempts_order_id on payment_attempts(order_id);
create index idx_customer_profiles_customer_id on customer_profiles(customer_id);
