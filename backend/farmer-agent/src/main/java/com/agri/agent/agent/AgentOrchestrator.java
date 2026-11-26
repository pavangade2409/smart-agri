package com.agri.agent.agent;

import com.agri.agent.ai.*;
import com.agri.agent.context.*;
import com.agri.agent.dto.*;
import com.agri.agent.memory.FarmMemoryService;
import com.agri.agent.rag.KnowledgeService;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class AgentOrchestrator {
    private final AgentPlanner planner;
    private final AgentExecutor executor;
    private final FarmContextBuilder farm;
    private final CropContextBuilder crop;
    private final SensorContextBuilder sensor;
    private final WeatherContextBuilder weather;
    private final HistoricalContextBuilder history;
    private final KnowledgeService knowledge;
    private final PromptService prompts;
    private final FarmerAiService ai;
    private final ResponseService response;
    private final FarmMemoryService memory;

    public AgentOrchestrator(AgentPlanner planner,AgentExecutor executor,
        FarmContextBuilder farm,CropContextBuilder crop,SensorContextBuilder sensor,
        WeatherContextBuilder weather,HistoricalContextBuilder history,
        KnowledgeService knowledge,PromptService prompts,FarmerAiService ai,
        ResponseService response,FarmMemoryService memory){
        this.planner=planner;this.executor=executor;this.farm=farm;this.crop=crop;
        this.sensor=sensor;this.weather=weather;this.history=history;this.knowledge=knowledge;
        this.prompts=prompts;this.ai=ai;this.response=response;this.memory=memory;
    }

    private String questionPrompt(String message, String language) {
        if (language == null || language.isBlank()) {
            return message;
        }
        return message + "\nPreferred response language: " + language;
    }

    public AgentResponse process(AgentRequest r, Long farmerId, String authorization){
        String id=(r.conversationId()==null||r.conversationId().isBlank())
            ?UUID.randomUUID().toString():r.conversationId();
        memory.saveConversation(id, farmerId, r.farmId());
        String conversationHistory = memory.conversationHistory(id, farmerId);
        String plan = planner.plan(r.message());
        memory.saveEvent(id, farmerId, r.farmId(), null, "FARMER_QUERY", r.message());
        executor.executePlan(plan);

        String farmJson = "No farm has been selected.";
        String cropData;
        String sensorData;
        String weatherData;
        String historicalData;
        try {
            if (r.farmId() == null) {
                farmJson = "General agricultural question; farm data was not requested.";
                cropData = "No farm selected; crop data unavailable.";
                sensorData = "No farm selected; sensor data unavailable.";
                weatherData = "No farm selected; weather data unavailable.";
                historicalData = "No farm selected; historical data unavailable.";
            } else {
                var farmData = farm.build(r.farmId(), farmerId, authorization);
                farmJson = farm.asJson(farmData);
                try { cropData = crop.build(r.farmId(), authorization); }
                catch (RuntimeException exception) { cropData = "Crop data unavailable."; }
                try { sensorData = sensor.build(r.farmId(), authorization); }
                catch (RuntimeException exception) { sensorData = "Sensor data unavailable."; }
                try { weatherData = weather.build(farmData, authorization); }
                catch (RuntimeException exception) { weatherData = "Weather data unavailable."; }
                try { historicalData = history.build(r.farmId(), farmerId); }
                catch (RuntimeException exception) { historicalData = "Historical data unavailable."; }
            }
        } catch (RuntimeException exception) {
            farmJson = "Farm data unavailable.";
            cropData = "Crop data unavailable.";
            sensorData = "Sensor data unavailable.";
            weatherData = "Weather data unavailable.";
            historicalData = "Historical data unavailable.";
        }

        FarmContext context = new FarmContext(
                farmerId,
                r.farmId(),
                null,
                farmJson,
                cropData,
                sensorData,
                weatherData,
                historicalData
        );
        String knowledgeText;
        try {
            knowledgeText = knowledge.searchAsText(r.message() + " " + context.cropData());
        } catch (RuntimeException exception) {
            knowledgeText = "No matching agricultural knowledge is currently available.";
        }
        String answer = response.clean(
                ai.ask(prompts.user(
                        context,
                        knowledgeText,
                        questionPrompt(r.message(), r.language()),
                        plan,
                        conversationHistory
                )
                , r.message())
        );
        memory.saveEvent(id, farmerId, r.farmId(), null, "AGENT_RESPONSE", answer);
        return new AgentResponse(
                id,
                answer,
                answer,
                "Farm, crop, sensor, NPK soil-health, and weather services; measurements include source timestamps."
        );
    }

}
