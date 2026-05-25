package com.agent.model;

import lombok.Data;

@Data
public class Policy {
    private String blockReason;
    private String policy;
    private String recommendedAction;
}