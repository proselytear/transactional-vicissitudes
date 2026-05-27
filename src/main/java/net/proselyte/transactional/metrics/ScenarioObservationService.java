package net.proselyte.transactional.metrics;

import java.util.function.Supplier;

import io.micrometer.core.instrument.Timer;
import io.micrometer.observation.Observation;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.stereotype.Component;

@Component
public class ScenarioObservationService {

    private final ObservationRegistry observationRegistry;
    private final TransactionMetrics metrics;

    public ScenarioObservationService(ObservationRegistry observationRegistry, TransactionMetrics metrics) {
        this.observationRegistry = observationRegistry;
        this.metrics = metrics;
    }

    public <T> T observe(String scenario, Supplier<T> supplier) {
        Timer.Sample sample = metrics.start();
        try {
            T result = Observation.createNotStarted("demo.transactional.scenario", observationRegistry)
                .lowCardinalityKeyValue("scenario", scenario)
                .observe(supplier);
            metrics.scenario(scenario, "success");
            metrics.recordScenario(sample, scenario, "success");
            return result;
        }
        catch (RuntimeException ex) {
            metrics.scenario(scenario, "error");
            metrics.recordScenario(sample, scenario, "error");
            throw ex;
        }
    }
}
