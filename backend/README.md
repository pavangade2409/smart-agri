# Smart Agri Farmer Agent
Java 25 LTS + Spring Boot + Spring AI Farmer Agent.

Flow:
Farmer -> Image/Voice -> Vision AI -> Disease/Pest/Severity/Confidence
-> Farm Context -> RAG/PGVector -> LLM -> Safety -> Recovery -> Farmer Language.

Run:
$env:OPENAI_API_KEY="YOUR_OPENAI_API_KEY"
cd farmer-agent
mvn clean package
mvn spring-boot:run

Image endpoint:
POST /api/farmer-agent/analyze

Voice endpoint:
POST /api/farmer-agent/voice/transcribe

Important:
Treatment product names and doses must come from trusted agricultural/product
knowledge. The LLM must not invent them.
