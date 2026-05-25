# AI Agent Task Runner
Full-stack Spring Boot + React prototype for finance invoice investigation. 
## Setup Backend 
1. Java 17+ 
2. cd agent
3. .\mvnw spring-boot:run 
4. Runs on http://localhost:8080 
## Setup Frontend 
1. Node.js 16+ 
2. cd frontend 
3. npm install 
4. npm start 
5. Runs on http://localhost:3000 
## APIs 
POST /agent/run 
GET /agent/traces/{traceId}