package com.agent.agent;

import com.agent.dto.Action;
import com.agent.dto.AgentRunResponse;
import com.agent.exception.AgentException;
import com.agent.model.*;
import com.agent.tools.DraftEmailTool;
import com.agent.tools.ToolRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class AgentRunner {
    private final Planner planner;
    private final ToolRegistry toolRegistry;
    private final TraceStore traceStore;

    public AgentRunResponse run(String userRequest) {
        ExecutionTrace trace = new ExecutionTrace();
        trace.setTraceId("trace-" + UUID.randomUUID().toString().substring(0, 6));
        trace.setUserRequest(userRequest);
        trace.setSteps(new ArrayList<>());
        trace.setStatus("running");

        List<Action> actions = new ArrayList<>();
        String  finalAnswer = "";
        Invoice invoice = null;

        try {
            String invoiceId = planner.extractInvoiceId(userRequest);
            Queue<String> toolQueue = new LinkedList<>();
            toolQueue.add("invoice_lookup");

            while (!toolQueue.isEmpty()) {
                String toolName = toolQueue.poll();
                long start = System.currentTimeMillis();

                TraceStep step = new TraceStep();
                step.setStepId("step-" + (trace.getSteps().size() + 1));
                step.setStepName(toolName);
                step.setToolName(toolName);
                step.setStartedAt(LocalDateTime.now());

                try {
                    switch (toolName) {
                        case "invoice_lookup" -> {
                            step.setInput(Map.of("invoiceId", invoiceId));
                            invoice = toolRegistry.<String, Invoice>get("invoice_lookup").execute(invoiceId);

                            Map<String, Object> out = new HashMap<>();
                            step.setOutput(invoice);

                            List<String> next = planner.planTools(invoice);
                            for (String t : next) {
                                if (!toolQueue.contains(t)) toolQueue.add(t);
                            }
                        }
                        case "po_lookup" -> {
                            step.setInput(Map.of("poId", invoice.getPoId()));
                            PurchaseOrder po = toolRegistry.<String, PurchaseOrder>get("po_lookup").execute(invoice.getPoId());
                            step.setOutput(po);
                        }
                        case "policy_lookup" -> {
                            step.setInput(Map.of("blockReason", invoice.getBlockReason()));
                            Policy policy = toolRegistry.<String, Policy>get("policy_lookup").execute(invoice.getBlockReason());
                            step.setOutput(policy);
                        }
                        case "draft_email" -> {
                            PurchaseOrder po = toolRegistry.<String, PurchaseOrder>get("po_lookup").execute(invoice.getPoId());
                            DraftEmailTool.EmailInput input = new DraftEmailTool.EmailInput();
                            input.setInvoice(invoice);
                            input.setPo(po);
                            step.setInput(Map.of("invoice", invoice.getInvoiceId(), "po", po.getPoId()));
                            DraftEmail draftEmail = toolRegistry.<DraftEmailTool.EmailInput, DraftEmail>get("draft_email").execute(input);
                            step.setOutput(draftEmail);
                        }
                    }

                    step.setStatus("success");
                    Action a = new Action();
                    a.setType(toolName);
                    a.setStatus("success");
                    actions.add(a);

                } catch (AgentException e) {
                    step.setStatus("failed");
                    ErrorInfo errorInfo = new ErrorInfo(
                            e.getCode().name(),
                            e.getMessage(),
                            e.isRecoverable()
                    );
                    step.setError(errorInfo);
                    Action a = new Action();
                    a.setType(toolName);
                    a.setStatus("failed");
                    actions.add(a);
                    finalAnswer = "{\"errorCode\":\"" + e.getCode().name() + "\",\"message\":\"" + e.getMessage() + "\",\"recoverable\":" + e.isRecoverable() + "}";
                    trace.setFinalAnswer(finalAnswer);
                    trace.setStatus("failed");
                    step.setDurationMs(System.currentTimeMillis() - start);
                    trace.getSteps().add(step);
                    traceStore.save(trace);

                    AgentRunResponse resp = new AgentRunResponse();
                    resp.setStatus("failed");
                    resp.setFinalAnswer(finalAnswer);
                    resp.setActions(actions);
                    resp.setTraceId(trace.getTraceId());
                    return resp;

//                    if ("invoice_lookup".equals(toolName)) break;
                }

                step.setDurationMs(System.currentTimeMillis() - start);
                trace.getSteps().add(step);
            }

            finalAnswer = generateAnswer(invoice);
            trace.setFinalAnswer(finalAnswer);
            trace.setStatus("completed");

        } catch (AgentException e) {
            finalAnswer = "{\"errorCode\":\"" + e.getCode().name() + "\",\"message\":\"" + e.getMessage() + "\",\"recoverable\":" + e.isRecoverable() + "}";
            trace.setFinalAnswer(finalAnswer);
            trace.setStatus("failed");
        }

        traceStore.save(trace);
        AgentRunResponse resp = new AgentRunResponse();
        resp.setStatus(trace.getStatus());
        resp.setFinalAnswer(finalAnswer);
        resp.setActions(actions);
        resp.setTraceId(trace.getTraceId());
        return resp;
    }

    private String generateAnswer(Invoice invoice) {
        if (invoice == null) return "No invoice data";

        if ("paid".equals(invoice.getStatus())) {
            return "Invoice " + invoice.getInvoiceId() + " is already paid. No further action required.";
        }

        if ("PO_AMOUNT_MISMATCH".equals(invoice.getBlockReason())) {
            return "Invoice " + invoice.getInvoiceId() + " is blocked because the invoice amount is higher than the PO amount. Suggested next step: contact the PO owner to confirm whether the PO should be amended.";
        }

        if ("APPROVAL_PENDING".equals(invoice.getBlockReason())) {
            return "Invoice " + invoice.getInvoiceId() + " is pending approval. Suggested next step: remind the approver to complete approval.";
        }

        return "Invoice status: " + invoice.getStatus();
    }
}