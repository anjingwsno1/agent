package com.agent.tools;

import com.agent.exception.AgentException;
import com.agent.exception.ErrorCode;
import com.agent.model.PurchaseOrder;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.util.List;

@Component
public class PoLookupTool implements Tool<String, PurchaseOrder> {

    private List<PurchaseOrder> pos;
    private final ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    void load() {
        try (InputStream is = getClass().getResourceAsStream("/data/purchase_orders.json")) {
            pos = mapper.readValue(is, new TypeReference<>() {});
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getName() {
        return "po_lookup";
    }

    @Override
    public String getDescription() {
        return "Lookup PO by ID";
    }

    @Override
    public PurchaseOrder execute(String poId) {
        if (poId == null || poId.isBlank()) {
            throw new AgentException(ErrorCode.TOOL_FAILED, "Missing poId", true);
        }

        return pos.stream()
                .filter(po -> poId.equals(po.getPoId()))
                .findFirst()
                .orElseThrow(() -> new AgentException(ErrorCode.TOOL_FAILED, "PO not found", true));
    }
}