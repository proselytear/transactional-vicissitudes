package net.proselyte.transactional.external;

import java.math.BigDecimal;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.metrics.TransactionMetrics;

@Component
public class PaymentClient {

    private static final Logger log = LoggerFactory.getLogger(PaymentClient.class);

    private final RestClient paymentRestClient;
    private final TransactionMetrics metrics;

    public PaymentClient(RestClient paymentRestClient, TransactionMetrics metrics) {
        this.paymentRestClient = paymentRestClient;
        this.metrics = metrics;
    }

    public PaymentResponse charge(String scenario, String orderNumber, BigDecimal amount) {
        return metrics.recordExternalPayment(scenario, () -> {
            boolean txActive = TransactionLoggingConfig.txActive();
            log.atInfo()
                .addKeyValue("scenario", scenario)
                .addKeyValue("transactionActive", txActive)
                .addKeyValue("orderNumber", orderNumber)
                .log("Payment call started");
            PaymentResponse response = paymentRestClient.post()
                .uri("/payment/charge")
                .body(Map.of("orderNumber", orderNumber, "amount", amount))
                .retrieve()
                .body(PaymentResponse.class);
            log.atInfo()
                .addKeyValue("scenario", scenario)
                .addKeyValue("transactionActive", TransactionLoggingConfig.txActive())
                .addKeyValue("orderNumber", orderNumber)
                .log("Payment call finished");
            return response == null ? new PaymentResponse("missing-response", "UNKNOWN") : response;
        });
    }
}
