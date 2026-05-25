package com.agent.agent;

import com.agent.model.ErrorInfo;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.Map;

@Data
public class TraceStep {
    private String stepId;
    private String stepName;
    private String toolName;
    private Map<String, Object> input;
    private Object output;
    private String status;
    private ErrorInfo error;
    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss'Z'", shape = JsonFormat.Shape.STRING)
    private LocalDateTime startedAt;
    private long durationMs;
}