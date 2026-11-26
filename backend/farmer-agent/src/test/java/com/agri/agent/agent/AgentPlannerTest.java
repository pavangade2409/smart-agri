package com.agri.agent.agent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AgentPlannerTest {
    private final AgentPlanner planner = new AgentPlanner();

    @Test
    void irrigationQuestionSelectsIrrigationAnalysis() {
        assertEquals("IRRIGATION_ANALYSIS", planner.plan("Should I water the cotton field?"));
    }

    @Test
    void cropDiseaseQuestionSelectsCropHealthAnalysis() {
        assertEquals("CROP_HEALTH_ANALYSIS", planner.plan("What disease affects the leaves?"));
    }

    @Test
    void fertilizerQuestionSelectsFertilizerAnalysis() {
        assertEquals("FERTILIZER_ANALYSIS", planner.plan("Which fertilizer should I apply?"));
    }

    @Test
    void unrelatedFarmQuestionUsesGeneralAnalysis() {
        assertEquals("GENERAL_FARM_ANALYSIS", planner.plan("When should I harvest this crop?"));
    }

    @Test
    void recognizesWeatherPlanningAndMarketIntents() {
        assertEquals("WEATHER_ANALYSIS", planner.plan("Will it rain tomorrow?"));
        assertEquals("CROP_PLANNING", planner.plan("Which seed variety should I plant?"));
        assertEquals("MARKET_ANALYSIS", planner.plan("What is the mandi price today?"));
    }

    @Test
    void recognizesLivestockAndFarmProgramIntents() {
        assertEquals("LIVESTOCK_GUIDANCE", planner.plan("My goat is not eating"));
        assertEquals("FARM_PROGRAM_GUIDANCE", planner.plan("How can I apply for a subsidy?"));
    }

    @Test
    void treatsPoorCropGrowthAsCropHealthQuestion() {
        assertEquals(
                "CROP_HEALTH_ANALYSIS",
                planner.plan("My crop growth is not good, which chemical can I use?")
        );
    }
}
