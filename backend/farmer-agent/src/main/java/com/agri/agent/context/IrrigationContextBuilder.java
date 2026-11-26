package com.agri.agent.context;

import com.agri.agent.client.IrrigationClient;
import org.springframework.stereotype.Component;

@Component
public class IrrigationContextBuilder {
    private final IrrigationClient client;

    public IrrigationContextBuilder(IrrigationClient client) {
        this.client = client;
    }

    public String build(Long farmId, String authorization) {
        return client.getForFarm(farmId, authorization);
    }
}
