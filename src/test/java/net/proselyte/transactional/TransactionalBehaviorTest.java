package net.proselyte.transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import net.proselyte.transactional.application.OrderFacade;
import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.dto.CreateOrderRequest;
import net.proselyte.transactional.external.PaymentClient;
import net.proselyte.transactional.external.PaymentResponse;

class TransactionalBehaviorTest extends AbstractIntegrationTest {

    @Autowired
    OrderFacade orderFacade;

    @MockitoBean
    PaymentClient paymentClient;

    @Test
    void badBoundaryCallsPaymentWhileTransactionIsActive() {
        AtomicBoolean txActiveDuringPayment = new AtomicBoolean(false);
        when(paymentClient.charge(anyString(), anyString(), any()))
            .thenAnswer(invocation -> {
                txActiveDuringPayment.set(TransactionLoggingConfig.txActive());
                return new PaymentResponse("test-payment", "APPROVED");
            });

        orderFacade.createBad(new CreateOrderRequest(customerId, new java.math.BigDecimal("42.00")));

        assertThat(txActiveDuringPayment).isTrue();
    }

    @Test
    void goodBoundaryCallsPaymentOutsideTransaction() {
        AtomicBoolean txActiveDuringPayment = new AtomicBoolean(true);
        when(paymentClient.charge(anyString(), anyString(), any()))
            .thenAnswer(invocation -> {
                txActiveDuringPayment.set(TransactionLoggingConfig.txActive());
                return new PaymentResponse("test-payment", "APPROVED");
            });

        orderFacade.createGood(new CreateOrderRequest(customerId, new java.math.BigDecimal("42.00")));

        assertThat(txActiveDuringPayment).isFalse();
    }
}
