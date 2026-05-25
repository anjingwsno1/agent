package com.agent.tools;

public interface Tool<T, R> {
    String getName();
    String getDescription();
    R execute(T input);
}