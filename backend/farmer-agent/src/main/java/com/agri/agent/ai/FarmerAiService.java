package com.agri.agent.ai;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class FarmerAiService {
    private final ChatClient client;
    private final PromptService prompts;

    public FarmerAiService(ChatClient client, PromptService prompts) {
        this.client = client;
        this.prompts = prompts;
    }

    public String ask(String prompt, String question) {
        try {
            String answer = client.prompt()
                    .system(prompts.system())
                    .user(prompt)
                    .call()
                    .content();
            if (answer != null && !answer.isBlank()) {
                return answer.trim();
            }
        } catch (RuntimeException ignored) {
            // Provide a helpful response instead of failing the whole request.
        }
        return directFallback(question);
    }

    String directFallback(String question) {
        String lower = question == null ? "" : question.toLowerCase();
        if (lower.contains("chemical") || lower.contains("pesticide")
                || lower.contains("insecticide") || lower.contains("fungicide")
                || lower.contains("herbicide") || lower.contains("spray")) {
            return "I cannot safely name a chemical or dose without confirming the crop, symptoms, growth stage, location, and a current official product label. Please share those details and consult your local agricultural extension officer before applying any chemical. Do not spray an unidentified problem.";
        }
        if (lower.contains("irrigat") || lower.contains("water") || lower.contains("pump") || lower.contains("rain")) {
            return "Check the soil moisture in the root zone before irrigating. If the soil is dry, irrigate evenly and water early in the day; avoid irrigation if significant rain is expected. Use the latest farm sensor and weather readings for a final decision.";
        }
        if (lower.contains("pest") || lower.contains("insect") || lower.contains("disease") || lower.contains("leaf") || lower.contains("crop health")) {
            return "Inspect affected leaves, stems, and the underside of leaves, then compare the symptoms across the healthy and affected plants. Avoid spraying without identifying the pest or disease; isolate severely affected plants and use the crop-specific recommended treatment when available.";
        }
        if (lower.contains("fertiliz") || lower.contains("npk") || lower.contains("nutrient") || lower.contains("soil")) {
            return "Do not apply fertilizer based only on symptoms or an old soil test. Check the crop type, soil test date, source, sampling stage, units, pH, and measured NPK/EC values before choosing a treatment.";
        }
        if (lower.contains("weather")) {
            return "Use the latest temperature, rainfall, humidity, wind, and forecast data before scheduling field work or irrigation. Avoid spraying or harvesting during unsuitable wind, heat, or rain conditions.";
        }
        if (lower.contains("harvest") || lower.contains("yield") || lower.contains("sowing") || lower.contains("plant") || lower.contains("seed")) {
            return "The right sowing, harvesting or yield decision depends on the crop variety, local climate, soil, season, growth stage, planting date and market conditions. Confirm those details before acting, and follow the crop's local extension or seed-guide recommendations.";
        }
        if (lower.contains("market") || lower.contains("price") || lower.contains("sell") || lower.contains("profit")) {
            return "For market or pricing decisions, compare current prices at nearby regulated and local markets, transport and storage costs, expected quality, harvest timing, and demand. A good selling decision should consider net return, not only the highest displayed price.";
        }
        if (lower.contains("scheme") || lower.contains("subsidy") || lower.contains("loan") || lower.contains("insurance")) {
            return "Check eligibility, application deadline, required identity and land documents, and the latest rules with the relevant government department or official portal. Keep copies of applications, acknowledgements and land records.";
        }
        if (lower.contains("livestock") || lower.contains("cattle") || lower.contains("milk") || lower.contains("goat") || lower.contains("poultry")) {
            return "For livestock concerns, record the animal species, age, symptoms, feed, water access, vaccination status and how quickly the condition started. Consult a licensed veterinarian for diagnosis, medicines or vaccination decisions; isolate a sick animal to reduce disease spread.";
        }
        if (lower.contains("hello") || lower.contains("hi ") || lower.equals("hi")) {
            return "Hello! I am your Smart Agriculture assistant. Ask me about crops, irrigation, soil health, pests, weather, market decisions, livestock, farm equipment, or government schemes.";
        }
        return "I can help answer that question, but I need a little more context. Include the crop or animal, location and season, growth stage, symptoms or measurements, and what result you want, and I will give a practical answer while noting any uncertainty.";
    }
}
