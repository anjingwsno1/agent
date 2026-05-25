package com.agent.exception;

import lombok.Getter;

@Getter
public class AgentException extends RuntimeException {
    private final ErrorCode code;
    private final boolean recoverable;

    public AgentException(ErrorCode code, String message, boolean recoverable) {
        super(message);
        this.code = code;
        this.recoverable = recoverable;
    }
}