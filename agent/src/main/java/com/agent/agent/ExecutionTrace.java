package com.agent.agent;

import lombok.Data;
import java.util.List;

@Data
public class ExecutionTrace {
    private String traceId;
    private String userRequest;
    private List<TraceStep> steps;
    private String finalAnswer;
    private String status;
}