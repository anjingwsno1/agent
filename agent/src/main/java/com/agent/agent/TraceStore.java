package com.agent.agent;

import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TraceStore {
    private final Map<String, ExecutionTrace> store = new ConcurrentHashMap<>();

    public void save(ExecutionTrace trace) {
        store.put(trace.getTraceId(), trace);
    }

    public ExecutionTrace get(String traceId) {
        return store.get(traceId);
    }
}