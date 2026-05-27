package net.proselyte.transactional.dto;

import java.util.Map;

public record ScenarioResponse(
        String scenario,
        String outcome,
        boolean transactionActive,
        Map<String, Object> details) {

    public static ScenarioResponse ok(String scenario, boolean transactionActive, Map<String, Object> details) {
        return new ScenarioResponse(scenario, "success", transactionActive, details);
    }

    public static ScenarioResponse failed(String scenario, boolean transactionActive, Map<String, Object> details) {
        return new ScenarioResponse(scenario, "failed", transactionActive, details);
    }
}
