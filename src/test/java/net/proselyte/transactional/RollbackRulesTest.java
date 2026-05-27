package net.proselyte.transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import net.proselyte.transactional.application.RollbackRulesDemoService;
import net.proselyte.transactional.repository.OrderRepository;

class RollbackRulesTest extends AbstractIntegrationTest {

    @Autowired
    RollbackRulesDemoService rollbackRulesDemoService;

    @Autowired
    OrderRepository orderRepository;

    @Test
    void runtimeExceptionRollsBack() {
        long before = orderRepository.count();

        assertThatThrownBy(() -> rollbackRulesDemoService.runtimeExceptionRollback(customerId))
            .isInstanceOf(IllegalStateException.class);

        assertThat(orderRepository.count()).isEqualTo(before);
    }

    @Test
    void checkedExceptionCommitsByDefault() {
        long before = orderRepository.count();

        assertThatThrownBy(() -> rollbackRulesDemoService.checkedExceptionNoRollbackByDefault(customerId))
            .isInstanceOf(IOException.class);

        assertThat(orderRepository.count()).isEqualTo(before + 1);
    }

    @Test
    void checkedExceptionRollsBackWhenRollbackForIsConfigured() {
        long before = orderRepository.count();

        assertThatThrownBy(() -> rollbackRulesDemoService.checkedExceptionRollbackFor(customerId))
            .isInstanceOf(IOException.class);

        assertThat(orderRepository.count()).isEqualTo(before);
    }
}
