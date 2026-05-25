package com.agent.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(AgentException.class)
    public ResponseEntity<Map<String, Object>> handle(AgentException e) {
        return ResponseEntity.badRequest().body(Map.of(
                "errorCode", e.getCode().name(),
                "message", e.getMessage(),
                "recoverable", e.isRecoverable()
        ));
    }
}