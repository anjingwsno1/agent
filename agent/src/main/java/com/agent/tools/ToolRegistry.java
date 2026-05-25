package com.agent.tools;

import org.springframework.stereotype.Component;
import java.util.HashMap;
import java.util.Map;

@Component
public class ToolRegistry {
    private final Map<String, Object> tools = new HashMap<>();

    public void register(Object tool) {
        tools.put(((Tool<?, ?>) tool).getName(), tool);
    }

    @SuppressWarnings("unchecked")
    public <T, R> Tool<T, R> get(String name) {
        return (Tool<T, R>) tools.get(name);
    }
}