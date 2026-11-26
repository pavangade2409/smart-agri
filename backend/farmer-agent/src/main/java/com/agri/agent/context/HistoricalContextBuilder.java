package com.agri.agent.context;

import com.agri.agent.repository.FarmEventRepository;
import org.springframework.stereotype.Component;

@Component
public class HistoricalContextBuilder {
    private final FarmEventRepository repository;
    public HistoricalContextBuilder(FarmEventRepository repository){this.repository=repository;}
    public String build(Long farmId, Long farmerId){
        long totalEvents = repository.countByFarmIdAndFarmerId(farmId, farmerId);
        long questions = repository.countByFarmIdAndFarmerIdAndEventType(
                farmId,
                farmerId,
                "FARMER_QUERY"
        );
        long answers = repository.countByFarmIdAndFarmerIdAndEventType(
                farmId,
                farmerId,
                "AGENT_RESPONSE"
        );
        String recentEvents = repository.findTop20ByFarmIdAndFarmerIdOrderByEventTimeDesc(
                farmId,
                farmerId
        ).stream()
            .map(e -> e.getEventTime()+" | "+e.getEventType()+" | "+e.getEventData())
            .reduce("", (a,b)->a+"\n"+b);
        return "All-time recorded farm events: " + totalEvents
                + "; farmer questions: " + questions
                + "; agent responses: " + answers
                + ". Most recent events (up to 20):" + recentEvents;
    }
}
