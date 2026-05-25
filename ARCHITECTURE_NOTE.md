# AI Agent Task Runner - Architecture Note

## 1. Overall Architecture
Clean modular 3-tier architecture:
- Frontend: React UI
- Backend: Spring Boot REST API
- Data: In-memory JSON mock store
- Agent: Rule-based planner + tool orchestration

## 2. Main Components
- Controller: API endpoints
- AgentRunner: Core execution
- Planner: Rule-based tool planning
- ToolRegistry: Dynamic tool management
- TraceStore: Structured execution logging
- Exception Handling: Structured errors

## 3. Agent Workflow
1. Parse user request
2. Validate/extract invoice ID
3. Plan tool sequence
4. Execute tools via registry
5. Update context
6. Generate business answer
7. Save full trace

## 4. Tool Registration & Calling
### 1. Tool Registration 

1. Define unified `Tool<I,O>` generic interface, unify tool specification.
2. Implement each business tool class: InvoiceLookupTool, PoLookupTool etc.
3. Create `ToolRegistry` as container to store tools by tool name.
4. Use Spring Boot `CommandLineRunner` to auto inject all tool instances and register them into registry on project startup.
5. Store mapping relationship: **tool name → tool instance**.

### 2. Tool Calling 

1. Rule-based Planner decides which tools to execute in order.
2. AgentRunner gets target tool instance from ToolRegistry by tool name.
3. Build corresponding input entity object and pass parameters.
4. Invoke `execute()` method to run tool logic and get return entity result.
5. Catch exceptions when calling, stop process and return standard error structure if failed.
6. Record input, output, time consumption and error info into trace step.

## 5. State & Observations
After each tool execution, the obtained observation results will be parsed and extracted valid business information.

Then overwrite and update the current runtime state of the agent, including invoice status, block reason and associated PO information.

The latest state will be used as the basis for the rule-based planner to judge the next execution action, realizing state-driven process flow.

## 6. Trace Storage
The execution trace is stored **in memory** during the agent runtime.

Each tool call generates a **TraceStep** record, including input, output, status, error info, start time and duration.

All TraceSteps are collected into an **ExecutionTrace** object, which holds the full history of the agent process.

The trace is kept **in the memory storage (TraceStore)** and returned as part of the final response.

## 7. Error Handling
**Unified exception definition**

Custom `AgentException` and standardized error codes are defined to represent different error scenarios.

**Early validation**

Input parameters (e.g., invoice ID format) are validated at the entrance before execution. Invalid requests are rejected immediately.

**Fail-fast mechanism**

Once any tool or step fails, the execution terminates immediately. No further tools are called.

**Structured error response**

Errors are returned as a standardized JSON object containing `errorCode`, `message`, and `recoverable` flag.

**Trace recording**

Error information is recorded in the execution trace, including failed step, exception message, and stack context.

**State rollback**

The agent state is not updated when an error occurs, ensuring consistency.

## 8. Limitations
- Rule-based (no LLM)
- Mock data only
- In-memory trace
- No auth

## 9. Production Extension
### 1. Integrate real LLMs

- Replace rule-based judgment with LLM reasoning.
- Connect mainstream LLM APIs, pass context and historical execution trace as prompt.
- Let LLM autonomously decide tool calling sequence, parameters and branch logic.
- Add prompt template management, context window control and output parsing logic.

### 2. Connect real ERP/SAP APIs

- Encapsulate original mock tools into formal API request clients.
- Add request header signature, data format adaptation.
- Implement retry mechanism, timeout control and API response exception capture.
- Unify ERP data model to match internal business entity structure.

### 3. Add authentication & authorization

- Introduce token-based login authentication.
- Design role-based access control, restrict different users to call specified tools and interfaces.
- Add interface interceptor, verify token validity and permission before every request.
- Support account permission assignment and access whitelist configuration.

### 4. Build audit log

- Record all user requests, tool invocation records, operation personnel and timestamp.
- Log key business changes, parameter content and final execution result.
- Store logs persistently, support query, filter and trace back operation records.
- Distinguish normal operation logs and abnormal error logs.

### 5. Production deployment

- Package application into Docker image for containerized deployment.
- Use Nginx for reverse proxy and load balancing.
- Configure environment separation: dev / test / prod.
- Adopt multi-instance deployment to improve service stability and concurrency capacity.

### 6. Monitoring and observability

- Integrate service health check, interface response time and throughput monitoring.
- Collect system log, business log and exception log uniformly.
- Set up abnormal alarm notification for service downtime, timeout and frequent errors.