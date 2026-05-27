package net.proselyte.transactional;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import net.proselyte.transactional.application.SelfInvocationBrokenService;
import net.proselyte.transactional.application.SelfInvocationFixedFacade;
import net.proselyte.transactional.dto.ScenarioResponse;

class SelfInvocationTest extends AbstractIntegrationTest {

    @Autowired
    SelfInvocationBrokenService brokenService;

    @Autowired
    SelfInvocationFixedFacade fixedFacade;

    @Test
    void selfInvocationBypassesTransactionalProxy() {
        ScenarioResponse response = brokenService.outer(customerId);

        assertThat(response.details()).containsEntry("persisted", true);
        assertThat(response.details()).containsEntry("exception", "IllegalStateException");
    }

    @Test
    void separateBeanCallUsesTransactionalProxyAndRollsBack() {
        ScenarioResponse response = fixedFacade.outer(customerId);

        assertThat(response.details()).containsEntry("persisted", false);
        assertThat(response.details()).containsEntry("innerTxActive", true);
    }
}
