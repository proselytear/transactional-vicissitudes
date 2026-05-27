package net.proselyte.transactional.metrics;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.Supplier;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

@Component
public class TransactionMetrics {

    private final MeterRegistry meterRegistry;
    private final AtomicInteger transactionDepth = new AtomicInteger();
    private final AtomicLong outboxPending = new AtomicLong();

    public TransactionMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
        Gauge.builder("demo.transaction.depth", transactionDepth, AtomicInteger::get)
            .description("Demo transaction nesting depth approximation")
            .register(meterRegistry);
        Gauge.builder("demo.outbox.messages.pending", outboxPending, AtomicLong::get)
            .description("Pending outbox messages")
            .register(meterRegistry);
    }

    public void setOutboxPending(long pending) {
        this.outboxPending.set(pending);
    }

    public void scenario(String scenario, String outcome) {
        Counter.builder("demo.scenario.requests")
            .tag("scenario", scenario)
            .tag("outcome", outcome)
            .register(meterRegistry)
            .increment();
    }

    public Timer.Sample start() {
        return Timer.start(meterRegistry);
    }

    public void recordScenario(Timer.Sample sample, String scenario, String outcome) {
        sample.stop(Timer.builder("demo.scenario.duration")
            .tag("scenario", scenario)
            .tag("outcome", outcome)
            .publishPercentileHistogram()
            .register(meterRegistry));
    }

    public void recordTransaction(Timer.Sample sample, String scenario, String outcome) {
        sample.stop(Timer.builder("demo.transaction.duration")
            .tag("scenario", scenario)
            .tag("outcome", outcome)
            .publishPercentileHistogram()
            .register(meterRegistry));
    }

    public <T> T recordExternalPayment(String scenario, Supplier<T> supplier) {
        Timer.Sample sample = start();
        try {
            T result = supplier.get();
            sample.stop(externalPaymentTimer(scenario, "success"));
            return result;
        }
        catch (RuntimeException ex) {
            sample.stop(externalPaymentTimer(scenario, "error"));
            throw ex;
        }
    }

    public void requiresNew(String outcome) {
        Counter.builder("demo.requires.new.calls")
            .tag("outcome", outcome)
            .register(meterRegistry)
            .increment();
    }

    public void rollbackEvent(String exceptionType, boolean rollback) {
        Counter.builder("demo.rollback.events")
            .tag("exception_type", exceptionType)
            .tag("rollback", Boolean.toString(rollback))
            .register(meterRegistry)
            .increment();
    }

    public void outboxPublishAttempt(String outcome) {
        Counter.builder("demo.outbox.publish.attempts")
            .tag("outcome", outcome)
            .register(meterRegistry)
            .increment();
    }

    public void lockHold(Duration duration) {
        Timer.builder("demo.lock.hold.duration")
            .publishPercentileHistogram()
            .register(meterRegistry)
            .record(duration);
    }

    public void enterTransaction() {
        this.transactionDepth.incrementAndGet();
    }

    public void exitTransaction() {
        this.transactionDepth.updateAndGet(value -> Math.max(0, value - 1));
    }

    private Timer externalPaymentTimer(String scenario, String outcome) {
        return Timer.builder("demo.external.payment.duration")
            .tag("scenario", scenario)
            .tag("outcome", outcome)
            .publishPercentileHistogram()
            .register(meterRegistry);
    }
}
