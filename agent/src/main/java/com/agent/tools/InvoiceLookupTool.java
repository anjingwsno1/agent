package com.agent.tools;

import com.agent.exception.AgentException;
import com.agent.exception.ErrorCode;
import com.agent.model.Invoice;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import java.io.InputStream;
import java.util.List;

@Component
public class InvoiceLookupTool implements Tool<String, Invoice> {

    private List<Invoice> invoices;
    private final ObjectMapper mapper = new ObjectMapper();

    @PostConstruct
    void load() {
        try (InputStream is = getClass().getResourceAsStream("/data/invoices.json")) {
            invoices = mapper.readValue(is, new TypeReference<>() {});
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getName() {
        return "invoice_lookup";
    }

    @Override
    public String getDescription() {
        return "Lookup invoice by ID";
    }

    @Override
    public Invoice execute(String invoiceId) {
        if (invoiceId == null || invoiceId.isBlank()) {
            throw new AgentException(ErrorCode.TOOL_FAILED, "Missing invoiceId", true);
        }

        return invoices.stream()
                .filter(inv -> invoiceId.equals(inv.getInvoiceId()))
                .findFirst()
                .orElseThrow(() -> new AgentException(ErrorCode.INVOICE_NOT_FOUND, "Invoice not found", true));
    }
}