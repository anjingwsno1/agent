package com.agent.controller;

import com.agent.agent.ExecutionTrace;
import com.agent.agent.TraceStore;
import com.agent.agent.AgentRunner;
import com.agent.dto.AgentRunRequest;
import com.agent.dto.AgentRunResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/agent")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AgentController {
    private final AgentRunner agentRunner;
    private final TraceStore traceStore;

    @PostMapping("/run")
    public ResponseEntity<AgentRunResponse> run(@RequestBody AgentRunRequest request) {
        return ResponseEntity.ok(agentRunner.run(request.getUserRequest()));
    }

    @GetMapping("/traces/{traceId}")
    public ResponseEntity<ExecutionTrace> getTrace(@PathVariable String traceId) {
        return ResponseEntity.ok(traceStore.get(traceId));
    }
}