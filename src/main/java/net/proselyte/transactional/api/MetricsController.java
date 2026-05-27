package net.proselyte.transactional.api;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import net.proselyte.transactional.metrics.HikariMetricsReader;

@RestController
@RequestMapping("/api/metrics")
public class MetricsController {

    private final HikariMetricsReader hikariMetricsReader;

    public MetricsController(HikariMetricsReader hikariMetricsReader) {
        this.hikariMetricsReader = hikariMetricsReader;
    }

    @GetMapping("/hikari")
    Map<String, Object> hikari() {
        return hikariMetricsReader.snapshot();
    }
}
