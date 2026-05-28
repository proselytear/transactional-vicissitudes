package net.proselyte.transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import net.proselyte.transactional.application.OutboxPublisher;
import net.proselyte.transactional.config.TransactionLoggingConfig;
import net.proselyte.transactional.domain.Order;
import net.proselyte.transactional.domain.OutboxMessage;
import net.proselyte.transactional.domain.OutboxStatus;
import net.proselyte.transactional.external.PaymentClient;
import net.proselyte.transactional.external.PaymentResponse;
import net.proselyte.transactional.repository.OrderRepository;
import net.proselyte.transactional.repository.OutboxMessageRepository;

class OutboxPublisherTest extends AbstractIntegrationTest {

    @Autowired
    OutboxPublisher outboxPublisher;

    @Autowired
    OutboxMessageRepository outboxMessageRepository;

    @Autowired
    OrderRepository orderRepository;

    @MockitoBean
    PaymentClient paymentClient;

    @Test
    void publisherCallsExternalPaymentOutsideTransactionAndMarksMessagePublished() {
        Order order = orderRepository.save(Order.newOrder(customerId, new BigDecimal("42.00")));
        outboxMessageRepository.save(OutboxMessage.orderCreated(order));
        AtomicBoolean txActiveDuringPayment = new AtomicBoolean(true);
        when(paymentClient.charge(anyString(), anyString(), any()))
            .thenAnswer(invocation -> {
                txActiveDuringPayment.set(TransactionLoggingConfig.txActive());
                return new PaymentResponse("outbox-payment", "APPROVED");
            });

        outboxPublisher.publishOutbox();

        assertThat(txActiveDuringPayment).isFalse();
        assertThat(outboxMessageRepository.countByStatus(OutboxStatus.PENDING)).isZero();
        assertThat(outboxMessageRepository.countByStatus(OutboxStatus.PUBLISHED)).isEqualTo(1);
    }
}
