package com.agri.agent.agent;

import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class AgentPlanner {
    public String plan(String message){
        String s=message==null?"":message.toLowerCase(Locale.ROOT);
        if (containsAny(s, "irrigat", "water", "pump", "drip", "sprinkler", "నీరు")) {
            return "IRRIGATION_ANALYSIS";
        }
        if (containsAny(s, "pest", "insect", "disease", "fung", "symptom", "leaf", "blight",
                "growth is poor", "poor growth", "not growing", "growth not good",
                "growth is not good", "not good growth", "not growing well",
                "yellowing", "wilting", "పురుగు")) {
            return "CROP_HEALTH_ANALYSIS";
        }
        if (containsAny(s, "fertiliz", "fertigation", "npk", "nutrient", "soil test", "compost", "ఎరువు")) {
            return "FERTILIZER_ANALYSIS";
        }
        if (containsAny(s, "weather", "forecast", "rain", "temperature", "humidity", "wind")) {
            return "WEATHER_ANALYSIS";
        }
        if (containsAny(s, "harvest", "sowing", "seed", "planting", "growth stage", "variety", "yield")) {
            return "CROP_PLANNING";
        }
        if (containsAny(s, "market", "price", "sell", "profit", "mandi")) {
            return "MARKET_ANALYSIS";
        }
        if (containsAny(s, "livestock", "cattle", "cow", "goat", "poultry", "dairy", "animal")) {
            return "LIVESTOCK_GUIDANCE";
        }
        if (containsAny(s, "scheme", "subsidy", "insurance", "loan", "government")) {
            return "FARM_PROGRAM_GUIDANCE";
        }
        return "GENERAL_FARM_ANALYSIS";
    }

    private boolean containsAny(String message, String... terms) {
        for (String term : terms) {
            if (message.contains(term)) {
                return true;
            }
        }
        return false;
    }
}
