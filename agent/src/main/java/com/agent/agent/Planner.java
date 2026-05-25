package com.agent.agent;

import com.agent.exception.AgentException;
import com.agent.exception.ErrorCode;
import com.agent.model.Invoice;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

@Component
public class Planner {
    private static final Pattern PATTERN = Pattern.compile("INV-[A-Za-z0-9]+");

    public String extractInvoiceId(String request) {
        if("".equals(request)){
            throw new AgentException(ErrorCode.EMPTY_REQUEST, "Please input your request", false);
        }
        var matcher = PATTERN.matcher(request.toUpperCase());
        if (!matcher.find()) {
            throw new AgentException(ErrorCode.MISSING_INVOICE_ID, "Please provide invoice ID", false);
        }
        String invoiceId = matcher.group();

        if (!invoiceId.matches("^INV-\\d+$")) {
            throw new AgentException(
                    ErrorCode.INVALID_INVOICE_FORMAT,
                    "Invalid invoice ID format. Expected format: INV-1234",
                    false
            );
        }

        return invoiceId;
    }

    public List<String> planTools(Invoice invoice) {
        List<String> tools = new ArrayList<>();
        if ("paid".equals(invoice.getStatus())) return tools;

        tools.add("po_lookup");
        tools.add("policy_lookup");
        tools.add("draft_email");
        return tools;
    }
}