package com.agent.dto;

import lombok.Data;
import java.util.List;

@Data
public class AgentRunResponse {
    private String status;
    private String finalAnswer;
    private List<Action> actions;
    private String traceId;
}