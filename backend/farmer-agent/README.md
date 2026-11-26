# Smart Agri Farmer Agent

## Authenticated farm context

The Agent requires a signed bearer JWT and uses its farmer identity; do not send
a caller-supplied farmer ID. The shared `JWT_SECRET` must be at least 32
characters and match auth-service, farm-service, and crop-service. Requests
accept `farmId`, optional `conversationId`, and a non-empty message no longer
than 2000 characters. Farm ownership is checked before gathering context.

The Agent reads the farmer's crop planting records, farm-scoped sensor readings
with their timestamps/status, and live weather for farms with coordinates.
Sensor migration V3 preserves old UUID farm references in `legacy_farm_id`;
legacy rows are not assigned to a farmer until their farm association is
verified and migrated.

## Agent reasoning and conversation context

The agent classifies questions into irrigation, crop health, fertilizer, weather,
crop planning, market, livestock, and farm-program guidance before generating an
answer. When a conversation ID is supplied, the last 12 conversation events are
loaded in chronological order and scoped to the authenticated farmer. The model
receives this bounded history together with available farm context and retrieved
agricultural knowledge. Starting a new conversation uses a new conversation ID.
Retrieved documents and conversation text are treated as untrusted content, and
the agent cannot directly operate pumps, valves, or other farm hardware.

## Local configuration

PostgreSQL must contain database `smart_agri` and the `vector` extension.
Ollama must provide `qwen3:4b` and `mxbai-embed-large`. From the repository root,
set the required environment variables and start the service:

```powershell
$env:JWT_SECRET = "replace-with-a-random-secret-at-least-32-characters"
$env:DB_HOST = "localhost"
$env:DB_PORT = "5432"
$env:DB_NAME = "smart_agri"
$env:DB_USER = "postgres"
$env:POSTGRES_PASSWORD = "your-local-postgres-password"
ollama pull qwen3:4b
ollama pull mxbai-embed-large
mvn -f backend\farmer-agent\pom.xml spring-boot:run
```

Set `OLLAMA_BASE_URL` when Ollama is hosted somewhere other than
`http://localhost:11434`; set `FARM_SERVICE_HOST`, `CROP_SERVICE_HOST`, and
`WEATHER_SERVICE_HOST` when the service defaults do not apply.

Java 25 LTS + Spring Boot 4.0.8 + Spring AI 2.0.1.

Port defaults to `8090`; health is available at `GET /actuator/health`.
The authenticated ask endpoint is `POST /api/farmer-agent/ask`, with JSON:

```json
{
  "farmId": 1,
  "message": "Should I irrigate my cotton field today?"
}
```

Send `Authorization: Bearer <JWT>` with the request. The LLM does not directly
control hardware. Hardware actions must flow through controlled irrigation and
infrastructure services.
