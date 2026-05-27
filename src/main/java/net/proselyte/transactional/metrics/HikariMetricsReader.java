package net.proselyte.transactional.metrics;

import java.util.LinkedHashMap;
import java.util.Map;

import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class HikariMetricsReader {

    private final MeterRegistry meterRegistry;

    public HikariMetricsReader(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    public Map<String, Object> snapshot() {
        Map<String, Object> values = new LinkedHashMap<>();
        values.put("active", gauge("hikaricp.connections.active"));
        values.put("idle", gauge("hikaricp.connections.idle"));
        values.put("pending", gauge("hikaricp.connections.pending"));
        values.put("max", gauge("hikaricp.connections.max"));
        values.put("min", gauge("hikaricp.connections.min"));
        values.put("total", gauge("hikaricp.connections"));
        return values;
    }

    private Double gauge(String name) {
        Gauge gauge = meterRegistry.find(name).gauge();
        return gauge == null ? null : gauge.value();
    }
}
