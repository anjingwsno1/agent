package com.agent.tools;

import com.agent.exception.AgentException;
import com.agent.exception.ErrorCode;
import com.agent.model.Policy;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.util.List;

@Component
public class PolicyLookupTool implements Tool<String, Policy> {

    private List<Policy> policies;
    private final ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    void load() {
        try (InputStream is = getClass().getResourceAsStream("/data/policies.json")) {
            policies = mapper.readValue(is, new TypeReference<>() {});
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getName() {
        return "policy_lookup";
    }

    @Override
    public String getDescription() {
        return "Lookup policy by block reason";
    }

    @Override
    public Policy execute(String blockReason) {
        if (blockReason == null || blockReason.isBlank()) {
            throw new AgentException(ErrorCode.TOOL_FAILED, "Missing blockReason", true);
        }

        return policies.stream()
                .filter(p -> blockReason.equals(p.getBlockReason()))
                .findFirst()
                .orElseThrow(() -> new AgentException(ErrorCode.POLICY_NOT_FOUND, "Policy information is unavailable", true));
    }
}