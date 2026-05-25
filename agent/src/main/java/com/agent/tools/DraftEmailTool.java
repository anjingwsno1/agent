package com.agent.tools;

import com.agent.exception.AgentException;
import com.agent.exception.ErrorCode;
import com.agent.model.DraftEmail;
import com.agent.model.Invoice;
import com.agent.model.PurchaseOrder;
import lombok.Data;
import org.springframework.stereotype.Component;

@Component
public class DraftEmailTool implements Tool<DraftEmailTool.EmailInput, DraftEmail> {

    @Data
    public static class EmailInput {
        private Invoice invoice;
        private PurchaseOrder po;
    }

    @Override
    public String getName() {
        return "draft_email";
    }

    @Override
    public String getDescription() {
        return "Generate draft email";
    }

    @Override
    public DraftEmail execute(EmailInput input) {
        if (input == null || input.getInvoice() == null || input.getPo() == null) {
            throw new AgentException(ErrorCode.TOOL_FAILED, "Missing input data", true);
        }

        Invoice inv = input.getInvoice();
        PurchaseOrder po = input.getPo();

        DraftEmail email = new DraftEmail();
        email.setTo(po.getOwner());
        email.setSubject("Action needed: " + inv.getBlockReason() + " for " + inv.getInvoiceId());
        if ("paid".equals(inv.getBlockReason())) {
            email.setBody("Hi,"+po.getOwner().split("[@.]")[0] +", invoice " + inv.getInvoiceId() + " is already paid.");
        }

        if ("PO_AMOUNT_MISMATCH".equals(inv.getBlockReason())) {
            email.setBody("Hi,"+po.getOwner().split("[@.]")[0] +", invoice " + inv.getInvoiceId() + " is blocked because the invoice amount is higher than the PO amount. Please confirm whether the PO should be amended.");
        }

        if ("APPROVAL_PENDING".equals(inv.getBlockReason())) {
            email.setBody("Hi,"+po.getOwner().split("[@.]")[0] +", invoice " + inv.getInvoiceId() + " is pending approval. Please complete approval.");
        }
        return email;
    }
}