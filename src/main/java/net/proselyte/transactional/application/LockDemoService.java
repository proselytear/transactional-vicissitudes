package net.proselyte.transactional.application;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.dto.ScenarioResponse;
import net.proselyte.transactional.metrics.TransactionMetrics;
import net.proselyte.transactional.repository.OrderRepository;

@Service
public class LockDemoService {

    private static final Logger log = LoggerFactory.getLogger(LockDemoService.class);

    private final OrderRepository orderRepository;
    private final JdbcTemplate jdbcTemplate;
    private final TransactionMetrics metrics;

    public LockDemoService(OrderRepository orderRepository, JdbcTemplate jdbcTemplate, TransactionMetrics metrics) {
        this.orderRepository = orderRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.metrics = metrics;
    }

    @Transactional
    public ScenarioResponse holdLock(UUID orderId, long holdMs) {
        Instant start = Instant.now();
        Order order = orderRepository.findByIdForUpdate(orderId).orElseThrow();
        order.markPaymentPending();
        log.atInfo()
            .addKeyValue("scenario", "postgres-locks-long-transaction")
            .addKeyValue("orderId", orderId)
            .addKeyValue("holdMs", holdMs)
            .addKeyValue("transactionActive", TransactionLoggingConfig.txActive())
            .log("Holding PostgreSQL row lock");
        sleep(holdMs);
        order.markPaid("lock-demo");
        metrics.lockHold(Duration.between(start, Instant.now()));
        return ScenarioResponse.ok("postgres-lock-hold", TransactionLoggingConfig.txActive(),
                Map.of("orderId", orderId, "holdMs", holdMs));
    }

    @Transactional
    public ScenarioResponse update(UUID orderId) {
        Order order = orderRepository.findByIdForUpdate(orderId).orElseThrow();
        order.markFailed();
        return ScenarioResponse.ok("postgres-lock-update", TransactionLoggingConfig.txActive(),
                Map.of("orderId", orderId, "status", order.getStatus().name()));
    }

    public Map<String, Object> postgresDiagnostics() {
        String activitySql = """
                select coalesce(json_agg(row_to_json(t)), '[]'::json)
                from (
                  select pid, state, wait_event_type, wait_event,
                         extract(epoch from (now() - xact_start)) as xact_age_seconds,
                         left(query, 240) as query
                  from pg_stat_activity
                  where datname = current_database()
                  order by xact_start nulls last
                ) t
                """;
        String locksSql = """
                select coalesce(json_agg(row_to_json(t)), '[]'::json)
                from (
                  select blocked.pid as blocked_pid,
                         blocking.pid as blocking_pid,
                         left(blocked_activity.query, 240) as blocked_query,
                         left(blocking_activity.query, 240) as blocking_query
                  from pg_locks blocked
                  join pg_locks blocking
                    on blocking.locktype = blocked.locktype
                   and blocking.database is not distinct from blocked.database
                   and blocking.relation is not distinct from blocked.relation
                   and blocking.page is not distinct from blocked.page
                   and blocking.tuple is not distinct from blocked.tuple
                   and blocking.transactionid is not distinct from blocked.transactionid
                   and blocking.classid is not distinct from blocked.classid
                   and blocking.objid is not distinct from blocked.objid
                   and blocking.objsubid is not distinct from blocked.objsubid
                   and blocking.pid != blocked.pid
                  join pg_stat_activity blocked_activity on blocked_activity.pid = blocked.pid
                  join pg_stat_activity blocking_activity on blocking_activity.pid = blocking.pid
                  where not blocked.granted
                    and blocking.granted
                ) t
                """;
        return Map.of(
                "activity", jdbcTemplate.queryForObject(activitySql, String.class),
                "blockingLocks", jdbcTemplate.queryForObject(locksSql, String.class));
    }

    private static void sleep(long holdMs) {
        try {
            Thread.sleep(holdMs);
        }
        catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while holding demo lock", ex);
        }
    }
}
